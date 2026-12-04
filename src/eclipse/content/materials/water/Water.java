package eclipse.content.materials.water;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.materials.acids.*;
import eclipse.content.materials.nuclear.*;
import eclipse.content.materials.petrochemicals.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Water treatment and steam: purified and chilled water, brine, wastewater and steam, and the activated carbon filter. */
public class Water extends MaterialFamily{
    public static Liquid steam, purifiedWater, chilledWater, brine, wastewater;
    public static Item activatedCarbon;

    public Water(){
        text("steam", "Steam",
            "Hot water vapor raised in a boiler. Drives steam turbines.", """
            Raised in an Industrial Boiler from purified water and heat. Steam Turbines turn it into power and return most of the water.
            """);
        text("purified-water", "Purified Water",
            "Water stripped of minerals. Required by electrolysis and other sensitive chemical processes. A slightly better coolant than raw water.", """
            Water stripped of minerals by the Water Treatment Plant. Electrolysis, boilers and many sensitive processes require it. Fuel cells and steam turbines return some, so a closed loop wastes little.
            """);
        text("chilled-water", "Chilled Water",
            "Evaporatively cooled water. A cheap coolant for turrets and augmentation couplers, better than water but not as good as cryofluid.", """
            Water cooled by evaporation in the Cooling Tower. A cheap coolant for turrets and couplers: better than water, not as good as cryofluid.
            """);
        text("brine", "Brine",
            "Concentrated salt water left over from water treatment. Feedstock for the chlor-alkali process.", """
            Concentrated salt water, the second output of water treatment. Do not let it back up: feed it to the Electrolyzer or the Lithium Extractor.
            """);
        text("activated-carbon", "Activated Carbon",
            "Carbon opened up with steam into a sponge. A filter that speeds up both water treatment plants.", """
            Petroleum coke or biomass steamed in the Blast Furnace (6 heat): half of the carbon burns away and what is left is all surface. In the Water Treatment Plant or the Wastewater Treatment Plant it is an optional filter: 1.5x as fast while it lasts, one used every 20 crafts. Both plants run without it.
            """);
        text("wastewater", "Wastewater",
            "Dirty process water left over from scrubbing. Treat it to recover purified water; it backs up and stalls the scrubber otherwise.", """
            Dirty water from scrubbing and chemical plants. It backs up and stalls them if not removed: the Wastewater Treatment Plant turns it into purified water and sludge.
            """);
    }

    @Override
    public void create(){
        steam = new Liquid("steam", Color.valueOf("e8edf0")){{
            gas = true;
            temperature = 0.8f;
            coolant = false;
        }};

        purifiedWater = new Liquid("purified-water", Color.valueOf("8fd3ff")){{
            heatCapacity = 0.45f;
            effect = StatusEffects.wet;
            coolant = true;
        }};

        //a cheap coolant between water and cryofluid
        activatedCarbon = new Item("activated-carbon", Color.valueOf("2a2a30")){{ cost = 0.8f; }};

        chilledWater = new Liquid("chilled-water", Color.valueOf("7fd8ff")){{
            temperature = 0.25f;
            heatCapacity = 0.6f;
            effect = StatusEffects.wet;
            coolant = true;
        }};

        brine = new Liquid("brine", Color.valueOf("a7c9b4")){{
            heatCapacity = 0.35f;
            viscosity = 0.6f;
            effect = StatusEffects.wet;
            coolant = false;
        }};

        wastewater = new Liquid("wastewater", Color.valueOf("6f7f5a")){{
            viscosity = 0.6f;
            coolant = false;
        }};
        Chemistry.markWaste(wastewater);
    }

    @Override
    public void research(Research r){
        r.after(purifiedWater, steam);
        r.after(Liquids.water, purifiedWater);
        r.after(Liquids.water, chilledWater);
        r.after(purifiedWater, brine);
        r.after(purifiedWater, wastewater);
    }

    @Override
    public void menu(Menu m){
        m.after(Nuclear.heavyWater, steam);
        m.after(chilledWater, purifiedWater);
        m.after(Liquids.water, chilledWater);
        m.after(steam, brine);
        m.after(Acids.acidicWaste, wastewater);
        m.after(Petrochemicals.petroleumCoke, activatedCarbon);
    }
}
