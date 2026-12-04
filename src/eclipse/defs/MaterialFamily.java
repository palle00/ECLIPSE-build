package eclipse.defs;

import arc.struct.*;
import eclipse.setup.*;
import eclipse.world.EclipseSerpuloGenerator.*;
import mindustry.type.*;
import mindustry.world.*;

/**
 * A family of materials defined in one file (see {@link ContentFamily}): its items and liquids, its ore and where that
 * ore forms, their texts and wiki pages, research and place in the menus. Lives in its own folder under
 * src/eclipse/content/materials/ with their sprites (an ore's sprites in an environment/ subfolder). Material families load
 * before any other ECLIPSE content. See docs/adding-content.md.
 */
public abstract class MaterialFamily extends ContentFamily{
    /** The veins this family's ores form on generated Serpulo maps, set with {@link #vein}. */
    public final Seq<OreVein> veins = new Seq<>();

    /**
     * Makes an ore form veins on generated Serpulo maps (and on premade maps in custom games): noise scale (bigger, larger
     * veins), threshold near the core and at the far edge (higher, rarer) and minimum distance from the core (0-1 of the map).
     * Call in {@link #create()}, after making the ore.
     */
    protected void vein(Block ore, float scale, float near, float far, float minDst){
        veins.add(new OreVein(ore, scale, near, far, minDst));
    }

    /**
     * Declares an ore mineral and the metal it refines into (see {@link Minerals} and docs/ores-and-minerals.md). Every
     * ore must drop a mineral, never the metal; test.ps1 fails on an ore that drops a metal without one. The Stamp Mill
     * and Ore Crusher get a recipe for it by themselves (two minerals into two metal); advanced refining is written as
     * recipes in the machines. Call in {@link #create()}, after making the items.
     */
    protected void mineral(Item mineral, Item metal){
        Minerals.add(mineral, metal);
    }

    /** As {@link #mineral(Item, Item)}, for a poor ore: crushing two gives {@code metalPerTwo} (at least 1). */
    protected void mineral(Item mineral, Item metal, int metalPerTwo){
        Minerals.add(mineral, metal, metalPerTwo);
    }

    /** As {@link #mineral(Item, Item)}, for a mineral only chemistry refines: no Stamp Mill or Ore Crusher recipe. */
    protected void chemistryOnly(Item mineral, Item metal){
        Minerals.chemistryOnly(mineral, metal);
    }

    /** Something an ore drops as it is, because it holds no metal to refine (aetherite). Call in {@link #create()}. */
    protected void minedAsIs(Item item){
        Minerals.minedAsIs(item);
    }
}
