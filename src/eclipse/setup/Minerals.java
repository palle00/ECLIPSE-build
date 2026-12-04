package eclipse.setup;

import arc.struct.*;
import arc.util.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static mindustry.Vars.*;

/**
 * Every metal comes out of the ground as a mineral, never as the metal. Material families declare their minerals
 * ({@code mineral(chalcocite, Items.copper)} in {@link eclipse.defs.MaterialFamily}); after loading, every ore and ore
 * wall that drops a metal drops its mineral instead (vanilla's, other mods' and the planets' copies alike), and units
 * that mined the metal mine the mineral. Machines refine them: the Stamp Mill from the first minute, then refining lines
 * with more metal per ore. No recipe turns a metal back into its mineral, so refining can't loop.
 * <p>
 * Ores may also drop what holds no metal to refine ({@link #asIs}: sand, coal, scrap, graphite, aetherite). Anything
 * else an ore drops is a metal without a mineral: test.ps1 fails on it, and the game logs it.
 */
public class Minerals{
    /** Every mineral and the metal it refines into. */
    public static final ObjectMap<Item, Item> metalOf = new ObjectMap<>();
    /** Every mineral, in the order declared. */
    public static final Seq<Item> all = new Seq<>();
    /** Metal two minerals give when simply crushed (Stamp Mill, Ore Crusher); 0: only chemistry refines it. */
    public static final ObjectIntMap<Item> crude = new ObjectIntMap<>();
    /** Each metal's first declared mineral: what its ores drop. */
    public static final ObjectMap<Item, Item> mineralOf = new ObjectMap<>();
    /** What ores may drop as it is: no metal in it to refine. */
    public static final ObjectSet<Item> asIs = new ObjectSet<>();

    /**
     * Declares a mineral: ores of the metal drop it instead (a metal's first mineral is the one its ores drop), and the
     * Stamp Mill and Ore Crusher refine two of it into {@code crudePerTwo} metal, with no recipe to write.
     */
    public static void add(Item mineral, Item metal, int crudePerTwo){
        metalOf.put(mineral, metal);
        all.add(mineral);
        crude.put(mineral, crudePerTwo);
        if(!mineralOf.containsKey(metal)) mineralOf.put(metal, mineral);
    }

    /** The minerals plain crushing refines, in the order declared. */
    public static Seq<Item> crushable(){
        return all.select(m -> crude.get(m, 0) > 0);
    }

    /** Another crushable mineral gives the same metal: recipes for it must be named by the mineral, not the metal. */
    public static boolean sharesMetal(Item mineral){
        return crushable().contains(m -> m != mineral && metalOf.get(m) == metalOf.get(mineral));
    }

    /** Whether the item is a declared mineral. */
    public static boolean mineral(Item item){
        return metalOf.containsKey(item);
    }

    /** Whether an ore may drop this item: a mineral, or something mined as it is. */
    public static boolean allowedDrop(Item item){
        return mineral(item) || asIs.contains(item);
    }

    /** After every block and unit exists: the planets copy vanilla ore drops while they are made. */
    public static void load(){
        asIs.addAll(Items.sand, Items.coal, Items.scrap, Items.graphite);
        for(Block b : content.blocks()){
            if(!(b instanceof Floor || b instanceof StaticWall) || b.itemDrop == null) continue;
            if(mineralOf.containsKey(b.itemDrop)) b.itemDrop = mineralOf.get(b.itemDrop);
            else if(!allowedDrop(b.itemDrop)) Log.warn("[ECLIPSE] @ drops @, a metal without a mineral: it is mined as the metal", b.name, b.itemDrop.name);
        }
        for(UnitType u : content.units()){
            for(var e : mineralOf) if(u.mineItems.contains(e.key) && !u.mineItems.contains(e.value)) u.mineItems.add(e.value);
        }
    }
}
