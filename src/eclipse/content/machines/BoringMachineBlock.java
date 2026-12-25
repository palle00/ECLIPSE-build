package eclipse.content.machines;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.math.geom.*;
import arc.scene.style.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import arc.util.io.*;
import eclipse.content.support.*;
import eclipse.content.support.emergencyrepairdispatchbay.*;
import eclipse.qol.production.*;
import eclipse.ui.*;
import eclipse.world.*;
import mindustry.content.*;
import mindustry.core.*;
import mindustry.entities.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.logic.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.consumers.*;
import mindustry.world.meta.*;

import static mindustry.Vars.*;

/**
 * One of two 2x2 machines that dig towards each other through natural rock. Each sends a cutter out of its dock that digs
 * a row at a time from its own side, half as fast as one alone would, and they meet in the middle; when only one row is
 * left one of them takes it. The route is whatever rock lies between them within the set width, read from the map, so a
 * job survives a lost machine, a cave-in or a reload without anything else to remember.
 * <p>
 * Rock is blasted, or dissolved with a liquid that suits it ({@link RockType}). In a row with both, the rock the liquid
 * can't dissolve is blasted first.
 * <p>
 * Lanes are the tiles across the route, counted from the centre line: 0, 1... to the left as the machine looks, -1, -2...
 * to the right. Rows are counted from the tile in front of the machine.
 */
public class BoringMachineBlock extends AnimatedBlock{
    public static final Stat routeStat = new Stat("eclipse-boring-route", StatCat.crafting), timeStat = new Stat("eclipse-boring-time", StatCat.crafting),
        dissolveStat = new Stat("eclipse-boring-dissolve", StatCat.crafting), wearStat = new Stat("eclipse-boring-wear", StatCat.crafting);

    /** From this much wear on a machine works at {@link #wornSpeed}; at 1 it stops. */
    public static final float worn = 0.6f, wornSpeed = 0.75f;
    /** How long each tile takes when the cutter has only one at the rock, and when it has as many as fit: under load it is slower. */
    public static final float lightLoad = 0.5f, fullLoad = 1.25f;
    /** Wear that one surge alloy takes away. */
    public static final float wearPerService = 0.1f;

    /** Tiles between the machines, the width of a route (even, so that it is centred on them), and the rows of rock it needs at least. */
    public int maxLength = 30, maxWidth = 4, minRock = 3;
    /** Ticks a pair needs to blast a tile, and to dissolve one of ordinary rock, before the {@link #strain}. */
    public float blastTime = 300f, dissolveTime = 480f;
    /** What a pair uses in {@link #blastTime}: power and coolant run at the same rate whatever the load. */
    public float blastPower = 3000f, blastCoolant = 15f;
    /** What a pair uses in {@link #dissolveTime}, and the reagent for each tile whatever the load; it leaves as much waste. */
    public float dissolvePower = 1500f, dissolveReagent = 20f;
    /** Wear on both machines for each tile. */
    public float blastWear = 0.004f, dissolveWear = 0.002f;
    /** One lot of explosives (set where the block is made), and the tiles it blasts. */
    public ConsumeItems explosives;
    public int tilesPerCharge = 4;
    /** The cutter has a saw disc in every lane (-disc, turned by the game) instead of drums (drawn frame by frame). */
    public boolean discs = false;

    /** Shares of the work after which the charges are lit, and the reagent has soaked in. */
    static final float charged = 0.85f, sprayed = 0.7f;
    static final int trackFrames = 4;
    /** World units from the middle of the cutter to the axis of its discs. */
    static final float discAhead = 3.5f;
    /** Above the blocks standing in the tunnel. */
    static final float cutterLayer = Layer.blockOver + 1f;
    /** Chips thrown back from the rock, in the direction of its rotation. */
    static final Effect chips = new Effect(26f, e -> {
        Rand rand = new Rand(e.id);
        for(int i = 0; i < 4; i++){
            Tmp.v1.trns(e.rotation + rand.range(65f), rand.random(3f, 11f) * e.finpow());
            Draw.color(e.color, rand.chance(0.5f) ? Color.white : Color.black, 0.3f);
            Fill.square(e.x + Tmp.v1.x, e.y + Tmp.v1.y, rand.random(0.4f, 0.9f) * Math.min(e.fout() * 2f, 1f), rand.random(360f) + e.time * 6f);
        }
    }).layer(cutterLayer + 0.1f);
    /** Reagent sprayed from the cutter at the rock, in the direction of its rotation. */
    static final Effect spray = new Effect(22f, e -> {
        Draw.color(e.color, Color.white, 0.25f * e.fout());
        Rand rand = new Rand(e.id);
        for(int i = 0; i < 4; i++){
            Tmp.v1.trns(e.rotation + rand.range(16f), rand.random(4f, 9f) * e.finpow());
            Fill.circle(e.x + Tmp.v1.x, e.y + Tmp.v1.y, rand.random(0.4f, 0.9f) * (0.4f + e.fout()));
        }
    }).layer(cutterLayer - 0.1f);
    /** From a machine whose parts are worn. */
    static final Effect wornSmoke = new Effect(80f, e -> {
        Draw.color(Color.valueOf("3a3a40"), Color.gray, e.fin());
        Draw.alpha(0.6f * Math.min(e.fout() * 1.5f, 1f));
        Rand rand = new Rand(e.id);
        for(int i = 0; i < 3; i++) Fill.circle(e.x + rand.range(2f) + rand.range(6f) * e.fin(), e.y + rand.range(2f) + rand.random(9f) * e.finpow(), rand.random(1f, 2f) + 2.5f * e.fin());
    }).layer(Layer.darkness + 0.2f);
    /** The vapour that rises where it eats into the rock. */
    static final Effect fumes = new Effect(70f, e -> {
        Draw.color(e.color, Color.lightGray, 0.6f);
        Draw.alpha(0.28f * e.fslope());
        Rand rand = new Rand(e.id);
        Fill.circle(e.x + rand.range(3f) * e.fin(), e.y + rand.range(3f) * e.fin(), 1.5f + 3.5f * e.fin());
    }).layer(cutterLayer + 0.1f);

    TextureRegion baseRegion, topRegion, bodyRegion, wingRegion, discRegion;
    TextureRegion[] trackRegions, wingTrackRegions, frontRegions, wingFrontRegions;

    public BoringMachineBlock(String name){
        super(name);
        size = 2;
        update = true;
        solid = true;
        rotate = true;
        //turned in place it would face something other than its route
        quickRotate = false;
        drawArrow = false;
        configurable = true;
        hasItems = true;
        hasPower = true;
        hasLiquids = true;
        outputsLiquid = true;
        sync = true;
        //start or cancel
        config(Boolean.class, (BoringBuild b, Boolean on) -> b.setDigging(on));
        //the link, the width and the method, see BoringBuild.config
        config(Point2[].class, (BoringBuild b, Point2[] layout) -> b.setLayout(layout));
        configClear((BoringBuild b) -> b.setLayout(-1, b.width, b.method));
    }

    /** Items only go in. */
    @Override
    public boolean outputsItems(){
        return false;
    }

    /** Waste leaves on every side, not just the front. */
    @Override
    public boolean rotatedOutput(int x, int y){
        return false;
    }

    @Override
    public void init(){
        consume(new Coolant());
        consume(new Reagent());
        consumePowerDynamic(blastPower / blastTime / 2f, BoringBuild::powerUse);
        //the cutter and the beam reach far beyond the block
        updateClipRadius((maxLength + 4) * tilesize);
        super.init();
    }

    @Override
    public void load(){
        super.load();
        baseRegion = Core.atlas.find(name + "-base");
        topRegion = Core.atlas.find(name + "-top");
        bodyRegion = Core.atlas.find(name + "-body");
        wingRegion = Core.atlas.find(name + "-wing");
        trackRegions = frames("-tracks", trackFrames);
        wingTrackRegions = frames("-wing-tracks", trackFrames);
        if(discs) discRegion = Core.atlas.find(name + "-disc");
        //over discs the front stays as it is
        frontRegions = discs ? new TextureRegion[]{Core.atlas.find(name + "-front")} : frames("-front", 8);
        wingFrontRegions = discs ? new TextureRegion[]{Core.atlas.find(name + "-wing-front")} : frames("-wing-front", 8);
    }

    /** How much longer or shorter than normal each tile takes when the cutter works on this many at once. */
    float strain(int tiles){
        return Mathf.lerp(lightLoad, fullLoad, (tiles - 1f) / (maxWidth - 1f));
    }

    /** The seconds a tile takes, from the lightest load to the full one. */
    String seconds(float ticks){
        return Core.bundle.format("eclipse-boring.seconds", Strings.autoFixed(ticks * lightLoad / 60f, 1), Strings.autoFixed(ticks * fullLoad / 60f, 1));
    }

    TextureRegion[] frames(String part, int count){
        TextureRegion[] frames = new TextureRegion[count];
        for(int i = 0; i < count; i++) frames[i] = Core.atlas.find(name + part + i);
        return frames;
    }

    @Override
    public void setStats(){
        //each machine blasts every other tile
        stats.timePeriod = blastTime * tilesPerCharge * 2f;
        super.setStats();
        stats.add(routeStat, Core.bundle.format("stat.eclipse-boring-route-value", maxLength, maxWidth));
        stats.add(timeStat, seconds(blastTime));
        stats.add(dissolveStat, table -> {
            table.row();
            for(RockType type : RockType.values()){
                table.table(Styles.grayPanel, t -> {
                    t.left().margin(8f).defaults().left();
                    t.table(head -> {
                        head.image().color(type.color).size(16f).padRight(8f);
                        head.add(type.localized()).padRight(10f);
                        head.add(seconds(dissolveTime * type.time)).color(Color.lightGray);
                    }).row();
                    t.table(liquids -> {
                        for(Liquid liquid : type.dissolvedBy) liquids.add(StatValues.displayLiquid(liquid, dissolveReagent, false)).padRight(10f);
                    });
                }).growX().pad(3f).row();
            }
        });
        stats.add(wearStat, Core.bundle.format("stat.eclipse-boring-wear-value", Strings.autoFixed(blastWear * 100f, 1), Strings.autoFixed(dissolveWear * 100f, 1)));
    }

    @Override
    public void setBars(){
        super.setBars();
        addBar("eclipse-boring-reagent", (BoringBuild b) -> b.reagent() == null ? null : new Bar(
            () -> b.reagent() == null ? "" : b.reagent().localizedName,
            () -> b.reagent() == null ? Color.clear : b.reagent().barColor(),
            () -> b.reagent() == null ? 0f : b.liquids.get(b.reagent()) / liquidCapacity));
        addBar("eclipse-boring-waste", (BoringBuild b) -> b.softened() == null ? null : new Bar(
            () -> b.softened() == null ? "" : b.softened().waste.localizedName,
            () -> b.softened() == null ? Color.clear : b.softened().waste.barColor(),
            () -> b.softened() == null ? 0f : b.liquids.get(b.softened().waste) / liquidCapacity));
        addBar("eclipse-boring-wear", (BoringBuild b) -> new Bar(
            () -> Core.bundle.format("bar.eclipse-boring-wear", Mathf.round(b.wear * 100f)),
            () -> b.wear >= 1f ? Pal.remove : b.wear >= worn ? Pal.lightOrange : Pal.gray,
            () -> b.wear));
        addBar("eclipse-boring-status", (BoringBuild b) -> new Bar(b::statusText, b::statusColor, () -> 1f));
        addBar("eclipse-boring-progress", (BoringBuild b) -> new Bar(
            () -> Core.bundle.format("bar.eclipse-boring-progress", b.remaining),
            () -> Pal.accent,
            () -> b.digging && b.total > 0 ? 1f - b.remaining / (float)b.total : 0f));
    }

    /** Cryofluid, only while blasting. */
    class Coolant extends ConsumeLiquid{
        Coolant(){
            super(Liquids.cryofluid, blastCoolant / blastTime / 2f);
        }

        @Override
        public float efficiency(Building build){
            return ((BoringBuild)build).dissolving ? 1f : super.efficiency(build);
        }

        @Override
        public void update(Building build){
            if(!((BoringBuild)build).dissolving) super.update(build);
        }
    }

    /** The chosen reagent, only while dissolving. The longer a tile takes, the slower it is used: a tile always needs the same. */
    class Reagent extends ConsumeLiquidFilter{
        Reagent(){
            super(liquid -> Structs.contains(RockType.reagents, liquid), dissolveReagent / dissolveTime / 2f);
            multiplier = build -> ((BoringBuild)build).reagentUse();
        }

        @Override
        public Liquid getConsumed(Building build){
            return ((BoringBuild)build).reagent();
        }

        @Override
        public float efficiency(Building build){
            return ((BoringBuild)build).dissolving ? super.efficiency(build) : 1f;
        }

        @Override
        public void update(Building build){
            if(((BoringBuild)build).dissolving) super.update(build);
        }

        /** The block lists them itself, by the rock they dissolve. */
        @Override
        public void display(Stats stats){}
    }

    /** The tile in a row and lane as seen by a machine standing here. */
    static int at(int x, int y, int rotation, int row, int lane){
        int dx = Geometry.d4x(rotation), dy = Geometry.d4y(rotation);
        //a 2x2 block covers its tile and the next one up and to the right
        int from = dx != 0 ? x : y, across = dx != 0 ? y : x;
        int ahead = dx + dy > 0 ? from + 2 + row : from - 1 - row;
        int side = (dx != 0 ? dx : -dy) > 0 ? across + 1 + lane : across - lane;
        return dx != 0 ? Point2.pack(ahead, side) : Point2.pack(side, ahead);
    }

    /** Rows between two machines standing here that could be a pair, or -1: they must face each other on one line. */
    int rowsBetween(int x, int y, int rotation, Tile other, int otherRotation){
        if((rotation + 2) % 4 != otherRotation) return -1;
        int dx = Geometry.d4x(rotation), dy = Geometry.d4y(rotation);
        int along = (other.x - x) * dx + (other.y - y) * dy, across = (other.x - x) * dy + (other.y - y) * dx;
        int rows = along - size;
        return across == 0 && rows >= 1 && rows <= maxLength ? rows : -1;
    }

    /** Rock, or rock dug earlier: a tunnel can be widened, and a lost machine put back. */
    static boolean rockOnce(int pos){
        return TunnelExcavation.isRock(Point2.x(pos), Point2.y(pos)) || TunnelExcavation.isOpen(Point2.x(pos), Point2.y(pos));
    }

    boolean touchesRock(int x, int y, int rotation){
        return rockOnce(at(x, y, rotation, 0, 0)) && rockOnce(at(x, y, rotation, 0, -1));
    }

    @Override
    public boolean canPlaceOn(Tile tile, Team team, int rotation){
        return touchesRock(tile.x, tile.y, rotation);
    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid){
        super.drawPlace(x, y, rotation, valid);
        float wx = x * tilesize + offset, wy = y * tilesize + offset;
        float dx = Geometry.d4x(rotation) * tilesize, dy = Geometry.d4y(rotation) * tilesize;
        if(!touchesRock(x, y, rotation)){
            drawPlaceText(Core.bundle.get("eclipse-boring.no-rock"), x, y, false);
            Drawf.dashLine(Pal.remove, wx + dx, wy + dy, wx + dx * 3f, wy + dy * 3f);
            return;
        }
        int rows = maxLength;
        for(Building b : player.team().data().getBuildings(this)){
            int between = rowsBetween(x, y, rotation, b.tile, b.rotation);
            if(between == -1) continue;
            rows = Math.min(rows, between);
            Drawf.square(b.x, b.y, size * tilesize / 2f + 1f, Pal.place);
        }
        Drawf.dashLine(Pal.accent, wx + dx, wy + dy, wx + dx * (rows + 1), wy + dy * (rows + 1));
    }

    /** What a route takes and does, for the menu; worked out again when anything it depends on changes. */
    class Survey{
        final IntSeq rock = new IntSeq(), kept = new IntSeq();
        /** Tiles of rock by {@link RockType}, and how many of them the chosen reagent dissolves. */
        final int[] types = new int[RockType.values().length];
        final int dissolved;
        /** The tiles to blast and to dissolve, each counted by the {@link #strain} it is dug under: what sets the time, power and coolant. */
        float blastLoad, dissolveLoad;
        /** Rows with rock in them, counting what was dug already. */
        int rows;
        final boolean outcrop;
        /** The loads on supports once it is dug. */
        final TunnelStability after;

        Survey(BoringBuild b, int length){
            for(int row = 0; row < length; row++){
                boolean any = false;
                int hard = 0, soft = 0;
                for(int lane = -b.width / 2; lane < b.width / 2; lane++){
                    int pos = b.at(row, lane);
                    any |= rockOnce(pos);
                    Tile tile = world.tile(pos);
                    if(!TunnelExcavation.isRock(tile)) continue;
                    (TunnelExcavation.isProtected(tile, b.team) ? kept : rock).add(pos);
                    RockType type = RockType.of(tile.block());
                    types[type.ordinal()]++;
                    if(type == b.softened()) soft++;
                    else hard++;
                }
                if(any) rows++;
                blastLoad += hard * strain(hard);
                dissolveLoad += soft * strain(soft);
            }
            dissolved = b.softened() == null ? 0 : types[b.softened().ordinal()];
            outcrop = TunnelExcavation.isOutcrop(rock);
            after = TunnelExcavation.planDig(rock);
        }

        /** Why this route can't be dug, as a bundle key, or null. */
        @Nullable String problem(){
            return kept.size > 0 ? "eclipse-boring.protected" : rock.isEmpty() ? "eclipse-boring.nothing" : rows < minRock && !outcrop ? "eclipse-boring.thin" : null;
        }
    }

    public class BoringBuild extends AnimatedBuild implements MachineStatus.Explained, RepairDispatchBay.Wearing{
        /** The position of the other machine, or -1. Kept when it is destroyed: a new one in its place takes over. */
        public int link = -1;
        /** Tiles across the route, always even: half of them on each side of the centre line. */
        public int width = 2;
        /** 0: blast everything. Otherwise the reagent to dissolve with, counted from 1 in {@link RockType#reagents}. */
        public int method;
        public boolean digging;
        /** Rock tiles when the job began, for the progress bar. */
        public int total;
        /** Ticks a pair would have needed for what is done on {@link #face}, and tiles' worth of explosives placed. */
        public float progress;
        public int charge;
        /** 0-1, see {@link #worn}. */
        public float wear;

        /** This machine's current row, or -1 when the route is clear. */
        int row = -1;
        /** The rock of that row it works on now, whether that is dissolved, and the ticks a pair needs for it. */
        final IntSeq face = new IntSeq();
        boolean dissolving;
        float work;
        /** Rock left on the whole route. */
        int remaining;
        int seen = -1;
        /** Explosives needed now, in tiles. */
        int needs;
        @Nullable Survey survey;
        int surveyed = -1;

        /** For drawing: tiles the cutter has driven out of its dock (-1: put it where it belongs), and how far its side lanes are out, 0-1. */
        float out = -1f, spread;

        int at(int row, int lane){
            return BoringMachineBlock.at(tile.x, tile.y, rotation, row, lane);
        }

        int rowsTo(Building other){
            return rowsBetween(tile.x, tile.y, rotation, other.tile, other.rotation);
        }

        boolean canPair(@Nullable Building other){
            return other instanceof BoringBuild && other.block == block && other.team == team && rowsTo(other) != -1;
        }

        /** The machine at the other end, if it is there and linked back. */
        public @Nullable BoringBuild partner(){
            return link != -1 && world.build(link) instanceof BoringBuild b && b.pos() == link && b.link == pos() && canPair(b) ? b : null;
        }

        //region link and settings

        public @Nullable Liquid reagent(){
            return method == 0 ? null : RockType.reagents[method - 1];
        }

        /** The rock that is dissolved instead of blasted, or null. */
        public @Nullable RockType softened(){
            return method == 0 ? null : RockType.dissolvedBy(reagent());
        }

        /** For copies and schematics, which turn and mirror points: where the other machine is, then the width and the method as lengths. */
        @Override
        public Point2[] config(){
            return layout(link, width, method);
        }

        public Point2[] layout(int link, int width, int method){
            return new Point2[]{link == -1 ? new Point2() : Point2.unpack(link).sub(tile.x, tile.y), new Point2(width, 0), new Point2(method, 0)};
        }

        void setLayout(Point2[] layout){
            if(layout.length != 3) return;
            Point2 to = layout[0];
            setLayout(to.x == 0 && to.y == 0 ? -1 : Point2.pack(tile.x + to.x, tile.y + to.y),
                Math.abs(layout[1].x) + Math.abs(layout[1].y), Math.abs(layout[2].x) + Math.abs(layout[2].y));
        }

        void setLayout(int to, int width, int method){
            width = Mathf.clamp(width / 2 * 2, 2, maxWidth);
            method = Mathf.clamp(method, 0, RockType.reagents.length);
            BoringBuild before = partner();
            if(before != null && to == link && width == this.width && method == this.method) return;
            if(before != null){
                before.digging = false;
                if(before.pos() != to) before.link = -1;
            }
            digging = false;
            link = to;
            this.width = width;
            if(this.method != method) progress = 0f;
            this.method = method;
            lookAgain();
            if(to == -1 || !(world.build(to) instanceof BoringBuild b) || b.pos() != to || !canPair(b)) return;
            if(b.link == pos() && b.width == width && b.method == method){
                //put back where a machine was lost, with the same settings: go on with its job
                b.pair(this);
                return;
            }
            BoringBuild other = b.partner();
            if(other != null && other != this){
                other.link = -1;
                other.digging = false;
            }
            b.digging = false;
            pair(b);
        }

        /** Makes the other machine the second half of this one's job. */
        void pair(BoringBuild other){
            other.link = pos();
            other.width = width;
            if(other.method != method) other.progress = 0f;
            other.method = method;
            other.digging = digging;
            other.total = total;
            lookAgain();
            other.lookAgain();
        }

        /** The link, the width or the method changed: nothing worked out from them holds any more. */
        void lookAgain(){
            seen = surveyed = row = -1;
            dissolving = false;
        }

        void setDigging(boolean on){
            BoringBuild other = partner();
            if(on && (other == null || problem() != null)) return;
            look();
            digging = on;
            if(on) total = remaining;
            if(other != null){
                other.digging = on;
                other.total = total;
            }
        }

        /** What the route takes, or null without a second machine. */
        @Nullable Survey survey(){
            BoringBuild other = partner();
            if(other == null) return null;
            if(survey == null || surveyed != TunnelExcavation.changes){
                survey = new Survey(this, rowsTo(other));
                surveyed = TunnelExcavation.changes;
            }
            return survey;
        }

        /** Why digging can't start, as a bundle key, or null. */
        public @Nullable String problem(){
            Survey s = survey();
            return s != null ? s.problem() : link == -1 ? "eclipse-boring.unlinked" : "eclipse-boring.lost";
        }

        @Override
        public boolean onConfigureBuildTapped(Building other){
            if(!(other instanceof BoringBuild) || other.team != team) return super.onConfigureBuildTapped(other);
            if(other == this){
                deselect();
            }else if(!canPair(other)){
                ui.showInfoToast(Core.bundle.format("eclipse-boring.cant-link", maxLength), 4f);
            }else{
                configure(layout(link == other.pos() ? -1 : other.pos(), width, method));
            }
            return false;
        }

        //endregion
        //region supplies and wear

        @Override
        public boolean acceptItem(Building source, Item item){
            return item == Items.surgeAlloy ? items.get(item) < getMaximumAccepted(item) : super.acceptItem(source, item);
        }

        /** Surge alloy only for the wear there is. */
        @Override
        public int getMaximumAccepted(Item item){
            return item == Items.surgeAlloy ? (int)(wear / wearPerService + 0.001f) : super.getMaximumAccepted(item);
        }

        @Override
        public boolean acceptLiquid(Building source, Liquid liquid){
            return liquid == Liquids.cryofluid || liquid == reagent();
        }

        float powerUse(){
            return dissolving ? dissolvePower / dissolveTime / softened().time / 2f : blastPower / blastTime / 2f;
        }

        /** Share of the normal rate at which reagent is used, and waste made. */
        float reagentUse(){
            return softened() == null || face.isEmpty() ? 1f : 1f / softened().time / strain(face.size);
        }

        @Override
        public float wear(){
            return wear;
        }

        @Override
        public void addWear(float amount){
            wear = Mathf.clamp(wear + amount);
        }

        @Override
        public float efficiencyScale(){
            return wear >= worn ? wornSpeed : 1f;
        }

        boolean wasteFull(){
            return dissolving && liquids.get(softened().waste) >= liquidCapacity - 0.001f;
        }

        /** Has what it needs, and nothing else is in the way. */
        boolean able(){
            return canConsume() && wear < 1f && !wasteFull();
        }

        @Override
        public boolean blocked(MachineStatus.Status s){
            if(wasteFull()) s.set(MachineStatus.Kind.outputFull, softened().waste, 0f);
            else if(dissolving && liquids.get(reagent()) <= 0.001f) s.set(MachineStatus.Kind.missing, reagent(), 0f);
            else return false;
            return true;
        }

        //endregion
        //region digging

        /** Finds what this machine works on next and the rock left, when the route or the map has changed. */
        void look(){
            if(seen == TunnelExcavation.changes) return;
            seen = TunnelExcavation.changes;
            int before = row;
            boolean dissolved = dissolving;
            row = -1;
            remaining = 0;
            dissolving = false;
            face.clear();
            BoringBuild other = partner();
            if(other == null) return;
            RockType soft = softened();
            IntSeq dissolve = new IntSeq();
            int rows = rowsTo(other);
            for(int i = 0; i < rows; i++){
                for(int lane = -width / 2; lane < width / 2; lane++){
                    int pos = at(i, lane);
                    Tile tile = world.tile(pos);
                    if(!TunnelExcavation.isRock(tile)) continue;
                    if(row == -1) row = i;
                    if(row == i) (RockType.of(tile.block()) == soft ? dissolve : face).add(pos);
                    remaining++;
                }
            }
            dissolving = face.isEmpty() && !dissolve.isEmpty();
            if(dissolving) face.addAll(dissolve);
            work = face.size * strain(face.size) * (dissolving ? dissolveTime * soft.time : blastTime);
            if(before != -1 && (row != before || dissolving != dissolved)) progress = 0f;
        }

        @Override
        public boolean shouldConsume(){
            if(!digging || wear >= 1f || wasteFull()) return false;
            BoringBuild other = partner();
            //when one can't go on, both stop
            return other != null && remaining > 0 && other.able();
        }

        /** The explosives needed now are in place already. */
        @Override
        public boolean consumeTriggerValid(){
            return charge >= needs;
        }

        @Override
        public void updateTile(){
            while(wear > 0f && items.has(Items.surgeAlloy)){
                items.remove(Items.surgeAlloy, 1);
                addWear(-wearPerService);
            }
            if(link != -1 && world.build(link) instanceof BoringBuild b && b.pos() == link && b.link == -1 && canPair(b)) pair(b);
            BoringBuild other = partner();
            boolean working = false;
            look();
            if(digging && other != null){
                other.look();
                if(remaining == 0){
                    digging = other.digging = false;
                    if(!headless && team == player.team()) ui.hudfrag.showToast(new TextureRegionDrawable(uiIcon), Core.bundle.get("eclipse-boring.finished"));
                }else{
                    TunnelExcavation.hold(pos(), headX(), headY());
                    boolean lastRow = row + other.row == rowsTo(other) - 1;
                    //whoever has started on it
                    boolean mine = !lastRow || progress > other.progress || (progress == other.progress && pos() < other.pos());
                    needs = mine && !dissolving ? face.size : 0;
                    while(charge < needs && (cheating() || canCharge())){
                        if(!cheating()) consume();
                        charge += tilesPerCharge;
                    }
                    working = efficiency > 0f && other.efficiency > 0f && charge >= needs && other.charge >= other.needs;
                    if(working && dissolving) handleLiquid(this, softened().waste, Math.min(dissolveReagent / dissolveTime * reagentUse() / 2f * edelta(), liquidCapacity - liquids.get(softened().waste)));
                    if(working && mine) dig(Math.min(edelta(), other.edelta()) * (lastRow ? 1f : 0.5f));
                }
            }
            //waste, and what is left of a reagent no longer in use
            for(RockType type : RockType.values()) dumpLiquid(type.waste);
            for(Liquid liquid : RockType.reagents) if(liquid != reagent()) dumpLiquid(liquid);

            animate(working);
            moveCutter(other != null);
            if(working && !headless) sparks();
        }

        boolean canCharge(){
            for(ItemStack stack : explosives.items) if(!items.has(stack.item, stack.amount)) return false;
            return true;
        }

        void dig(float ticks){
            progress = Math.min(progress + ticks, work);
            //clients wait for the server's word
            if(progress < work || net.client()) return;
            charge -= needs;
            progress = 0f;
            float wear = face.size * (dissolving ? dissolveWear : blastWear);
            addWear(wear);
            partner().addWear(wear);
            TunnelExcavation.excavate(new IntSeq(face), !dissolving);
        }

        /** The middle of the cutter's front, in tiles: before the rock it works on. */
        float headX(){
            return (Point2.x(at(row, 0)) + Point2.x(at(row, -1))) / 2f - Geometry.d4x(rotation);
        }

        float headY(){
            return (Point2.y(at(row, 0)) + Point2.y(at(row, -1))) / 2f - Geometry.d4y(rotation);
        }

        //endregion
        //region texts and menu

        /** The first thing to put right, or what it is doing. */
        public String statusText(){
            if(!digging){
                String problem = problem();
                return Core.bundle.get(problem != null ? problem : wear >= 1f ? "eclipse-boring.worn" : "eclipse-boring.ready");
            }
            BoringBuild other = partner();
            if(other == null) return Core.bundle.get("eclipse-boring.lost");
            BoringBuild waiting = waiting(other);
            if(waiting == null) return Core.bundle.get(dissolving ? "eclipse-boring.dissolving" : "eclipse-boring.digging");
            String text = waiting.wear >= 1f ? Core.bundle.get("eclipse-boring.worn") : MachineStatus.of(waiting).text();
            return waiting == this ? text : Core.bundle.format("eclipse-boring.other", text);
        }

        public Color statusColor(){
            BoringBuild other = partner();
            if(!digging) return problem() != null ? Pal.gray : wear >= 1f ? Pal.remove : Pal.accent;
            return other == null || waiting(other) != null ? Pal.remove : Pal.heal;
        }

        /** The machine of the pair that can't go on, this one first, or null. The other one only waits for it. */
        @Nullable BoringBuild waiting(BoringBuild other){
            return !able() ? this : !other.able() ? other : null;
        }

        @Override
        public void buildConfiguration(Table table){
            table.background(Styles.black6);
            table.margin(8f);
            table.table(t -> {
                t.add("@eclipse-boring.width").color(Color.lightGray).padRight(8f);
                t.button(Icon.leftOpenSmall, Styles.cleari, () -> configure(layout(link, width - 2, method))).size(44f).disabled(b -> digging || width <= 2);
                t.label(() -> width + "").width(30f).get().setAlignment(Align.center);
                t.button(Icon.rightOpenSmall, Styles.cleari, () -> configure(layout(link, width + 2, method))).size(44f).disabled(b -> digging || width >= maxWidth);
            }).left().row();
            table.table(t -> {
                Survey[] shown = {null};
                Runnable rebuild = () -> {
                    t.clear();
                    t.defaults().left().width(340f);
                    shown[0] = survey();
                    if(shown[0] != null) describe(t, shown[0]);
                };
                rebuild.run();
                t.update(() -> {
                    if(survey() == shown[0]) return;
                    rebuild.run();
                    table.pack();
                });
            }).row();
            table.label(this::statusText).update(l -> l.setColor(statusColor() == Pal.gray ? Color.lightGray : statusColor())).width(340f).wrap().padTop(4f).left().row();
            table.button("", Styles.flatt, () -> configure(!digging)).size(340f, 46f).padTop(6f)
                .update(b -> b.setText(Core.bundle.get(digging ? "eclipse-boring.cancel" : "eclipse-boring.start")))
                .disabled(b -> !digging && problem() != null);
        }

        /** The rock on the route, how to dig it, what that takes and what it does to the machines and supports. */
        void describe(Table t, Survey s){
            if(s.rock.isEmpty()) return;
            int tiles = s.rock.size, blasted = tiles - s.dissolved;
            t.table(rock -> {
                rock.left();
                for(RockType type : RockType.values()){
                    int count = s.types[type.ordinal()];
                    if(count == 0) continue;
                    rock.image().color(type.color).size(14f).padRight(6f);
                    rock.add(Core.bundle.format("eclipse-boring.rock", count, type.localized())).color(Color.lightGray).left().row();
                }
            }).padTop(4f).row();
            t.table(methods -> {
                methods.left();
                method(methods, 0, new TextureRegionDrawable(explosives.items[0].item.uiIcon));
                for(int i = 0; i < RockType.reagents.length; i++){
                    if(method == i + 1 || s.types[RockType.dissolvedBy(RockType.reagents[i]).ordinal()] > 0) method(methods, i + 1, new TextureRegionDrawable(RockType.reagents[i].uiIcon));
                }
            }).padTop(4f).row();
            t.add(method == 0 ? Core.bundle.get("eclipse-boring.blast") : Core.bundle.format(blasted > 0 ? "eclipse-boring.dissolve-part" : "eclipse-boring.dissolve", reagent().localizedName)).wrap().row();

            float blastTicks = s.blastLoad * blastTime, dissolveTicks = s.dissolved == 0 ? 0f : s.dissolveLoad * dissolveTime * softened().time;
            t.add(Core.bundle.format("eclipse-boring.route", tiles, UI.formatTime(blastTicks + dissolveTicks))).padTop(6f).row();
            t.table(cost -> {
                cost.left();
                if(blasted > 0){
                    for(ItemStack stack : explosives.items) amount(cost, stack.item.uiIcon, Mathf.ceil(blasted / (float)tilesPerCharge) * stack.amount);
                    amount(cost, Liquids.cryofluid.uiIcon, Mathf.round(s.blastLoad * blastCoolant));
                }
                if(s.dissolved > 0) amount(cost, reagent().uiIcon, Mathf.round(s.dissolved * dissolveReagent));
                cost.image(Icon.powerSmall).size(24f).padRight(4f).color(Pal.power);
                cost.add(UI.formatAmount((long)(s.blastLoad * blastPower + s.dissolveLoad * dissolvePower)));
            }).row();
            if(s.dissolved > 0) t.table(waste -> {
                waste.left().add("@eclipse-boring.waste").color(Color.lightGray).padRight(6f);
                amount(waste, softened().waste.uiIcon, Mathf.round(s.dissolved * dissolveReagent));
            }).row();
            float added = blasted * blastWear + s.dissolved * dissolveWear;
            t.label(() -> {
                float most = partner() == null ? wear : Math.max(wear, partner().wear);
                return (most + added >= 1f ? "[scarlet]" : most + added >= worn ? "[orange]" : "[lightgray]") + Core.bundle.format("eclipse-boring.wear", Mathf.round(most * 100f), Mathf.round(added * 100f));
            }).wrap().row();

            int loose = s.after.largestLoose();
            if(loose > TunnelExcavation.looseSafe) t.add(Core.bundle.format("eclipse-boring.loose", loose, TunnelExcavation.looseSafe)).color(Pal.remove).wrap().row();
            float most = 0f;
            for(TunnelStability.Pillar p : s.after.pillars) if(!p.tiles.isEmpty()) most = Math.max(most, p.stress());
            if(most > 0f) t.add(Core.bundle.format("eclipse-boring.stress", Mathf.round(most * 100f))).color(TunnelStability.color(most)).wrap().row();
        }

        void method(Table t, int index, Drawable icon){
            ImageButton button = t.button(icon, Styles.clearTogglei, 32f, () -> configure(layout(link, width, index))).size(48f).padRight(4f)
                .checked(b -> method == index).disabled(b -> digging).get();
            button.addListener(new Tooltip(tip -> tip.background(Styles.black6).margin(4f).add(index == 0 ? Core.bundle.get("eclipse-boring.blast") : RockType.reagents[index - 1].localizedName)));
        }

        void amount(Table t, TextureRegion icon, int amount){
            t.image(icon).size(24f).padRight(4f);
            t.add(amount + "").padRight(12f);
        }

        @Override
        public void drawConfigure(){
            super.drawConfigure();
            Survey s = survey();
            if(s == null){
                for(Building b : team.data().getBuildings(block)){
                    if(b != this && canPair(b)) Drawf.square(b.x, b.y, size * tilesize / 2f + 1f + Mathf.absin(Time.time, 4f, 1f), Pal.place);
                }
                return;
            }
            Building other = partner();
            Drawf.square(other.x, other.y, size * tilesize / 2f + 1f, Pal.place);
            for(int i = 0; i < s.rock.size; i++){
                Tile tile = world.tile(s.rock.get(i));
                RockType type = RockType.of(tile.block());
                //rock that is dissolved stands out from what is blasted
                tint(tile.pos(), type.color, type == softened() ? 0.6f : 0.3f);
            }
            for(int i = 0; i < s.kept.size; i++) tint(s.kept.get(i), Pal.remove, 0.5f);
            //a mark on every tile that would hang, small enough to leave the rock's colour to see
            Draw.color(Pal.remove);
            for(IntSeq group : s.after.loose){
                if(group.size > TunnelExcavation.looseSafe) for(int i = 0; i < group.size; i++) Fill.square(Point2.x(group.get(i)) * tilesize, Point2.y(group.get(i)) * tilesize, 0.8f, 45f);
            }
            int near = at(0, width / 2 - 1), far = at(rowsTo(other) - 1, -width / 2);
            float x1 = Math.min(Point2.x(near), Point2.x(far)) - 0.5f, y1 = Math.min(Point2.y(near), Point2.y(far)) - 0.5f;
            float x2 = Math.max(Point2.x(near), Point2.x(far)) + 0.5f, y2 = Math.max(Point2.y(near), Point2.y(far)) + 0.5f;
            Drawf.dashRect(Pal.accent, x1 * tilesize, y1 * tilesize, (x2 - x1) * tilesize, (y2 - y1) * tilesize);
            Draw.reset();
        }

        void tint(int pos, Color color, float alpha){
            Draw.color(color, alpha);
            Fill.square(Point2.x(pos) * tilesize, Point2.y(pos) * tilesize, tilesize / 2f - 0.5f);
            Draw.color();
        }

        //endregion
        //region drawing

        /** How much of the current rock is done, 0-1. */
        float done(){
            return work <= 0f ? 0f : progress / work;
        }

        /**
         * Tiles the cutter stands ahead of the edge of the rock. It cuts holes for the charges and backs off before they go
         * up; reagent it sprays from a distance, then clears away what has softened.
         */
        float ahead(){
            float done = done();
            if(dissolving) return done < sprayed ? -0.4f : 0.3f;
            return done < charged ? 0.1f + 0.2f * done : -0.6f;
        }

        void moveCutter(boolean paired){
            boolean busy = digging && paired && row != -1;
            float target = busy ? Math.max(row + ahead(), 0f) : 0f;
            if(out < 0f){
                out = target;
                spread = busy ? 1f : 0f;
            }
            //at its rock it moves carefully, on the way there and back it hurries
            out = Mathf.approachDelta(out, target, busy && Math.abs(target - out) < 2f ? 0.025f : 0.08f);
            spread = Mathf.approachDelta(spread, busy ? 1f : 0f, 0.02f);
        }

        public boolean cutting(){
            return digging && animWarmup > 0.01f;
        }

        /** The middle of the cutter. */
        public float cutterX(){
            return x + Geometry.d4x(rotation) * Math.max(out, 0f) * tilesize;
        }

        public float cutterY(){
            return y + Geometry.d4y(rotation) * Math.max(out, 0f) * tilesize;
        }

        /** Rubble from the rock being cut, drops of the reagent, and smoke from a worn machine. */
        void sparks(){
            int pos = face.random();
            float dx = Geometry.d4x(rotation), dy = Geometry.d4y(rotation);
            float edgeX = Point2.x(pos) * tilesize - dx * tilesize / 2f, edgeY = Point2.y(pos) * tilesize - dy * tilesize / 2f;
            float along = Mathf.range(tilesize / 2f);
            if(dissolving && done() < sprayed){
                if(Mathf.chanceDelta(0.12f * width)) spray.at(edgeX - dx * 3f - dy * along, edgeY - dy * 3f + dx * along, rotdeg(), reagent().color);
                if(Mathf.chanceDelta(0.02f * width)) fumes.at(edgeX + dx * 4f - dy * along, edgeY + dy * 4f + dx * along, reagent().color);
            }else if(ahead() > 0f && Math.abs(row + ahead() - out) < 0.2f && Mathf.chanceDelta(0.07f * width)){
                chips.at(edgeX - dy * along, edgeY + dx * along, rotdeg() + 180f, world.tile(pos).block().mapColor);
            }
            if(wear >= worn && Mathf.chanceDelta(0.04f + 0.2f * (wear - worn))) wornSmoke.at(cutterX() + Mathf.range(5f), cutterY() + Mathf.range(5f));
        }

        @Override
        public void draw(){
            boolean docked = out <= 0.01f && spread <= 0.01f;
            Draw.z(Layer.block);
            Draw.rect(baseRegion, x, y, rotdeg());
            BoringBuild other = partner();
            if(other != null){
                if(digging) drawFace();
                if(pos() < other.pos()) drawBeam(other);
            }
            if(!docked) Draw.z(cutterLayer);
            if(out > 0.5f) Drawf.shadow(cutterX(), cutterY(), size * tilesize * 1.6f);
            drawCutter(cutterX(), cutterY());
            Draw.rect(topRegion, x, y, rotdeg());
            Draw.reset();
        }

        void drawCutter(float cx, float cy){
            float dx = Geometry.d4x(rotation), dy = Geometry.d4y(rotation);
            //a track's pattern repeats every 2 units
            int step = (int)(Math.max(out, 0f) * tilesize / 2f * trackFrames) % trackFrames;
            int frame = (int)(totalProgress() / 3f) % frontRegions.length;
            int lanes = spread > 0.01f ? width / 2 - 1 : 0;
            for(int i = lanes; i > 0; i--) for(int side = -1; side <= 1; side += 2){
                drawWing(wingTrackRegions[step], cx, cy, i, side);
                drawWing(wingRegion, cx, cy, i, side);
            }
            Draw.rect(trackRegions[step], cx, cy, rotdeg());
            Draw.rect(bodyRegion, cx, cy, rotdeg());
            if(discs){
                for(int i = lanes; i >= 0; i--) for(int side = -1; side <= 1; side += 2){
                    //each turns against its neighbours
                    int turn = i % 2 == 0 ? side : -side;
                    float across = (0.5f + i * spread) * tilesize * side;
                    Draw.yscl = turn;
                    Draw.rect(discRegion, cx + dx * discAhead - dy * across, cy + dy * discAhead + dx * across, totalProgress() * 5f * turn);
                    Draw.yscl = 1f;
                }
            }
            for(int i = lanes; i > 0; i--) for(int side = -1; side <= 1; side += 2) drawWing(wingFrontRegions[frame], cx, cy, i, side);
            Draw.rect(frontRegions[frame], cx, cy, rotdeg());
        }

        /** One lane beside the middle two, mirrored on the right; it slides out from under them. */
        void drawWing(TextureRegion region, float cx, float cy, int index, int side){
            float across = (0.5f + index * spread) * tilesize * side;
            Draw.yscl = side;
            Draw.rect(region, cx - Geometry.d4y(rotation) * across, cy + Geometry.d4x(rotation) * across, rotdeg());
            Draw.yscl = 1f;
        }

        /** What the work has done to the rock so far: cracks that glow before the blast, or reagent that soaks in and bubbles. */
        void drawFace(){
            float done = done();
            if(done <= 0f) return;
            Draw.z(Layer.blockAfterCracks);
            for(int i = 0; i < face.size; i++){
                int pos = face.get(i);
                float tx = Point2.x(pos) * tilesize, ty = Point2.y(pos) * tilesize;
                if(dissolving){
                    Draw.color(reagent().color, 0.75f * Math.min(done / sprayed, 1f));
                    Fill.square(tx, ty, tilesize / 2f);
                    Draw.color(Color.black, 0.45f * Mathf.curve(done, sprayed, 1f));
                    Fill.square(tx, ty, tilesize / 2f);
                    for(int bubble = 0; bubble < 5; bubble++){
                        float age = (Time.time / 55f + Mathf.randomSeed(pos + bubble * 7L, 1f)) % 1f;
                        Draw.color(reagent().color, Color.white, 0.55f);
                        Draw.alpha(done * (1f - age));
                        Lines.stroke(0.5f);
                        Lines.circle(tx + Mathf.randomSeedRange(pos + bubble * 13L, 3f), ty + Mathf.randomSeedRange(pos + bubble * 17L, 3f), 0.4f + age * 1.3f);
                    }
                }else{
                    TextureRegion[] cracks = renderer.blocks.cracks[0];
                    float lit = Mathf.curve(done, charged, 0.95f);
                    Draw.color(Tmp.c1.set(0.12f, 0.12f, 0.12f, 1f).lerp(Pal.lightOrange, lit * (0.7f + Mathf.absin(Time.time, 2.5f, 0.3f))));
                    Draw.alpha(0.15f + 0.45f * done + 0.4f * lit);
                    Draw.rect(cracks[Mathf.clamp((int)(done * cracks.length), 0, cracks.length - 1)], tx, ty, Mathf.randomSeed(pos, 3) * 90f);
                }
            }
            Draw.color();
        }

        /** From one cutter's nose to the other's, through the dark rock between them, and on the ground behind them back to the docks. */
        void drawBeam(BoringBuild other){
            float strength = (0.35f + 0.65f * warmup()) * Renderer.laserOpacity;
            if(strength <= 0f) return;
            float dx = Geometry.d4x(rotation) * size * tilesize / 2f, dy = Geometry.d4y(rotation) * size * tilesize / 2f;
            Draw.z(cutterLayer - 0.5f);
            beam(x + dx, y + dy, cutterX(), cutterY(), strength);
            beam(other.x - dx, other.y - dy, other.cutterX(), other.cutterY(), strength);
            Draw.z(Layer.darkness + 0.1f);
            beam(cutterX() + dx, cutterY() + dy, other.cutterX() - dx, other.cutterY() - dy, strength);
            Draw.color();
        }

        void beam(float x1, float y1, float x2, float y2, float strength){
            Draw.color(Pal.accent, strength * (0.35f + Mathf.absin(Time.time, 5f, 0.12f)));
            Lines.stroke(2f);
            Lines.line(x1, y1, x2, y2, false);
            Draw.color(Pal.accent, Color.white, 0.6f);
            Draw.alpha(strength);
            Lines.stroke(0.8f);
            Lines.line(x1, y1, x2, y2, false);
        }

        @Override
        public void drawLight(){
            super.drawLight();
            if(cutting()) Drawf.light(cutterX(), cutterY(), TunnelLight.headReach * tilesize, Pal.accent, 0.5f * animWarmup);
        }

        @Override
        public double sense(LAccess sensor){
            if(sensor == LAccess.progress) return digging && total > 0 ? 1f - remaining / (float)total : 0f;
            return super.sense(sensor);
        }

        //endregion

        @Override
        public void write(Writes write){
            super.write(write);
            write.i(link);
            write.b(width);
            write.b(method);
            write.bool(digging);
            write.i(total);
            write.f(progress);
            write.i(charge);
            write.f(wear);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            int to = read.i(), across = read.b(), by = read.b();
            //the server sends this again and again: an open menu stays as it is when nothing changed
            if(to != link || across != width || by != method) lookAgain();
            link = to;
            width = across;
            method = by;
            digging = read.bool();
            total = read.i();
            progress = read.f();
            charge = read.i();
            wear = read.f();
        }
    }
}
