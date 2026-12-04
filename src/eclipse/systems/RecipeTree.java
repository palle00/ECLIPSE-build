package eclipse.systems;

import arc.struct.*;
import arc.util.*;
import eclipse.*;
import eclipse.setup.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static mindustry.Vars.*;

/**
 * The full production chain of an item down to raw materials, for a target rate: which machine makes each step, how
 * many of them it takes, and what goes in. Raw materials are what the loaded map lets drills mine and anything no
 * machine here makes; liquids are listed per second but not followed further. Machines run at base speed (no overclock, modules
 * or heat bonus). Shown in the ECLIPSE Wiki on every item page.
 */
public class RecipeTree{
    /** One way to make an item: what the machine takes and makes, and how much of the item one craft gives. */
    public static class Source{
        public final MachineIO io;
        public final int amount;

        Source(MachineIO io, int amount){
            this.io = io;
            this.amount = amount;
        }

        /** The item from a machine's outputs; null if it doesn't make it, or also takes it in (a loop). */
        static @Nullable Source of(@Nullable MachineIO io, Item item){
            if(io == null || io.in.contains(s -> s.item == item)) return null;
            ItemStack made = io.out.find(s -> s.item == item);
            return made == null ? null : new Source(io, made.amount);
        }
    }

    /** One node: an item at a rate, the machines making it (none for raw materials) and its inputs. */
    public static class Step{
        public Item item;
        public float perSecond, machines;
        public @Nullable Source source;
        public final Seq<Step> inputs = new Seq<>();
        /** Liquid inputs, per second for all machines of this step. */
        public final Seq<LiquidStack> liquids = new Seq<>();
    }

    /** How to make {@code perSecond} of an item per second. */
    public static Step plan(Item item, float perSecond){
        return plan(item, perSecond, new Seq<>());
    }

    static Step plan(Item item, float rate, Seq<Item> path){
        Step s = new Step();
        s.item = item;
        s.perSecond = rate;
        if(raw(item) || path.contains(item)) return s;
        Source src = sourceOf(item);
        if(src == null) return s;
        //a recipe fed by something further up this chain (thorium from spent fuel, on the way to spent fuel) would loop:
        //the chain stops here and this item counts as raw
        for(ItemStack in : src.io.in) if(in.item == item || path.contains(in.item)) return s;
        s.source = src;
        float crafts = rate / src.amount;
        s.machines = crafts * src.io.seconds;
        path.add(item);
        for(ItemStack in : src.io.in) s.inputs.add(plan(in.item, crafts * in.amount, path));
        for(LiquidStack l : src.io.liqIn) s.liquids.add(new LiquidStack(l.liquid, l.amount * 60f * s.machines));
        path.pop();
        return s;
    }

    /** Items that can be mined on the loaded map (ore overlays, ore walls, floors such as sand), and the map they were read from. */
    static final ObjectSet<Item> minable = new ObjectSet<>();
    static @Nullable Object scannedTiles;

    /**
     * Raw materials: what can be mined on the loaded map, and what no machine available here makes. So graphite is raw on
     * Erekir (graphitic walls) but made from coal on Serpulo, and titanium on a map without its ore comes from a process.
     * With no map loaded (or one without any ore), vanilla items and ECLIPSE ore drops count as raw.
     */
    public static boolean raw(Item item){
        scan();
        //a metal mined as its mineral counts as mined: the core refines it
        if(!minable.isEmpty()) return minable.contains(item) || Minerals.refined(item) && minable.contains(Minerals.mineralOf.get(item)) || sourceOf(item) == null;
        if(!EclipseMod.owns(item)) return true;
        for(Block b : content.blocks()) if(b instanceof OreBlock o && o.itemDrop == item) return true;
        return false;
    }

    /** Reads which items the loaded map can give drills, once per map. */
    static void scan(){
        if(world == null || world.tiles == null || scannedTiles == world.tiles) return;
        scannedTiles = world.tiles;
        minable.clear();
        for(Tile t : world.tiles){
            if(t.drop() != null) minable.add(t.drop());
            if(t.wallDrop() != null) minable.add(t.wallDrop());
        }
    }

    /** A machine the player can build here: visible, fits this planet and environment, not banned by the map. */
    static boolean available(Block b){
        if(!b.isVisible()) return false;
        if(!state.isGame()) return true;
        return b.environmentBuildable() && (state.rules.planet == null || b.isOnPlanet(state.rules.planet)) && !state.rules.isBanned(b);
    }

    /**
     * Found sources, valid for the rules, planet and bans they were found under: another map, the menu, or a block banned
     * or unbanned in place (the editor, a playtest) starts over.
     */
    static final ObjectMap<Item, Source> sources = new ObjectMap<>();
    static @Nullable Object sourcesRules, sourcesPlanet;
    static int sourcesBans;

    /** What decides which blocks the rules ban and hide; it can change without the rules object changing. */
    static int bans(){
        if(!state.isGame()) return 0;
        return state.rules.bannedBlocks.hashCode() * 16 + (state.rules.blockWhitelist ? 1 : 0) + (state.rules.hideBannedBlocks ? 2 : 0)
            + (state.rules.editor ? 4 : 0) + 8;
    }

    /**
     * The machine that makes an item, among those available here. Vanilla items come from vanilla machines first (the
     * Graphite Press, the Silicon Smelter), ECLIPSE items from ECLIPSE universal machines, then fixed-recipe crafters.
     */
    public static @Nullable Source sourceOf(Item item){
        Object rules = state.isGame() ? state.rules : null, planet = rules == null ? null : state.rules.planet;
        int bans = bans();
        if(rules != sourcesRules || planet != sourcesPlanet || bans != sourcesBans){
            sources.clear();
            sourcesRules = rules;
            sourcesPlanet = planet;
            sourcesBans = bans;
        }
        if(!sources.containsKey(item)) sources.put(item, findSource(item));
        return sources.get(item);
    }

    static @Nullable Source findSource(Item item){
        Source recipe = null, eclipseFixed = null, vanillaFixed = null;
        for(Block b : content.blocks()){
            if(!available(b)) continue;
            for(MachineIO job : MachineIO.jobs(b)){
                //a random output (a separator) has no fixed rate to plan a chain with
                if(job.randomOutput) continue;
                //a metal's mineral that can't be mined here is no way to get the metal
                if(!minable.isEmpty() && job.in.contains(s -> Minerals.mineral(s.item) && !minable.contains(s.item))) continue;
                Source s = Source.of(job, item);
                if(s == null) continue;
                if(job.recipe != null){
                    if(recipe == null) recipe = s;
                }else if(EclipseMod.owns(b)){
                    if(eclipseFixed == null) eclipseFixed = s;
                }else if(vanillaFixed == null){
                    vanillaFixed = s;
                }
            }
        }
        if(!EclipseMod.owns(item) && vanillaFixed != null) return vanillaFixed;
        return recipe != null ? recipe : eclipseFixed != null ? eclipseFixed : vanillaFixed;
    }

    /** Every step of a chain, the root first. */
    static Seq<Step> steps(Step root){
        Seq<Step> all = Seq.with(root);
        for(int i = 0; i < all.size; i++) all.addAll(all.get(i).inputs);
        return all;
    }

    /** Total raw materials per second: leaf items and every liquid in the chain. */
    public static ObjectFloatMap<UnlockableContent> totals(Step root){
        ObjectFloatMap<UnlockableContent> out = new ObjectFloatMap<>();
        for(Step s : steps(root)){
            if(s.source == null) out.increment(s.item, 0f, s.perSecond);
            for(LiquidStack l : s.liquids) out.increment(l.liquid, 0f, l.amount);
        }
        return out;
    }

    /** Power per tick for every machine in the chain. */
    public static float power(Step root){
        float p = 0f;
        for(Step s : steps(root)) if(s.source != null) p += s.source.io.powerUse * s.machines;
        return p;
    }

    /** The highest power tier any recipe in the chain needs (0: none on the tier system). */
    public static int maxTier(Step root){
        int t = 0;
        for(Step s : steps(root)) if(s.source != null) t = Math.max(t, s.source.io.tier());
        return t;
    }

    /** Total machines per block in the chain. */
    public static ObjectFloatMap<Block> machines(Step root){
        ObjectFloatMap<Block> out = new ObjectFloatMap<>();
        for(Step s : steps(root)) if(s.source != null) out.increment(s.source.io.block, 0f, s.machines);
        return out;
    }
}
