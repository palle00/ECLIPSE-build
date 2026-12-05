package eclipse.content.materials.tungsten;

import arc.graphics.*;
import eclipse.content.materials.*;
import eclipse.content.materials.cobalt.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.content.materials.tungsten.Tungsten.*;

/**
 * Tungsten: its ore (wolframite), the sodium tungstate and tungsten trioxide its refining goes through, plate, rod and
 * hot carbide. The metal and carbide are vanilla's own.
 */
public class Tungsten extends MaterialFamily{
    public static Item wolframite, tungstenTrioxide, tungstenPlate, tungstenRod, hotTungstenCarbide;
    public static Liquid sodiumTungstateSolution;
    public static Block oreTungsten;

    public Tungsten(){
        text("wolframite", "Wolframite",
            "Iron-manganese tungstate, what tungsten ore is mined as. Refined into tungsten.", """
            Iron-manganese tungstate: every drill on tungsten ore mines this, not tungsten. Refine it for tungsten:
            - [accent]Stamp Mill[] or [accent]Ore Crusher[]: 1 tungsten per ore.
            - [accent]Flotation Cell[] (tier I): 1.25 per ore, with water. The wastewater goes to the Wastewater Treatment Plant.
            - [accent]Electric Furnace[] (tier II): 1.5 per ore, reduced with graphite; the iron leaves as iron oxide.
            - [accent]Acid Leaching Vat[] (sodium hydroxide), [accent]Crystallizer[] (hydrochloric acid) and [accent]Electric Furnace[] (hydrogen) (tier III): 2 per ore. The Crystallizer's brine goes back into the Electrolyzer for sodium hydroxide and chlorine.
            - [accent]Pressure Reactor[] (tier IV), then the same steps: 3 per ore.
            """);
        text("sodium-tungstate-solution", "Sodium Tungstate Solution",
            "Wolframite dissolved in sodium hydroxide. Hydrochloric acid precipitates the tungsten out of it.", """
            Wolframite leached with sodium hydroxide, in the Acid Leaching Vat (2 tungsten per ore) or under pressure in the Pressure Reactor (3 per ore); the iron settles out as iron oxide. Hydrochloric acid in the Crystallizer precipitates tungsten trioxide out of it, and the sodium leaves as brine.
            """);
        text("tungsten-trioxide", "Tungsten Trioxide",
            "Yellow tungsten oxide powder. Reduced to tungsten with hydrogen.", """
            Precipitated out of sodium tungstate solution with hydrochloric acid in the Crystallizer. The Electric Furnace reduces it with hydrogen, the way tungsten powder is really made; the water leaves as steam.
            """);
        text("tungsten-plate", "Tungsten Plate",
            "Rolled tungsten sheet. Dense armour and radiation shielding.", """
            Tungsten rolled flat in the Metal Press (tier III). Armour for the Piledriver and shielding for the Fission Reactor.
            """);
        text("tungsten-rod", "Tungsten Rod",
            "Extruded tungsten. Heating elements and arc electrodes.", """
            Tungsten extruded in the Extruder with graphite (tier III). Electric heaters and the Electric Furnace use it for their elements and electrodes.
            """);
        text("hot-tungsten-carbide", "Hot Tungsten Carbide",
            "Tungsten carbide fresh from the sintering furnace. Cool it in a vacuum freezer before use.", """
            Tungsten carbide straight from the Electric Furnace, too hot to use. Belt it to a Vacuum Freezer set to tungsten carbide.
            """);
        text("ore-tungsten", "Tungsten Ore",
            "", """
            A hard ore far from the starting core. It needs a laser drill or better.
            """);
        wiki(Items.tungsten, """
            An extremely hard metal, never mined as it is: its ore gives wolframite, refined into tungsten from 1 per ore (Stamp Mill, Ore Crusher) up to 3 per ore (pressure leaching); see wolframite and the Ores and Metals guide. The ore lies far from the core and needs a laser drill or better. It can also be washed out of crushed scrap or leached from slag.

            Sintered with graphite it becomes tungsten carbide, which makes the fastest drill, armor-piercing ammunition and late machinery.
            """);
        wiki(Items.carbide, """
            Tungsten sintered with graphite in the Electric Furnace. Nearly as hard as diamond.

            Uses: the Carbide Drill, fast carbide belts and conduits, advanced modules, and armor-piercing ammunition for Duo, Fuse, Salvo and Spectre, which is very effective against the armored Dominion.
            """);
    }

    @Override
    public void create(){
        //ECLIPSE tungsten's old hardness and cost (vanilla tungsten is hardness 5, out of reach of the laser drill)
        wolframite = new Item("wolframite", Color.valueOf("3e3a38")){{ hardness = 4; cost = 1.4f * 0.6f; }};

        tungstenPlate = new Item("tungsten-plate", Color.valueOf("8a8c96")){{ cost = 1.6f; }};

        tungstenRod = new Item("tungsten-rod", Color.valueOf("8a8c96")){{ cost = 1.5f; }};

        hotTungstenCarbide = new Item("hot-tungsten-carbide", Color.valueOf("e0623a")){{
            cost = 1.6f;
        }};

        oreTungsten = new OreBlock("ore-tungsten", wolframite);
        mineral(wolframite, Items.tungsten);
        vein(oreTungsten, 20f, 0.87f, 0.82f, 0.35f);
        sodiumTungstateSolution = new CorrosiveLiquid("sodium-tungstate-solution", Color.valueOf("d6d9b4")){{
            effect = StatusEffects.corroded;
            coolant = false;
        }};
        tungstenTrioxide = new Item("tungsten-trioxide", Color.valueOf("d8c440")){{ cost = 1.2f; }};
    }

    @Override
    public void research(Research r){
    }

    @Override
    public void menu(Menu m){
        m.after(Cobalt.cobaltite, wolframite);
        m.after(Items.tungsten, tungstenPlate);
        m.after(tungstenPlate, tungstenRod);
        m.after(tungstenRod, hotTungstenCarbide);
        m.after(Cobalt.oreCobalt, oreTungsten);
    }
}
