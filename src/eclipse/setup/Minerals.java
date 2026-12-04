package eclipse.setup;

import arc.struct.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.content.materials.beryllium.Beryllium.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.nuclear.Nuclear.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static mindustry.Vars.*;

/**
 * Every metal comes out of the ground as a mineral: ores and ore walls that drop copper, lead, titanium, thorium,
 * beryllium or tungsten drop its mineral instead, and units that mine the metal mine the mineral. Cores refine
 * minerals slowly ({@link eclipse.systems.CoreRefining}); refining lines give more metal per ore. A metal can never
 * become its mineral again, so refining can't loop.
 */
public class Minerals{
    /** A metal and the mineral its ores drop. */
    public static final ObjectMap<Item, Item> mineralOf = new ObjectMap<>();

    /** Whether the item is a metal that is only ever mined as a mineral. */
    public static boolean refined(Item item){
        return mineralOf.containsKey(item);
    }

    /** Whether the item is one of the minerals the vanilla metals are mined as. */
    public static boolean mineral(Item item){
        return mineralOf.containsValue(item, true);
    }

    /** After every block and unit exists: the planets copy vanilla ore drops while they are made. */
    public static void load(){
        mineralOf.put(Items.copper, chalcocite);
        mineralOf.put(Items.lead, galena);
        mineralOf.put(Items.titanium, ilmenite);
        mineralOf.put(Items.thorium, monazite);
        mineralOf.put(Items.beryllium, beryl);
        mineralOf.put(Items.tungsten, wolframite);
        for(Block b : content.blocks()){
            if((b instanceof Floor || b instanceof StaticWall) && b.itemDrop != null && refined(b.itemDrop)) b.itemDrop = mineralOf.get(b.itemDrop);
        }
        for(UnitType u : content.units()){
            for(var e : mineralOf) if(u.mineItems.contains(e.key) && !u.mineItems.contains(e.value)) u.mineItems.add(e.value);
        }
    }
}
