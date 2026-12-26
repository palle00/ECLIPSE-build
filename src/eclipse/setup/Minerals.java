package eclipse.setup;

import arc.*;
import arc.struct.*;
import arc.util.*;
import mindustry.content.*;
import mindustry.game.EventType.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static mindustry.Vars.*;

/**
 * Every metal comes out of the ground as a mineral, never as the metal. This is the registry of minerals: which metal
 * each refines into and what plain crushing gives. ECLIPSE's material families declare theirs through
 * {@link eclipse.defs.MaterialFamily}; other mods call {@link #add} in their {@code loadContent}. See
 * docs/ores-and-minerals.md.
 * <p>
 * From the registry: the Stamp Mill and Ore Crusher make one recipe per crushable mineral; ores that drop a declared
 * metal drop its mineral instead; units that mined the metal mine the mineral. No recipe turns a metal back into its
 * mineral, so refining can't loop. Ores may also drop what holds no metal ({@link #minedAsIs}: sand, coal, scrap,
 * graphite, aetherite); anything else an ore drops is a metal without a mineral, which the tests (MineralsTest) fail on.
 * <p>
 * A game with the "Vanilla ores drop metal" setting is the exception: there the ores that dropped a vanilla metal drop it
 * again ({@link #useVanillaDrops}, see {@link eclipse.systems.VanillaRules}).
 */
public class Minerals{
    /** Each mineral's metal, the minerals in the order declared, and what crushing two of each gives (0: chemistry only). */
    private static final ObjectMap<Item, Item> metals = new ObjectMap<>();
    private static final Seq<Item> declared = new Seq<>();
    private static final ObjectIntMap<Item> yields = new ObjectIntMap<>();
    /** Each metal's first declared mineral: what an ore dropping the bare metal drops instead. */
    private static final ObjectMap<Item, Item> fallbacks = new ObjectMap<>();
    private static final ObjectSet<Item> asIs = new ObjectSet<>();
    /** The ores that dropped a vanilla metal before {@link #finish()}, and that metal. */
    private static final ObjectMap<Block, Item> vanillaDrops = new ObjectMap<>();
    /** {@link #finish()} has run: the registry is complete and can't change. */
    private static boolean finished;

    /** Declares a mineral that crushing refines two into two (Stamp Mill, Ore Crusher). */
    public static void add(Item mineral, Item metal){
        add(mineral, metal, 2);
    }

    /** Declares a mineral that crushing refines two into {@code metalPerTwo} (1 for a poor ore). */
    public static void add(Item mineral, Item metal, int metalPerTwo){
        if(metalPerTwo < 1) fail(mineral, "crushing must give at least 1 metal per two; use chemistryOnly for a mineral no crusher refines");
        register(mineral, metal, metalPerTwo);
    }

    /** Declares a mineral that only chemistry refines: no Stamp Mill or Ore Crusher recipe is made for it. */
    public static void chemistryOnly(Item mineral, Item metal){
        register(mineral, metal, 0);
    }

    /** Declares something ores may drop as it is, because it holds no metal to refine. */
    public static void minedAsIs(Item item){
        checkOpen(item);
        if(metals.containsKey(item) || fallbacks.containsKey(item)) fail(item, "it is a declared mineral or metal");
        asIs.add(item);
    }

    static void register(Item mineral, Item metal, int metalPerTwo){
        checkOpen(mineral);
        String problem = problem(mineral, metal);
        if(problem != null) fail(mineral, problem);
        metals.put(mineral, metal);
        declared.add(mineral);
        yields.put(mineral, metalPerTwo);
        if(!fallbacks.containsKey(metal)) fallbacks.put(metal, mineral);
    }

    /** Why declaring this pair would be a mistake, or null if it is fine. */
    public static @Nullable String problem(Item mineral, Item metal){
        if(mineral == null || metal == null) return "mineral and metal must both exist (declare them after creating the items)";
        if(mineral == metal) return "a mineral can't refine into itself";
        if(metals.containsKey(mineral)) return "declared twice";
        if(fallbacks.containsKey(mineral)) return "it is already a declared metal";
        if(metals.containsKey(metal)) return metal.name + " is a declared mineral, not a metal";
        if(isMinedAsIs(mineral) || isMinedAsIs(metal)) return "it is marked minedAsIs";
        return null;
    }

    static void checkOpen(Item item){
        if(finished) fail(item, "declared too late: declare minerals in your mod's loadContent, before the game initializes content");
    }

    /** Whether the registry is complete (after every mod's loadContent). */
    public static boolean finished(){
        return finished;
    }

    static void fail(Item item, String why){
        throw new IllegalArgumentException("[ECLIPSE] mineral " + (item == null ? "null" : item.name) + ": " + why);
    }

    public static boolean isMineral(Item item){
        return metals.containsKey(item);
    }

    /** The metal a mineral refines into, or null if it isn't one. */
    public static @Nullable Item metalOf(Item mineral){
        return metals.get(mineral);
    }

    /** Metal two of the mineral give when crushed; 0 for chemistry-only minerals and for anything else. */
    public static int basicYield(Item mineral){
        return yields.get(mineral, 0);
    }

    /** A metal's first declared mineral: what an ore that drops the bare metal drops instead. Null if it has none. */
    public static @Nullable Item fallbackMineral(Item metal){
        return fallbacks.get(metal);
    }

    /** Every declared mineral, in the order declared (a copy). */
    public static Seq<Item> minerals(){
        return declared.copy();
    }

    /** The minerals crushing refines, in the order declared (a copy). */
    public static Seq<Item> crushable(){
        return declared.select(m -> yields.get(m, 0) > 0);
    }

    /**
     * Whether a recipe made from this mineral is named by it, not by its metal: an earlier crushable mineral already
     * gives the same metal. The first keeps the metal's name, so a mineral declared later never renames a recipe that
     * saves, schematics and logic already pick by name.
     */
    public static boolean namedByMineral(Item mineral){
        Item first = declared.find(m -> yields.get(m, 0) > 0 && metals.get(m) == metals.get(mineral));
        return first != null && first != mineral;
    }

    /** Whether ores may drop the item as it is (sand, coal, scrap and graphite always may). */
    public static boolean isMinedAsIs(Item item){
        return asIs.contains(item) || item == Items.sand || item == Items.coal || item == Items.scrap || item == Items.graphite;
    }

    /** Whether an ore may drop this item: a mineral, or something mined as it is. */
    public static boolean allowedDrop(Item item){
        return isMineral(item) || isMinedAsIs(item);
    }

    /** Applies the registry once on ModContentLoadEvent (every mod's content exists, none is initialized yet). */
    public static void init(){
        Events.on(ModContentLoadEvent.class, e -> finish());
    }

    /**
     * Completes the registry, once every mod has loaded its content and before any is initialized: ores that drop a
     * declared metal drop its first mineral instead (ores that already drop a mineral are left as they are, and so are
     * other mods' own metals), and units that mined the metal mine the mineral. Then the registry is frozen.
     */
    public static void finish(){
        if(finished) return;
        for(Block b : content.blocks()){
            if(!(b instanceof Floor || b instanceof StaticWall) || b.itemDrop == null) continue;
            if(fallbacks.containsKey(b.itemDrop)){
                if(b.itemDrop.minfo.mod == null) vanillaDrops.put(b, b.itemDrop);
                b.itemDrop = fallbacks.get(b.itemDrop);
            }else if(!allowedDrop(b.itemDrop)) Log.warn("[ECLIPSE] @ drops @, a metal without a mineral: it is mined as the metal", b.name, b.itemDrop.name);
        }
        for(UnitType u : content.units()){
            for(var e : fallbacks) if(u.mineItems.contains(e.key) && !u.mineItems.contains(e.value)) u.mineItems.add(e.value);
        }
        finished = true;
    }

    /**
     * Makes the ores that dropped a vanilla metal drop it again (true), or its mineral. What a map's own data patch has
     * changed stays as it is. Call before a map loads: drills and the ore index read the drops then.
     */
    public static void useVanillaDrops(boolean vanilla){
        for(var e : vanillaDrops){
            Block ore = e.key;
            Item metal = e.value, mineral = fallbacks.get(metal);
            if(ore.itemDrop != (vanilla ? mineral : metal)) continue;
            Item drop = vanilla ? metal : mineral;
            if(ore instanceof OreBlock o) o.setup(drop); //also names the ore after it
            else ore.itemDrop = drop;
        }
    }

    /** Whether some ore drops this item now. */
    public static boolean isMined(Item item){
        return content.blocks().contains(b -> (b instanceof Floor || b instanceof StaticWall) && b.itemDrop == item);
    }
}
