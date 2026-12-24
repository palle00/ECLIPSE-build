package eclipse.world;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.math.geom.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.machines.*;
import eclipse.content.planets.hive.*;
import eclipse.content.planets.ironhold.*;
import eclipse.content.planets.tide.*;
import eclipse.world.TunnelStability.*;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.game.*;
import mindustry.game.EventType.*;
import mindustry.game.MapObjectives.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.io.*;
import mindustry.io.SaveFileReader.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;
import mindustry.world.blocks.storage.CoreBlock.*;

import java.io.*;
import java.nio.*;

import static mindustry.Vars.*;

/**
 * Digging through natural walls. Keeps what every dug tile was before, in the save, so a cave-in can put the same rock
 * back; works out how the dug tiles weigh on supports whenever something changes ({@link TunnelStability}); and runs
 * cave-ins. The Boring Machine digs and holds the rock around its cutters, supports ({@link Support}) carry it.
 * <p>
 * The server digs and lets rock fall, and tells clients which tiles. Loads, holds and countdowns come out of the same
 * data on every client, so they are not sent. See docs/systems.md.
 */
public class TunnelExcavation{
    /** A formation of at most this many tiles can be removed completely and never caves in. */
    public static final int outcropSize = 60;
    /** This many connected loose tiles hold without a support. */
    public static final int looseSafe = 12;
    /** Ticks between the first cracks and the collapse. */
    public static final float warningTime = 45f * 60f;
    /** Ticks a cutter goes on holding the rock around it after its job, and how far (tiles) it holds. */
    public static final float holdTime = 60f * 60f, holdRadius = 8f;
    /** Boring machines this near (tiles) to a collapse lose this share of their health and wear this much; units under it lose this share of theirs. */
    static final float shakeRadius = 4f, machineDamage = 0.3f, machineWear = 0.25f, unitDamage = 0.6f;

    /** A tile of rock blown to pieces, in its colour: a flash, boulders and dust. */
    static final Effect blown = new Effect(55f, 100f, e -> {
        Rand rand = new Rand(e.id);
        Draw.color(e.color, 0.45f * e.fout());
        for(int i = 0; i < 4; i++){
            Tmp.v1.trns(rand.random(360f), rand.random(10f) * e.finpow());
            Fill.circle(e.x + Tmp.v1.x, e.y + Tmp.v1.y, 2f + 5f * e.finpow());
        }
        for(int i = 0; i < 7; i++){
            Tmp.v1.trns(rand.random(360f), rand.random(4f, 20f) * e.finpow());
            float size = rand.random(0.7f, 1.8f) * Math.min(e.fout() * 3f, 1f), turn = rand.random(360f) + e.fin() * 120f;
            Draw.color(e.color, Color.black, 0.45f);
            Fill.square(e.x + Tmp.v1.x + 0.3f, e.y + Tmp.v1.y - 0.4f, size, turn);
            Draw.color(e.color, Color.white, 0.2f);
            Fill.square(e.x + Tmp.v1.x, e.y + Tmp.v1.y, size * 0.8f, turn);
        }
        float flash = 1f - Mathf.clamp(e.time / 9f);
        if(flash <= 0f) return;
        Draw.color(Pal.lightOrange, Color.white, flash);
        Fill.circle(e.x, e.y, 7f * flash);
        Drawf.light(e.x, e.y, 60f, Pal.lightOrange, 0.8f * flash);
    }).layer(Layer.darkness + 0.2f);

    /** The name of the save chunk and of the packet to clients. */
    static final String name = "eclipse-tunnels";
    static final byte packetBlast = 0, packetFall = 1, packetDissolve = 2;

    /** A building that carries the rock above dug tiles. */
    public interface Support{
        Pillar pillar();
    }

    /** What a dug tile was before. */
    static class Rock{
        final Block wall, floor, overlay;
        final long data;

        Rock(Block wall, Block floor, Block overlay, long data){
            this.wall = wall;
            this.floor = floor;
            this.overlay = overlay;
            this.data = data;
        }
    }

    /** A cutter, in tiles, and the ticks it goes on holding the rock around it. */
    static class Hold{
        float x, y, time;
    }

    /** Tiles about to fall, and the ticks until they do. */
    public static class CaveIn{
        /** The position of the overloaded support, or -1 for a group of loose tiles. */
        public final int support;
        public final IntSeq tiles;
        public float time = warningTime;

        CaveIn(int support, IntSeq tiles){
            this.support = support;
            this.tiles = tiles;
        }

        /** The affected tile nearest to the middle, in world units. */
        Vec2 middle(){
            float x = 0f, y = 0f;
            for(int i = 0; i < tiles.size; i++){
                x += Point2.x(tiles.get(i));
                y += Point2.y(tiles.get(i));
            }
            x /= tiles.size;
            y /= tiles.size;
            Vec2 best = new Vec2(Float.MAX_VALUE, Float.MAX_VALUE);
            for(int i = 0; i < tiles.size; i++){
                float tx = Point2.x(tiles.get(i)), ty = Point2.y(tiles.get(i));
                if(Mathf.dst2(x, y, tx, ty) < Mathf.dst2(x, y, best.x, best.y)) best.set(tx, ty);
            }
            return best.scl(tilesize);
        }

        boolean overlaps(CaveIn other){
            IntSet mine = new IntSet();
            mine.addAll(tiles);
            for(int i = 0; i < other.tiles.size; i++) if(mine.contains(other.tiles.get(i))) return true;
            return false;
        }

        /** Its map marker's id: negative, out of the way of markers made by logic. */
        int marker(){
            return ~tiles.first();
        }
    }

    /** Every tile dug so far that has not fallen in again. */
    static final IntMap<Rock> dug = new IntMap<>();
    /** By the machine whose cutter it is. */
    static final IntMap<Hold> holds = new IntMap<>();
    public static final Seq<CaveIn> caveIns = new Seq<>();
    public static TunnelStability stability = new TunnelStability(new Seq<>(), null);
    /** Goes up whenever a tile, a support or a hold changes, for buildings that keep something worked out from them. */
    public static int changes;
    static boolean settled = true;
    /** Natural walls of metal: ruins, not rock. */
    static ObjectSet<Block> metal;

    /** Call once the planets' terrain exists. */
    public static void init(){
        metal = ObjectSet.with(Blocks.darkMetal, Blocks.metalWall1, Blocks.metalWall2, Blocks.metalWall3,
            HivePlanet.hiveEngulfedWall, IronholdPlanet.ironholdBulwarkWall, TidePlanet.tideWreckWall);
        RockType.load();
        TunnelLight.init();
        SaveVersion.addCustomChunk(name, new Chunk());
        Events.on(WorldLoadBeginEvent.class, e -> clear());
        Events.run(Trigger.update, TunnelExcavation::update);
        Events.run(Trigger.draw, TunnelExcavation::draw);
        Events.on(ClientLoadEvent.class, e -> netClient.addBinaryPacketHandler(name, TunnelExcavation::receive));
    }

    static void clear(){
        dug.clear();
        holds.clear();
        caveIns.clear();
        stability = new TunnelStability(new Seq<>(), null);
        changed();
    }

    //region rock

    /** Whether a natural wall stands here, rock or not. */
    static boolean isWall(int x, int y){
        Tile tile = world.tile(x, y);
        return tile != null && tile.block() instanceof StaticWall;
    }

    /** Whether the tile is a natural wall that can be dug: not a tree and not metal. The red diamond is a tree only in name. */
    public static boolean isRock(@Nullable Tile tile){
        return tile != null && tile.block() instanceof StaticWall && !metal.contains(tile.block())
            && (!(tile.block() instanceof StaticTree) || tile.block() == Blocks.redDiamondWall);
    }

    public static boolean isRock(int x, int y){
        return isRock(world.tile(x, y));
    }

    /** Whether the tile was dug and is not rock again, whatever stands on it now. */
    public static boolean isOpen(int x, int y){
        return dug.containsKey(Point2.pack(x, y)) && !isWall(x, y);
    }

    /** Whether this rock tile must stay for this team: the dark band at the edge of the map, enemy cores and enemy drop zones. */
    public static boolean isProtected(Tile tile, Team team){
        if(state.rules.limitMapArea && !Rect.contains(state.rules.limitX, state.rules.limitY, state.rules.limitWidth - 1, state.rules.limitHeight - 1, tile.x, tile.y)) return true;
        //the game's own darkness without the part that comes from the rock itself
        byte own = tile.data;
        tile.data = 0;
        float dark = world.getDarkness(tile.x, tile.y);
        tile.data = own;
        if(dark >= 3f) return true;

        float x = tile.worldx(), y = tile.worldy();
        if(state.rules.polygonCoreProtection){
            CoreBuild closest = null;
            for(Teams.TeamData data : state.teams.active){
                if(!data.team.rules().protectCores) continue;
                for(CoreBuild core : data.cores) if(closest == null || core.dst2(x, y) < closest.dst2(x, y)) closest = core;
            }
            if(closest != null && closest.team != team) return true;
        }else if(state.teams.anyEnemyCoresWithinBuildRadius(team, x, y)){
            return true;
        }
        return state.hasSpawns() && team != state.rules.waveTeam && spawner.getSpawns().contains(s -> s.within(x, y, state.rules.dropZoneRadius));
    }

    /** Whether these rock tiles all belong to outcrops. */
    public static boolean isOutcrop(IntSeq rock){
        Outcrops outcrops = new Outcrops();
        for(int i = 0; i < rock.size; i++) if(!outcrops.contains(rock.get(i))) return false;
        return true;
    }

    /** The floor that belongs under a wall, or the one there already when that fits. */
    static Block floorUnder(Tile tile){
        Block wall = tile.block();
        Floor there = tile.floor();
        if(there.hasSurface() && there.wall == wall) return there;
        String base = wall.name.replace("-wall", "");
        for(String named : new String[]{base, base.replace("dune", "darksand")}){
            if(content.block(named) instanceof Floor floor && floor.hasSurface()) return floor;
        }
        Block match = content.blocks().find(b -> b instanceof Floor floor && floor.wall == wall && floor.hasSurface());
        return match != null ? match : there.hasSurface() ? there : Blocks.stone;
    }

    //endregion
    //region digging

    /** Digs these rock tiles, with a bang or without, and tells the clients. Server or single player. */
    public static void excavate(IntSeq rock, boolean blast){
        dig(rock, blast);
        send(blast ? packetBlast : packetDissolve, rock);
    }

    static void dig(IntSeq rock, boolean blast){
        float x = 0f, y = 0f;
        for(int i = 0; i < rock.size; i++){
            Tile tile = world.tile(rock.get(i));
            if(!isRock(tile)) continue;
            dug.put(tile.pos(), new Rock(tile.block(), tile.floor(), tile.overlay(), tile.getPackedData()));
            Color color = tile.block().mapColor;
            tile.setFloor(floorUnder(tile).asFloor());
            tile.clearOverlay();
            tile.setBlock(Blocks.air);
            x = tile.worldx();
            y = tile.worldy();
            if(blast) blown.at(x, y, color);
            else Fx.breakProp.at(x, y, 1f, color);
        }
        if(blast){
            Sounds.explosionDull.at(x, y, Mathf.random(0.8f, 1f), 0.7f);
            Effect.shake(2f, 8f, x, y);
        }else{
            Sounds.rockBreak.at(x, y, Mathf.random(0.6f, 0.8f), 0.8f);
        }
        updateDarkness(rock);
        changed();
    }

    /** Clients work the darkness of changed walls out themselves; without graphics nothing does, and units on legs read it. */
    static void updateDarkness(IntSeq tiles){
        if(!headless) return;
        IntSet seen = new IntSet();
        for(int i = 0; i < tiles.size; i++){
            Geometry.circle(Point2.x(tiles.get(i)), Point2.y(tiles.get(i)), darkRadius, (x, y) -> {
                Tile tile = world.tile(x, y);
                if(tile != null && seen.add(tile.pos()) && tile.isDarkened()) tile.data = world.getWallDarkness(tile);
            });
        }
    }

    static void send(byte type, IntSeq tiles){
        if(!net.server()) return;
        ByteBuffer buffer = ByteBuffer.allocate(1 + tiles.size * 4).put(type);
        for(int i = 0; i < tiles.size; i++) buffer.putInt(tiles.get(i));
        Call.clientBinaryPacketReliable(name, buffer.array());
    }

    static void receive(byte[] data){
        ByteBuffer buffer = ByteBuffer.wrap(data);
        byte type = buffer.get();
        IntSeq tiles = new IntSeq();
        while(buffer.remaining() >= 4) tiles.add(buffer.getInt());
        if(type == packetFall) fall(tiles);
        else dig(tiles, type == packetBlast);
    }

    //endregion
    //region holds and loads

    /** A machine's cutter at this tile holds the rock around it, until {@link #holdTime} after the last call. */
    public static void hold(int machine, float x, float y){
        Hold hold = holds.get(machine, Hold::new);
        if(hold.x != x || hold.y != y) changed();
        hold.x = x;
        hold.y = y;
        hold.time = holdTime;
    }

    static boolean held(int x, int y){
        for(Hold hold : holds.values()) if(Mathf.within(hold.x, hold.y, x, y, holdRadius)) return true;
        return false;
    }

    /** A tile, a support or a hold changed: loads are worked out again on the next update. */
    public static void changed(){
        changes++;
        settled = false;
    }

    static Seq<Pillar> supports(){
        Seq<Pillar> supports = new Seq<>();
        for(Building b : Groups.build) if(b instanceof Support support) supports.add(support.pillar());
        return supports;
    }

    /** The loads once these rock tiles are dug as well and the machines have let go. */
    public static TunnelStability planDig(IntSeq rock){
        IntSet planned = new IntSet();
        planned.addAll(rock);
        return new TunnelStability(supports(), planned);
    }

    /** The loads with one more support. */
    public static TunnelStability planSupport(Pillar support){
        return new TunnelStability(supports().add(support), null);
    }

    static void update(){
        if(!state.isPlaying() || state.rules.editor) return;
        if(holds.size > 0){
            for(var it = holds.values(); it.hasNext(); ){
                if((it.next().time -= Time.delta) > 0f) continue;
                it.remove();
                changed();
            }
        }
        if(!settled){
            settled = true;
            stability = new TunnelStability(supports(), null);
            findCaveIns();
        }
        if(caveIns.isEmpty()) return;
        for(CaveIn c : caveIns.copy()){
            c.time -= Time.delta;
            crumble(c);
            if(c.time <= 0f && !net.client()) collapse(c);
        }
    }

    //endregion
    //region cave-ins

    /** Starts a countdown for every support and loose group that can't hold, keeps those running and stops those no longer needed. */
    static void findCaveIns(){
        Seq<CaveIn> before = caveIns.copy();
        caveIns.clear();
        for(Pillar p : stability.pillars){
            if(p.bearing() <= 1f) continue;
            IntSeq falling = new IntSeq();
            for(int i = 0; i < p.tiles.size; i++){
                int pos = p.tiles.get(i);
                if(!held(Point2.x(pos), Point2.y(pos))) falling.add(pos);
            }
            caveIns.add(new CaveIn(p.pos, falling));
        }
        for(IntSeq group : stability.loose) if(group.size > looseSafe) caveIns.add(new CaveIn(-1, group));

        CaveIn started = null;
        Seq<CaveIn> running = new Seq<>();
        for(CaveIn c : caveIns){
            boolean known = false;
            for(CaveIn b : before){
                if((c.support == -1 || c.support != b.support) && !c.overlaps(b)) continue;
                c.time = Math.min(c.time, b.time);
                running.add(b);
                known = true;
            }
            if(!known) started = c;
        }
        for(CaveIn b : before) state.markers.remove(b.marker());
        for(CaveIn c : caveIns){
            Vec2 at = c.middle();
            PointMarker marker = new PointMarker((int)at.x, (int)at.y, 6f, 11f, Pal.remove);
            marker.world = -1;
            marker.minimap = 1;
            state.markers.add(c.marker(), marker);
        }
        if(headless) return;
        if(started != null){
            ui.hudfrag.showToast(Icon.warning, Core.bundle.format(started.support == -1 ? "eclipse-tunnel.loose" : "eclipse-tunnel.overloaded", Mathf.round(warningTime / 60f)));
            Sounds.wreckFall.at(started.middle());
        }else if(before.contains(b -> !running.contains(b))){
            ui.hudfrag.showToast(Icon.ok, Core.bundle.get("eclipse-tunnel.safe"));
        }
    }

    /** Dust and the sound of cracking rock, more of it as the collapse comes nearer. */
    static void crumble(CaveIn c){
        if(headless) return;
        float near = 1f - Mathf.clamp(c.time / warningTime);
        if(Mathf.chanceDelta(Math.min(c.tiles.size * 0.004f * (1f + 3f * near), 0.6f))){
            int pos = c.tiles.random();
            Fx.breakProp.at(Point2.x(pos) * tilesize, Point2.y(pos) * tilesize, 1f, rockColor(pos));
        }
        if(Mathf.chanceDelta(0.01f + 0.03f * near)) Sounds.rockBreak.at(c.middle(), Mathf.random(0.5f, 0.7f));
    }

    static Color rockColor(int pos){
        Rock rock = dug.get(pos);
        return rock == null ? Color.gray : rock.wall.mapColor;
    }

    /** The support and everything on these tiles is destroyed and the rock comes back. Server or single player. */
    static void collapse(CaveIn c){
        IntSeq tiles = new IntSeq(c.tiles);
        Building support = c.support == -1 ? null : world.build(c.support);
        if(support != null) support.tile.getLinkedTiles(t -> tiles.add(t.pos()));
        IntSet falling = new IntSet();
        for(int i = 0; i < tiles.size; i++){
            falling.add(tiles.get(i));
            Building b = world.build(tiles.get(i));
            if(b != null && !(b instanceof CoreBuild)) b.kill();
        }
        for(Unit u : under(falling)) u.damagePierce(u.maxHealth * unitDamage);
        for(Building b : Groups.build.copy(new Seq<>())){
            if(!(b instanceof BoringMachineBlock.BoringBuild machine) || !near(b, tiles)) continue;
            b.damage(b.maxHealth * machineDamage);
            machine.addWear(machineWear);
        }
        caveIns.remove(c);
        state.markers.remove(c.marker());
        fall(tiles);
        send(packetFall, tiles);
    }

    static void fall(IntSeq tiles){
        float x = 0f, y = 0f;
        for(int i = 0; i < tiles.size; i++){
            Tile tile = world.tile(tiles.get(i));
            Rock rock = dug.get(tiles.get(i));
            if(tile == null || rock == null || tile.build instanceof CoreBuild) continue;
            dug.remove(tile.pos());
            tile.setFloor(rock.floor.asFloor());
            tile.setOverlay(rock.overlay);
            tile.setBlock(rock.wall);
            tile.setPackedData(rock.data);
            x = tile.worldx();
            y = tile.worldy();
            Fx.breakProp.at(x, y, 1f, rock.wall.mapColor);
            Fx.unitLandSmall.at(x, y, rock.wall.mapColor);
        }
        IntSet fallen = new IntSet();
        fallen.addAll(tiles);
        for(Unit u : under(fallen)){
            //each unit is moved where it is controlled from; the game syncs the rest
            if(net.client() && !u.isLocal()) continue;
            Tile open = Geometry.findClosest(u.x, u.y, openAround(u.tileX(), u.tileY()));
            if(open != null) u.set(open);
        }
        Sounds.wreckFallBig.at(x, y);
        Sounds.explosionDull.at(x, y, 0.6f);
        Effect.shake(8f, 40f, x, y);
        updateDarkness(tiles);
        changed();
    }

    /** Units standing on these tiles. */
    static Seq<Unit> under(IntSet tiles){
        Seq<Unit> under = new Seq<>();
        for(Unit u : Groups.unit) if(u.isGrounded() && tiles.contains(Point2.pack(u.tileX(), u.tileY()))) under.add(u);
        return under;
    }

    static boolean near(Building b, IntSeq tiles){
        float reach = (shakeRadius + b.block.size / 2f) * tilesize;
        for(int i = 0; i < tiles.size; i++) if(b.within(Point2.x(tiles.get(i)) * tilesize, Point2.y(tiles.get(i)) * tilesize, reach)) return true;
        return false;
    }

    /** Tiles without anything solid on them, from the nearest square around this tile that has any. */
    static Seq<Tile> openAround(int x, int y){
        Seq<Tile> open = new Seq<>();
        for(int r = 1; r < 40 && open.isEmpty(); r++){
            for(int dx = -r; dx <= r; dx++){
                for(int dy = -r; dy <= r; dy++){
                    Tile tile = Math.max(Math.abs(dx), Math.abs(dy)) == r ? world.tile(x + dx, y + dy) : null;
                    if(tile != null && !tile.solid() && !tile.floor().isDeep()) open.add(tile);
                }
            }
        }
        return open;
    }

    /** Cracks over the tiles about to fall, spreading as the time runs out. */
    static void draw(){
        if(caveIns.isEmpty() || !state.isGame()) return;
        for(CaveIn c : caveIns){
            float near = 1f - Mathf.clamp(c.time / warningTime);
            for(int i = 0; i < c.tiles.size; i++){
                int pos = c.tiles.get(i);
                float x = Point2.x(pos) * tilesize, y = Point2.y(pos) * tilesize;
                Draw.z(Layer.blockAfterCracks);
                Draw.color(Pal.remove, 0.12f + Mathf.absin(Time.time, 10f - 6f * near, 0.1f + 0.12f * near));
                Fill.square(x, y, tilesize / 2f);
                TextureRegion[] cracks = renderer.blocks.cracks[0];
                Draw.color(Color.black, 0.45f + 0.55f * near);
                Draw.rect(cracks[Mathf.clamp((int)(near * cracks.length), 0, cracks.length - 1)], x, y, Mathf.randomSeed(pos, 3) * 90f);
            }
        }
        Draw.reset();
    }

    //endregion

    /** The dug tiles with what they were, the cutters' holds and the running countdowns. Blocks go by name: their ids shift. */
    static class Chunk implements CustomChunk{
        @Override
        public boolean shouldWrite(){
            return dug.size > 0;
        }

        @Override
        public void write(DataOutput out) throws IOException{
            out.writeByte(0);
            Seq<Block> blocks = new Seq<>();
            for(Rock rock : dug.values()){
                blocks.addUnique(rock.wall);
                blocks.addUnique(rock.floor);
                blocks.addUnique(rock.overlay);
            }
            out.writeShort(blocks.size);
            for(Block block : blocks) out.writeUTF(block.name);
            out.writeInt(dug.size);
            for(var entry : dug){
                out.writeInt(entry.key);
                out.writeShort(blocks.indexOf(entry.value.wall));
                out.writeShort(blocks.indexOf(entry.value.floor));
                out.writeShort(blocks.indexOf(entry.value.overlay));
                out.writeLong(entry.value.data);
            }
            out.writeInt(holds.size);
            for(var entry : holds){
                out.writeInt(entry.key);
                out.writeFloat(entry.value.x);
                out.writeFloat(entry.value.y);
                out.writeFloat(entry.value.time);
            }
            out.writeInt(caveIns.size);
            for(CaveIn c : caveIns){
                out.writeInt(c.support);
                out.writeFloat(c.time);
                out.writeInt(c.tiles.size);
                for(int i = 0; i < c.tiles.size; i++) out.writeInt(c.tiles.get(i));
            }
        }

        @Override
        public void read(DataInput in) throws IOException{
            clear();
            in.readByte();
            Block[] blocks = new Block[in.readShort()];
            for(int i = 0; i < blocks.length; i++) blocks[i] = content.block(in.readUTF());
            for(int i = in.readInt(); i > 0; i--){
                int pos = in.readInt();
                Block wall = blocks[in.readShort()], floor = blocks[in.readShort()], overlay = blocks[in.readShort()];
                //from a mod that is gone
                dug.put(pos, new Rock(wall == null ? Blocks.stoneWall : wall, floor == null ? Blocks.stone : floor, overlay == null ? Blocks.air : overlay, in.readLong()));
            }
            for(int i = in.readInt(); i > 0; i--){
                Hold hold = new Hold();
                holds.put(in.readInt(), hold);
                hold.x = in.readFloat();
                hold.y = in.readFloat();
                hold.time = in.readFloat();
            }
            for(int i = in.readInt(); i > 0; i--){
                int support = in.readInt();
                float time = in.readFloat();
                IntSeq tiles = new IntSeq();
                for(int n = in.readInt(); n > 0; n--) tiles.add(in.readInt());
                CaveIn c = new CaveIn(support, tiles);
                c.time = time;
                caveIns.add(c);
            }
        }
    }
}
