package eclipse.test;

import arc.files.*;
import arc.math.*;
import arc.math.geom.*;
import arc.struct.*;
import arc.util.*;
import arc.util.noise.*;
import eclipse.systems.*;
import mindustry.content.*;
import mindustry.core.GameState.*;
import mindustry.ctype.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.io.*;
import mindustry.maps.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;
import mindustry.world.blocks.power.*;

import static mindustry.Vars.*;
import static eclipse.test.HeadlessTest.*;

/**
 * Builds the staged chemistry factory filmed for the 1.2 trailer. Real ECLIPSE machines connected by pipes and belts;
 * raw inputs come from storage tanks and vaults that the capture mod keeps at a steady level.
 * Usage: TrailerScene &lt;out.msav&gt; &lt;report.txt&gt;
 */
public class TrailerScene{
    static final int W = 150, H = 100;
    static final int liquidLine = 1, itemLine = 2;

    /** Per tile: the building that isn't a line (machines, tanks, containers...), or null. */
    static Building[][] part;
    /** Per tile: line kind (0 none). Lines may run next to each other. */
    static int[][] line;
    /** Tiles no line may use (bridge landings' sides, keep-outs). */
    static boolean[][] reserved;
    /** What a building pushes out on its own: 1 liquids, 2 items. */
    static final ObjectIntMap<Building> dumps = new ObjectIntMap<>();
    static final Seq<String> problems = new Seq<>();
    static final StringBuilder hubTag = new StringBuilder(), storeTag = new StringBuilder(), anchorTag = new StringBuilder();
    static final Seq<Building> machines = new Seq<>();
    static final ObjectMap<Building, String> names = new ObjectMap<>();
    static final Seq<Object[]> hubs = new Seq<>(), stores = new Seq<>();
    static final Seq<Building> batteries = new Seq<>();
    static Building coreBuild;
    /** Expected liquid per conduit tile, to catch mixing. */
    static final IntMap<Liquid> expected = new IntMap<>();

    static Block blk(String n){
        Block b = content.block("eclipse-" + n);
        if(b == null) b = content.block(n);
        if(b == null) throw new IllegalArgumentException("no block " + n);
        return b;
    }

    static Liquid liq(String n){
        Liquid l = content.liquid("eclipse-" + n);
        if(l == null) l = content.liquid(n);
        if(l == null) throw new IllegalArgumentException("no liquid " + n);
        return l;
    }

    static Item itm(String n){
        Item i = content.item("eclipse-" + n);
        if(i == null) i = content.item(n);
        if(i == null) throw new IllegalArgumentException("no item " + n);
        return i;
    }

    // ---- placing ----

    static Building put(Block b, int x, int y, int rot, int dumpKind, String name){
        int o = (b.size - 1) / 2;
        for(int dx = 0; dx < b.size; dx++) for(int dy = 0; dy < b.size; dy++){
            int tx = x - o + dx, ty = y - o + dy;
            if(part[tx][ty] != null || line[tx][ty] != 0) problems.add("overlap at " + tx + "," + ty + " placing " + name);
        }
        Building build = place(b, x, y, rot);
        for(int dx = 0; dx < b.size; dx++) for(int dy = 0; dy < b.size; dy++) part[x - o + dx][y - o + dy] = build;
        if(dumpKind != 0) dumps.put(build, dumpKind);
        names.put(build, name);
        anchorTag.append(name).append(':').append(Strings.autoFixed(build.x / tilesize, 1)).append(',').append(Strings.autoFixed(build.y / tilesize, 1)).append(';');
        return build;
    }

    /** A machine with a recipe ("level:product", or null) that pushes out liquids and/or items. */
    static Building machine(String block, int x, int y, int rot, String config, int dumpKind, String name){
        Building b = put(blk(block), x, y, rot, dumpKind, name);
        if(config != null) b.configure(config);
        machines.add(b);
        return b;
    }

    /** A storage tank kept at a fraction of its capacity by the capture mod (and here while warming up). */
    static Building hub(String liquid, int x, int y, float level, String name){
        Building b = put(blk("polymer-liquid-tank"), x, y, 0, liquidLine, name);
        Liquid l = liq(liquid);
        b.liquids.add(l, b.block.liquidCapacity * level);
        hubs.add(new Object[]{b, l, level});
        hubTag.append(b.tileX()).append(',').append(b.tileY()).append(',').append(l.name).append(',').append(level).append(';');
        return b;
    }

    /** A small regulated junction box: a raw feed (or a sink) where a pipe comes in from the rest of the plant. */
    static Building feed(String liquid, int x, int y, String name){
        Building b = put(blk("polymer-liquid-router"), x, y, 0, liquidLine, name);
        Liquid l = liq(liquid);
        b.liquids.add(l, b.block.liquidCapacity * 0.5f);
        hubs.add(new Object[]{b, l, 0.5f});
        hubTag.append(b.tileX()).append(',').append(b.tileY()).append(',').append(l.name).append(",0.5;");
        return b;
    }

    /** A container or vault whose count of an item is kept at a value (0: a sink). */
    static Building store(Block block, String item, int x, int y, int amount, String name){
        Building b = put(block, x, y, 0, 0, name);
        Item i = itm(item);
        b.items.set(i, amount);
        stores.add(new Object[]{b, i, amount});
        storeTag.append(b.tileX()).append(',').append(b.tileY()).append(',').append(i.name).append(',').append(amount).append(';');
        return b;
    }

    static Building unloader(String item, int x, int y){
        Building b = put(Blocks.unloader, x, y, 0, itemLine, "unloader");
        b.configure(itm(item));
        return b;
    }

    // ---- routing ----

    static final int[] dx = {1, 0, -1, 0}, dy = {0, 1, 0, -1};

    static boolean inside(int x, int y){
        return x >= 1 && y >= 1 && x < W - 1 && y < H - 1;
    }

    /** True if a line of this kind may sit on (x, y): free, and no building that pushes this kind is beside it, except the allowed ones. */
    static boolean ok(int x, int y, int kind, Building a, Building b){
        if(!inside(x, y) || part[x][y] != null || line[x][y] != 0 || reserved[x][y]) return false;
        for(int d = 0; d < 4; d++){
            int nx = x + dx[d], ny = y + dy[d];
            if(!inside(nx, ny)) continue;
            Building n = part[nx][ny];
            if(n != null && n != a && n != b && (dumps.get(n, 0) & kind) != 0) return false;
        }
        return true;
    }

    /** Tiles beside a building on a world direction (0 east, 1 north, 2 west, 3 south). */
    static Seq<int[]> side(Building b, int dir){
        Seq<int[]> out = new Seq<>();
        int s = b.block.size, o = (s - 1) / 2, x0 = b.tileX() - o, y0 = b.tileY() - o;
        for(int i = 0; i < s; i++){
            switch(dir){
                case 0 -> out.add(new int[]{x0 + s, y0 + i});
                case 1 -> out.add(new int[]{x0 + i, y0 + s});
                case 2 -> out.add(new int[]{x0 - 1, y0 + i});
                default -> out.add(new int[]{x0 + i, y0 - 1});
            }
        }
        return out;
    }

    static final int any = -1;

    /**
     * Lays a conduit or conveyor line from one building to another. fromSide/toSide are relative to the building's
     * rotation (0 front, 1 left, 2 back, 3 right) or {@link #any}. Bridges hop over other lines when needed.
     */
    static boolean connect(String what, Block lineBlock, Block bridge, int kind, Liquid liquid, Building from, int fromSide, Building to, int toSide){
        Seq<int[]> starts = new Seq<>(), ends = new Seq<>();
        for(int d = 0; d < 4; d++){
            if(fromSide == any || (from.rotation + fromSide) % 4 == d) for(int[] t : side(from, d)) if(ok(t[0], t[1], kind, from, null)) starts.add(new int[]{t[0], t[1], d});
            if(toSide == any || (to.rotation + toSide) % 4 == d) for(int[] t : side(to, d)) if(ok(t[0], t[1], kind, to, null)) ends.add(new int[]{t[0], t[1], (d + 2) % 4});
        }
        //Dijkstra over (x, y, heading); a bridge hop is an edge of 2-4 tiles in a straight line
        int states = W * H * 4;
        float[] cost = new float[states];
        int[] prev = new int[states];
        boolean[] hop = new boolean[states];
        java.util.Arrays.fill(cost, Float.MAX_VALUE);
        java.util.Arrays.fill(prev, -1);
        java.util.PriorityQueue<float[]> queue = new java.util.PriorityQueue<>((p, q) -> Float.compare(p[0], q[0]));
        IntIntMap endDir = new IntIntMap();
        for(int[] e : ends) endDir.put(e[0] + e[1] * W, e[2]);
        //a line leaves its source straight out (plated conduits only take liquid from behind)
        for(int[] s : starts){
            int id = (s[0] + s[1] * W) * 4 + s[2];
            cost[id] = 0;
            queue.add(new float[]{0, id});
        }
        int found = -1;
        while(!queue.isEmpty()){
            float[] top = queue.poll();
            int id = (int)top[1];
            if(top[0] > cost[id]) continue;
            int pos = id / 4, h = id % 4, x = pos % W, y = pos / W;
            if(endDir.containsKey(pos) && (prev[id] != -1 || endDir.get(pos) == h)){
                found = id;
                break;
            }
            for(int d = 0; d < 4; d++){
                if(d == (h + 2) % 4) continue;
                //straight on out of the source and out of a bridge landing
                if((prev[id] == -1 || hop[id]) && d != h) continue;
                float turn = prev[id] == -1 || d == h ? 0f : 2.5f;
                int nx = x + dx[d], ny = y + dy[d];
                if(ok(nx, ny, kind, null, to) && (endDir.containsKey(nx + ny * W) || ok(nx, ny, kind, null, null))){
                    relax(cost, prev, hop, queue, id, (nx + ny * W) * 4 + d, top[0] + 1f + turn, false);
                }
                //bridge hop (only straight on, and not out of the first tile)
                if(bridge != null && prev[id] != -1 && d == h){
                    for(int len = 2; len <= 4; len++){
                        int bx = x + dx[d] * len, by = y + dy[d] * len;
                        if(!inside(bx, by)) break;
                        if(ok(bx, by, kind, null, null) && landingClear(bx, by, d)){
                            relax(cost, prev, hop, queue, id, (bx + by * W) * 4 + d, top[0] + 6f + len, true);
                        }
                    }
                }
            }
        }
        if(found == -1){
            problems.add("no route: " + what);
            return false;
        }
        //walk back
        IntSeq path = new IntSeq();
        BoolSeq hops = new BoolSeq();
        for(int id = found; id != -1; id = prev[id]){
            path.add(id);
            hops.add(hop[id]);
        }
        path.reverse();
        hops.reverse();
        for(int i = 0; i < path.size; i++){
            int id = path.get(i), pos = id / 4, x = pos % W, y = pos / W;
            int dir;
            if(i + 1 < path.size){
                int npos = path.get(i + 1) / 4, nx = npos % W, ny = npos / W;
                dir = nx > x ? 0 : ny > y ? 1 : nx < x ? 2 : 3;
            }else dir = endDir.get(pos);
            boolean bridgeHere = (i + 1 < path.size && hops.get(i + 1)) || hops.get(i);
            Block block = bridgeHere ? bridge : lineBlock;
            Building b = place(block, x, y, dir);
            line[x][y] = kind;
            if(liquid != null) expected.put(pos, liquid);
            if(i + 1 < path.size && hops.get(i + 1)){
                int npos = path.get(i + 1) / 4;
                b.configure(Point2.pack(npos % W, npos / W));
            }
            if(hops.get(i)){
                //a landing pushes out of every side but the one it came from: keep the sides clear
                for(int d = 0; d < 4; d++) if(d != dir && d != (dir + 2) % 4) reserved[x + dx[d]][y + dy[d]] = true;
            }
        }
        return true;
    }

    static boolean landingClear(int x, int y, int d){
        for(int s = 0; s < 4; s++){
            if(s == d || s == (d + 2) % 4) continue;
            int nx = x + dx[s], ny = y + dy[s];
            if(!inside(nx, ny) || part[nx][ny] != null || line[nx][ny] != 0) return false;
        }
        return true;
    }

    static void relax(float[] cost, int[] prev, boolean[] hop, java.util.PriorityQueue<float[]> queue, int from, int to, float c, boolean isHop){
        if(c < cost[to]){
            cost[to] = c;
            prev[to] = from;
            hop[to] = isHop;
            queue.add(new float[]{c, to});
        }
    }

    static Block pipeFor(Liquid l){
        return Blocks.platedConduit;
    }

    static void pipe(String liquid, Building from, int fromSide, Building to, int toSide){
        Liquid l = liq(liquid);
        connect(liquid + " " + names.get(from) + " -> " + names.get(to), pipeFor(l), blk("polymer-bridge-conduit"), liquidLine, l, from, fromSide, to, toSide);
    }

    static void belt(String what, Building from, int fromSide, Building to, int toSide){
        connect(what + " " + names.get(from) + " -> " + names.get(to), Blocks.titaniumConveyor, Blocks.itemBridge, itemLine, null, from, fromSide, to, toSide);
    }

    // ---- the factory ----

    static void build(){
        int L = liquidLine, I = itemLine, B = liquidLine | itemLine;

        // NORTH: sulfur and hydrogen sulfide burned into sulfur dioxide -> sulfuric acid -> leaching -> spent acid -> regenerated
        Building sulfur = store(Blocks.container, "sulfur", 37, 70, 300, "sulfur-bin");
        Building sulfurOut = unloader("sulfur", 39, 71);
        Building sap1 = machine("sulfuric-acid-plant", 44, 72, 0, "0:eclipse-sulfur-dioxide", L, "acid-plant");
        Building h2s = feed("hydrogen-sulfide", 45, 80, "h2s-feed");
        Building flare = machine("flare-stack", 49, 80, 0, null, L, "flare");
        Building o2n = feed("oxygen", 48, 66, "oxygen-feed");
        Building watern = feed("water", 54, 66, "water-feed");
        Building at1 = machine("absorption-tower", 52, 72, 0, "1:eclipse-sulfuric-acid", L, "absorption-tower");
        Building acid = hub("sulfuric-acid", 59, 73, 0.5f, "acid-tank");
        Building e1 = machine("electrolyzer", 66, 73, 0, "0:copper", B, "electrolyzer");
        e1.items.add(itm("lead-plate"), 10);
        Building scrap = store(Blocks.container, "scrap", 65, 65, 300, "scrap-bin");
        Building scrapOut = unloader("scrap", 66, 67);
        Building spent = hub("spent-sulfuric-acid", 73, 73, 0.5f, "spent-tank");
        Building sap2 = machine("sulfuric-acid-plant", 73, 79, 1, "0:eclipse-spent-sulfuric-acid", L, "regenerator");
        Building m2 = feed("methane", 77, 83, "methane-feed");

        belt("sulfur", sulfurOut, any, sap1, any);
        pipe("hydrogen-sulfide", h2s, any, flare, any);
        pipe("oxygen", o2n, any, sap1, any);
        pipe("oxygen", o2n, any, at1, any);
        pipe("water", watern, any, at1, any);
        pipe("sulfur-dioxide", sap1, any, at1, any);
        pipe("sulfur-dioxide", flare, any, at1, any);
        pipe("sulfuric-acid", at1, any, acid, any);
        pipe("sulfuric-acid", acid, any, e1, any);
        belt("scrap", scrapOut, any, e1, any);
        pipe("spent-sulfuric-acid", e1, any, spent, any);
        pipe("spent-sulfuric-acid", spent, any, sap2, any);
        pipe("methane", m2, any, sap2, any);
        pipe("sulfur-dioxide", sap2, 1, at1, any);

        // SOUTH-WEST: chlor-alkali -> hydrogen chloride -> aqua regia (with nitric acid from the Ostwald line)
        Building brine = feed("brine", 24, 48, "brine-feed");
        Building e2 = machine("electrolyzer", 30, 48, 0, "0:eclipse-chlorine", L, "chlor-alkali");
        e2.items.add(itm("titanium-plate"), 10);
        Building naoh = feed("sodium-hydroxide", 36, 48, "naoh-sink");
        Building cr0 = machine("chemical-reactor", 42, 48, 0, "0:eclipse-hydrochloric-acid", L, "hcl-reactor");
        Building cr1 = machine("chemical-reactor", 50, 48, 0, "0:eclipse-aqua-regia", L, "aqua-regia-reactor");
        Building aqua = hub("aqua-regia", 58, 49, 0.5f, "aqua-regia-tank");

        pipe("brine", brine, any, e2, any);
        pipe("chlorine", e2, 1, cr0, any);
        pipe("hydrogen", e2, 3, cr0, any);
        pipe("sodium-hydroxide", e2, 0, naoh, any);
        pipe("hydrochloric-acid", cr0, any, cr1, any);
        pipe("aqua-regia", cr1, any, aqua, any);

        // SOUTH: Ostwald over a platinum catalyst kept by the Catalyst Bank; spent platinum regenerated in the Blast Furnace
        Building at3 = machine("absorption-tower", 50, 40, 0, "1:eclipse-nitric-acid", L, "nitric-tower");
        Building nitric = feed("nitric-acid", 56, 41, "nitric-sink");
        Building o2s = feed("oxygen", 45, 40, "oxygen-feed-2");
        Building waters = feed("water", 45, 43, "water-feed-2");
        Building pr = machine("pressure-reactor", 36, 30, 0, "0:eclipse-nitrogen-dioxide", L, "ostwald");
        pr.items.add(itm("platinum"), 2);
        Building ammonia = feed("ammonia", 31, 30, "ammonia-feed");
        Building bank = put(blk("catalyst-bank"), 38, 30, 0, 0, "catalyst-bank");
        bank.items.add(itm("platinum"), 20);
        bank.items.add(itm("spent-platinum"), 40);
        stores.add(new Object[]{bank, itm("spent-platinum"), 40});
        stores.add(new Object[]{bank, itm("platinum"), 20});
        storeTag.append(bank.tileX()).append(',').append(bank.tileY()).append(",eclipse-spent-platinum,40;")
            .append(bank.tileX()).append(',').append(bank.tileY()).append(",eclipse-platinum,20;");
        Building spentOut = unloader("spent-platinum", 40, 31);
        Building bf = machine("blast-furnace", 47, 28, 0, "0:eclipse-spent-platinum", B, "regen-furnace");
        Building ha = machine("industrial-heater", 46, 30, 3, null, L, "heater");
        Building hb = machine("industrial-heater", 49, 27, 2, null, L, "heater-2");
        Building m3 = feed("methane", 52, 33, "methane-feed-2");
        Building o2f = feed("oxygen", 40, 24, "oxygen-feed-3");

        pipe("ammonia", ammonia, any, pr, any);
        pipe("oxygen", o2f, any, pr, any);
        pipe("nitrogen-dioxide", pr, any, at3, any);
        pipe("oxygen", o2s, any, at3, any);
        pipe("water", waters, any, at3, any);
        pipe("nitric-acid", at3, any, cr1, any);
        pipe("nitric-acid", at3, any, nitric, any);
        belt("spent platinum", spentOut, any, bf, any);
        belt("platinum", bf, any, bank, any);
        pipe("oxygen", o2f, any, bf, any);
        pipe("methane", m3, any, ha, any);
        pipe("methane", m3, any, hb, any);

        // SOUTH: heater flue gas -> Gas Separator -> CO2 -> soda ash -> Crystallizer -> lithium
        Building gs = machine("gas-separator", 61, 23, 0, null, L, "gas-separator");
        Building n2 = feed("nitrogen", 61, 29, "nitrogen-sink");
        Building at2 = machine("absorption-tower", 68, 24, 0, "1:eclipse-soda-ash", B, "soda-tower");
        Building naoh2 = feed("sodium-hydroxide", 68, 19, "naoh-feed");
        Building cry = machine("crystallizer", 75, 24, 0, "0:eclipse-lithium", I, "crystallizer");
        Building ct = machine("cooling-tower", 75, 31, 0, null, L, "cooling-tower");
        Building waterc = feed("water", 80, 31, "water-feed-3");
        Building brine2 = feed("brine", 75, 19, "brine-feed-2");

        pipe("flue-gas", ha, any, gs, any);
        pipe("flue-gas", hb, any, gs, any);
        pipe("nitrogen", gs, 1, n2, any);
        pipe("carbon-dioxide", gs, 3, at2, any);
        pipe("sodium-hydroxide", naoh2, any, at2, any);
        belt("soda ash", at2, any, cry, any);
        pipe("water", waterc, any, ct, any);
        pipe("chilled-water", ct, any, cry, any);
        pipe("brine", brine2, any, cry, any);

        // EAST: aqua regia dissolves heavy concentrate; solvent extraction pulls gold, then palladium; the platinum salt precipitates
        Building ref = machine("platinum-refinery", 67, 47, 0, "0:eclipse-heavy-concentrate", B, "refinery");
        Building hc = store(Blocks.container, "heavy-concentrate", 62, 55, 300, "concentrate-bin");
        Building hcOut = unloader("heavy-concentrate", 64, 55);
        Building seu1 = machine("solvent-extraction-unit", 78, 46, 0, "0:eclipse-gold", B, "extraction-gold");
        Building seu2 = machine("solvent-extraction-unit", 78, 49, 0, "0:eclipse-palladium", B, "extraction-palladium");
        Building dieselE = feed("diesel", 84, 47, "diesel-feed");
        Building cr2 = machine("chemical-reactor", 78, 55, 0, "0:eclipse-ammonium-hexachloroplatinate", B, "precipitation");
        Building nh4cl = store(Blocks.container, "ammonium-chloride", 84, 58, 300, "salt-bin");
        Building nh4clOut = unloader("ammonium-chloride", 83, 58);
        Building hcl = feed("hydrochloric-acid", 74, 58, "hcl-sink");
        Building core = put(Blocks.coreFoundation, 96, 51, 0, 0, "core");
        coreBuild = core;
        //ECLIPSE adds ore veins to custom maps without any of its ores: one hidden under the core opts this map out
        world.tile(96, 51).setOverlay(blk("ore-nickel"));

        pipe("aqua-regia", aqua, any, ref, any);
        belt("concentrate", hcOut, any, ref, any);
        pipe("precious-metal-solution", ref, 1, seu1, any);
        pipe("nitrogen-dioxide", ref, 3, at3, any);
        pipe("diesel", dieselE, any, seu1, any);
        pipe("diesel", dieselE, any, seu2, any);
        pipe("chloroplatinic-acid", seu2, 1, cr2, any);
        belt("ammonium chloride", nh4clOut, any, cr2, any);
        pipe("hydrochloric-acid", cr2, any, hcl, any);

        // products into the core
        belt("gold", seu1, any, core, any);
        belt("palladium", seu2, any, core, any);
        belt("platinum salt", cr2, any, core, any);
        belt("residue", ref, any, core, any);
        belt("lithium", cry, any, core, any);
        belt("copper and lead", e1, any, core, any);

    }

    // ---- power ----

    static void wirePower(){
        PowerNode node = (PowerNode)Blocks.powerNode;
        float range = node.laserRange * tilesize;
        Seq<Building> unlinked = new Seq<>();
        for(Building b : machines) if(b.block.hasPower && b.block.consumesPower) unlinked.add(b);
        Seq<Building> nodes = new Seq<>();
        //nodes where they reach the most machines still without power
        while(unlinked.any()){
            Building target = unlinked.first();
            int bestX = -1, bestY = -1, bestCount = 0;
            float bestD = Float.MAX_VALUE;
            for(int x = 2; x < W - 2; x++) for(int y = 2; y < H - 2; y++){
                if(!free1(x, y)) continue;
                float cx = x * tilesize, cy = y * tilesize, d = Mathf.dst(cx, cy, target.x, target.y);
                if(d > range * 0.8f) continue;
                int count = 0;
                for(Building c : unlinked) if(Mathf.dst(cx, cy, c.x, c.y) < range * 0.8f) count++;
                if(count > bestCount || (count == bestCount && d < bestD)){
                    bestX = x; bestY = y; bestCount = count; bestD = d;
                }
            }
            if(bestX < 0){
                problems.add("no power node spot near " + names.get(target));
                unlinked.remove(target);
                continue;
            }
            Building n = put(node, bestX, bestY, 0, 0, "power-node");
            nodes.add(n);
            int links = 0;
            for(Building c : unlinked.copy()){
                if(links >= node.maxNodes - 3) break;
                if(Mathf.dst(n.x, n.y, c.x, c.y) < range * 0.8f){
                    n.configure(c.pos());
                    unlinked.remove(c);
                    links++;
                }
            }
        }
        //nodes in reach of each other join up; each group that is left gets its own battery bank
        IntIntMap group = new IntIntMap();
        for(int i = 0; i < nodes.size; i++) group.put(i, i);
        for(int i = 0; i < nodes.size; i++) for(int j = i + 1; j < nodes.size; j++){
            Building a = nodes.get(i), b = nodes.get(j);
            if(a.dst(b) < range * 0.9f && a.power.links.size < node.maxNodes && b.power.links.size < node.maxNodes){
                int ga = root(group, i), gb = root(group, j);
                if(ga == gb) continue;
                a.configure(b.pos());
                group.put(ga, gb);
            }
        }
        IntSet done = new IntSet();
        for(int i = 0; i < nodes.size; i++){
            int g = root(group, i);
            if(!done.add(g)) continue;
            Building n = nodes.get(i);
            int[] spot = null;
            for(int r = 2; r < 6 && spot == null; r++) for(int a = -r; a <= r && spot == null; a++) for(int c = -r; c <= r && spot == null; c++){
                int x = n.tileX() + a, y = n.tileY() + c;
                if(free1(x, y) && Mathf.dst(n.x, n.y, x * tilesize, y * tilesize) < range * 0.8f) spot = new int[]{x, y};
            }
            if(spot == null){
                problems.add("no battery spot for the power group at " + n.tileX() + "," + n.tileY());
                continue;
            }
            Building bat = put(Blocks.battery, spot[0], spot[1], 0, 0, "battery");
            batteries.add(bat);
            n.configure(bat.pos());
        }
    }

    static int root(IntIntMap group, int i){
        while(group.get(i) != i) i = group.get(i);
        return i;
    }

    static boolean free1(int x, int y){
        return inside(x, y) && part[x][y] == null && line[x][y] == 0 && !reserved[x][y];
    }

    // ---- running ----

    static void regulate(){
        for(Object[] h : hubs){
            Building b = (Building)h[0];
            Liquid l = (Liquid)h[1];
            float target = b.block.liquidCapacity * (Float)h[2];
            b.liquids.clear();
            b.liquids.add(l, target);
        }
        for(Object[] s : stores){
            Building b = (Building)s[0];
            b.items.set((Item)s[1], (Integer)s[2]);
        }
        for(Building b : batteries) if(b.power != null) b.power.status = 1f;
        if(coreBuild != null) coreBuild.items.clear();
    }

    static void terrain(Tiles tiles){
        tiles.each((x, y) -> {
            float n = Simplex.noise2d(3, 3, 0.5, 1f / 26f, x, y), m = Simplex.noise2d(11, 2, 0.5, 1f / 9f, x, y);
            Block f = n > 0.76f ? Blocks.dacite : n > 0.5f || m > 0.68f ? Blocks.basalt : Blocks.darksand;
            tiles.set(x, y, new Tile(x, y, f, Blocks.air, Blocks.air));
        });
    }

    public static void main(String[] args) throws Exception{
        boot();
        state.rules = new Rules();
        state.rules.waves = false;
        state.rules.infiniteResources = false;
        state.rules.fog = false;
        world.loadGenerator(W, H, TrailerScene::terrain);
        part = new Building[W][H];
        line = new int[W][H];
        reserved = new boolean[W][H];

        build();
        wirePower();

        state.set(State.playing);
        for(int t = 0; t < 60 * 90; t++){
            if(t % 5 == 0) regulate();
            logic.update();
        }
        regulate();

        StringBuilder rep = new StringBuilder();
        for(String p : problems) rep.append("PROBLEM ").append(p).append('\n');
        for(Building b : machines){
            MachineStatus.Status s = MachineStatus.of(b);
            rep.append(String.format("%-24s %-32s (%3d,%3d) eff=%.2f status=%s %s power=%s%n", names.get(b), b.block.name, b.tileX(), b.tileY(), b.efficiency,
                s.kind, s.content == null ? "" : s.content.name, b.power == null ? "-" : Strings.fixed(b.power.status, 2) + "/" + (b.power.graph == null ? "?" : Strings.fixed(b.power.graph.getSatisfaction(), 2))));
        }
        //mixed lines
        int mixed = 0;
        for(IntMap.Entry<Liquid> e : expected){
            int x = e.key % W, y = e.key / W;
            Building b = world.build(x, y);
            if(b == null || b.liquids == null) continue;
            Liquid cur = b.liquids.current();
            if(b.liquids.currentAmount() > 0.01f && cur != e.value){
                rep.append("MIXED ").append(x).append(',').append(y).append(" has ").append(cur.name).append(" expected ").append(e.value.name).append('\n');
                mixed++;
            }
        }
        rep.append("mixed tiles: ").append(mixed).append('\n');
        {
            ObjectIntMap<String> overlays = new ObjectIntMap<>(), floors = new ObjectIntMap<>();
            world.tiles.eachTile(t -> { overlays.increment(t.overlay().name); floors.increment(t.floor().name); });
            rep.append("overlays: ").append(overlays).append("\nfloors: ").append(floors).append('\n');
        }

        //ascii map, north up
        rep.append('\n');
        for(int y = H - 1; y >= 0; y--){
            rep.append(String.format("%3d ", y));
            for(int x = 0; x < W; x++){
                Building b = world.build(x, y);
                char c = '.';
                if(b != null){
                    if(line[x][y] == liquidLine) c = b.block instanceof mindustry.world.blocks.liquid.LiquidBridge ? 'B' : ">^<v".charAt(b.rotation);
                    else if(line[x][y] == itemLine) c = b.block instanceof mindustry.world.blocks.distribution.ItemBridge ? 'b' : "}A{V".charAt(b.rotation);
                    else{
                        String n = names.get(b, b.block.name);
                        c = Character.toUpperCase(n.charAt(0));
                        if(n.equals("power-node")) c = '+';
                        if(n.contains("tank")) c = 'T';
                    }
                }
                rep.append(c);
            }
            rep.append('\n');
        }
        rep.append("    ");
        for(int x = 0; x < W; x++) rep.append(x % 10 == 0 ? (char)('0' + (x / 10) % 10) : ' ');
        rep.append('\n');
        new Fi(args[1]).writeString(rep.toString());

        Map map = new Map(StringMap.of(
            "name", "ECLIPSE Chemistry Trailer",
            "author", "ECLIPSE",
            "description", "The staged chemistry factory filmed for the 1.2 trailer.",
            "rules", JsonIO.write(state.rules)
        ));
        state.rules.tags.put("trailer.hubs", hubTag.toString());
        state.rules.tags.put("trailer.stores", storeTag.toString());
        state.rules.tags.put("trailer.anchors", anchorTag.toString());
        StringBuilder bat = new StringBuilder();
        for(Building b : batteries) bat.append(b.tileX()).append(',').append(b.tileY()).append(';');
        state.rules.tags.put("trailer.batteries", bat.toString());
        state.rules.tags.put("trailer.core", coreBuild.tileX() + "," + coreBuild.tileY());
        map.tags.put("rules", JsonIO.write(state.rules));
        Fi out = new Fi(args[0]);
        out.parent().mkdirs();
        MapIO.writeMap(out, map);
        Log.info("[TRAILER] wrote @ (@ problems, @ mixed)", out.absolutePath(), problems.size, mixed);
        System.exit(0);
    }
}
