package eclipse.world;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.math.geom.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.machines.*;
import eclipse.world.TunnelExcavation.*;
import mindustry.content.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.world.*;
import mindustry.world.blocks.power.*;
import mindustry.world.meta.*;

import static mindustry.Vars.*;

/**
 * The darkness in tunnels: dug tiles get darker with the distance from open ground, and Illuminators, supports and the
 * cutters of boring machines light them. Only something to look at: nothing in the game asks for it, and it is off with
 * the game's own light setting. An outcrop that was cleared away lies in the open and stays bright.
 * <p>
 * What stands still is worked out once for every tile and kept; what moves is added while drawing.
 */
public class TunnelLight{
    /** How dark it gets, and how many tiles from open ground. */
    static final float darkest = 0.65f, depth = 3f;
    /** Tiles that these light in a tunnel. */
    public static final float supportReach = 2f, headReach = 4f, cursorReach = 4f;
    /** An Illuminator reaches 17 tiles in the open but only 8 in a tunnel; other lights in proportion. */
    static final float lightShare = 8f / 17.5f;
    /** Of the darkness, how much the light around the cursor takes away. */
    static final float cursorLight = 0.45f;
    /** Ticks between looks at the lights: whether one was built, removed or lost its power. */
    static final float interval = 15f;

    /** 0-1 for every tile of the map, without what moves; and the tiles that have any. */
    static float[] shade = {};
    static final IntSeq shaded = new IntSeq();
    static int changes = -1, lights;
    static float timer;

    /** Light that moves, for this frame: x, y, reach in tiles and strength, one after the other. */
    static final FloatSeq moving = new FloatSeq();

    static void init(){
        //the game offers it only in the campaign and on maps with the lighting rule
        Blocks.illuminator.buildVisibility = new BuildVisibility(() -> BuildVisibility.lightingOnly.visible() || !TunnelExcavation.dug.isEmpty());
        if(headless) return;
        Events.on(WorldLoadEvent.class, e -> changes = -1);
        Events.run(Trigger.draw, TunnelLight::draw);
    }

    /** Works the shade out again if a tile, a support or a light has changed. */
    static void update(){
        if(shade.length != world.width() * world.height()){
            shade = new float[world.width() * world.height()];
            shaded.clear();
            changes = -1;
        }
        timer += Time.delta;
        if(timer >= interval || changes == -1){
            timer = 0f;
            int now = 1;
            for(Building b : Groups.build) if(b instanceof LightBlock.LightBuild l) now = now * 31 + l.pos() + Math.round(strength(l) * 8f);
            if(now != lights) changes = -1;
            lights = now;
        }
        if(changes == TunnelExcavation.changes) return;
        changes = TunnelExcavation.changes;
        measure();
    }

    static float strength(LightBlock.LightBuild light){
        return light.enabled ? Mathf.clamp(light.efficiency) : 0f;
    }

    static void measure(){
        for(int i = 0; i < shaded.size; i++) shade[shaded.get(i)] = 0f;
        shaded.clear();

        //how far every dug tile is from open ground
        IntIntMap from = new IntIntMap();
        IntSeq next = new IntSeq();
        TunnelStability.Outcrops outcrops = new TunnelStability.Outcrops();
        IntSeq open = new IntSeq();
        for(var it = TunnelExcavation.dug.keys(); it.hasNext; ){
            int pos = it.next();
            if(TunnelExcavation.isOpen(Point2.x(pos), Point2.y(pos)) && !outcrops.contains(pos)) open.add(pos);
        }
        IntSet tunnel = new IntSet();
        tunnel.addAll(open);
        for(int i = 0; i < open.size; i++){
            int x = Point2.x(open.get(i)), y = Point2.y(open.get(i));
            for(Point2 d : Geometry.d4){
                if(world.tile(x + d.x, y + d.y) == null || TunnelExcavation.isWall(x + d.x, y + d.y) || tunnel.contains(Point2.pack(x + d.x, y + d.y))) continue;
                from.put(open.get(i), 1);
                next.add(open.get(i));
                break;
            }
        }
        for(int i = 0; i < next.size; i++){
            int x = Point2.x(next.get(i)), y = Point2.y(next.get(i)), far = from.get(next.get(i));
            if(far >= depth) continue;
            for(Point2 d : Geometry.d4){
                int pos = Point2.pack(x + d.x, y + d.y);
                if(!tunnel.contains(pos) || from.containsKey(pos)) continue;
                from.put(pos, far + 1);
                next.add(pos);
            }
        }

        IntFloatMap lit = new IntFloatMap();
        for(Building b : Groups.build){
            if(b instanceof LightBlock.LightBuild light && strength(light) > 0f) shine(b, ((LightBlock)b.block).radius / tilesize * lightShare, strength(light), lit);
            else if(b instanceof Support) shine(b, supportReach + b.block.size / 2f, 1f, lit);
        }

        for(int i = 0; i < open.size; i++){
            int pos = open.get(i);
            float dark = Math.min(from.get(pos, (int)depth) / depth, 1f) * darkest * (1f - lit.get(pos, 0f));
            set(pos, dark);
            //the rock faces around it are as dark
            for(Point2 d : Geometry.d8){
                int side = Point2.pack(Point2.x(pos) + d.x, Point2.y(pos) + d.y);
                if(!tunnel.contains(side) && TunnelExcavation.isWall(Point2.x(side), Point2.y(side))) set(side, dark);
            }
        }
    }

    static void set(int pos, float dark){
        int at = index(Point2.x(pos), Point2.y(pos));
        if(dark <= shade[at]) return;
        if(shade[at] == 0f) shaded.add(at);
        shade[at] = dark;
    }

    static int index(int x, int y){
        return x + y * world.width();
    }

    /** Lights the tiles within reach that a light gets to without going through rock. */
    static void shine(Building b, float reach, float strength, IntFloatMap lit){
        IntSeq next = new IntSeq();
        IntSet seen = new IntSet();
        b.tile.getLinkedTiles(t -> {
            if(seen.add(t.pos())) next.add(t.pos());
        });
        for(int i = 0; i < next.size; i++){
            int pos = next.get(i), x = Point2.x(pos), y = Point2.y(pos);
            float light = strength * falloff(Mathf.dst(x * tilesize, y * tilesize, b.x, b.y) / tilesize, reach);
            if(light <= 0f) continue;
            if(light > lit.get(pos, 0f)) lit.put(pos, light);
            for(Point2 d : Geometry.d4){
                int to = Point2.pack(x + d.x, y + d.y);
                if(world.tile(to) != null && !TunnelExcavation.isWall(x + d.x, y + d.y) && seen.add(to)) next.add(to);
            }
        }
    }

    /** Full light in the inner half of its reach, none beyond it. */
    static float falloff(float distance, float reach){
        return Mathf.clamp((reach - distance) / (reach * 0.5f));
    }

    static void draw(){
        if(!renderer.drawLight || !state.isGame() || state.rules.editor || TunnelExcavation.dug.isEmpty()) return;
        update();
        if(shaded.isEmpty()) return;

        moving.clear();
        for(var it = TunnelExcavation.holds.keys(); it.hasNext; ){
            if(world.build(it.next()) instanceof BoringMachineBlock.BoringBuild b && b.cutting()) light(b.cutterX(), b.cutterY(), headReach, b.warmup());
        }
        //without a cursor, the middle of the screen
        Vec2 cursor = mobile ? Core.camera.position : Core.input.mouseWorld();
        light(cursor.x, cursor.y, cursorReach, cursorLight);

        Rect view = Core.camera.bounds(Tmp.r1).grow(tilesize * 2f);
        Draw.z(Layer.darkness);
        for(int i = 0; i < shaded.size; i++){
            int x = shaded.get(i) % world.width(), y = shaded.get(i) / world.width();
            float wx = x * tilesize, wy = y * tilesize, half = tilesize / 2f;
            if(!view.contains(wx, wy)) continue;
            Fill.quad(wx - half, wy - half, corner(x, y), wx + half, wy - half, corner(x + 1, y),
                wx + half, wy + half, corner(x + 1, y + 1), wx - half, wy + half, corner(x, y + 1));
        }
        Draw.reset();
    }

    static void light(float x, float y, float reach, float strength){
        moving.add(x / tilesize, y / tilesize, reach, strength);
    }

    /** The colour at a tile's bottom left corner: the mean of the four tiles that meet there, less the light that moves. */
    static float corner(int x, int y){
        float dark = (at(x, y) + at(x - 1, y) + at(x, y - 1) + at(x - 1, y - 1)) / 4f;
        for(int i = 0; i < moving.size; i += 4){
            dark *= 1f - moving.get(i + 3) * falloff(Mathf.dst(x - 0.5f, y - 0.5f, moving.get(i), moving.get(i + 1)), moving.get(i + 2));
        }
        return Color.toFloatBits(0f, 0f, 0f, dark);
    }

    static float at(int x, int y){
        return x < 0 || y < 0 || x >= world.width() || y >= world.height() ? 0f : shade[index(x, y)];
    }
}
