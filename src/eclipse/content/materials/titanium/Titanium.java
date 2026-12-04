package eclipse.content.materials.titanium;

import arc.graphics.*;
import eclipse.content.materials.*;
import eclipse.content.materials.platinum.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Titanium from the Kroll process and the parts machined from it. */
public class Titanium extends MaterialFamily{
    public static Item ilmenite, titaniumDioxide, hotTitanium, titaniumRod, titaniumGear, titaniumPlate, titaniumBolt, titaniumScrew, titaniumRing, titaniumSpring;
    public static Liquid titanylSulfateSolution;

    public Titanium(){
        text("ilmenite", "Ilmenite",
            "Iron-titanium oxide, what titanium ore is mined as. Refined into titanium in the Ore Crusher, and with more titanium per ore in the refining line.", """
            Iron-titanium oxide (FeTiO3): every drill on titanium ore mines this, not titanium. Refine it for metal:
            - [accent]Ore Crusher[]: 1 titanium per ore, anywhere.
            - [accent]Flotation Cell[] (tier I): 1.25 per ore, with water.
            - [accent]Electric Furnace[] (tier II): 1.5 per ore, with graphite; the iron comes out as iron oxide.
            - [accent]Acid Leaching Vat[] (sulfuric acid), [accent]Crystallizer[] (hydrolysis to titanium dioxide), [accent]Blast Furnace[] (chlorine and magnesium) and [accent]Vacuum Freezer[]: 2.5 per ore. The most expensive line: its spent acid needs regeneration.
            """);
        text("titanyl-sulfate-solution", "Titanyl Sulfate Solution",
            "Ilmenite dissolved in sulfuric acid. Hydrolysed with steam into titanium dioxide.", """
            Ilmenite leached with sulfuric acid in the Acid Leaching Vat (the iron settles out as iron oxide). Steam in the Crystallizer hydrolyses it into titanium dioxide, freeing the acid again as spent sulfuric acid.
            """);
        text("titanium-dioxide", "Titanium Dioxide",
            "Pure white titanium oxide. Reduced to titanium with chlorine and magnesium.", """
            Hydrolysed out of titanyl sulfate solution in the Crystallizer. The Blast Furnace reduces it to hot titanium with chlorine, coal, magnesium and argon, a simplified Kroll process (the titanium tetrachloride step is folded into the furnace).
            """);
        wiki(Items.titanium, """
            Never mined as it is: its ore gives ilmenite, which you refine into titanium. The Ore Crusher does it one for one on power.

            !tip More titanium from the same drills|Refining further gets more metal per ore: up to 2.5 per ore through the sulfate process. See the Ores and Metals guide.
            """);
        text("hot-titanium", "Hot Titanium",
            "Titanium sponge fresh from the chloride titanium plant. Cool it in a vacuum freezer before use.", """
            Titanium from the Blast Furnace, too hot to use. A Vacuum Freezer cools it (tier II power). Titanium from ore is never hot.
            """);
        text("titanium-rod", "Titanium Rod",
            "Extruded titanium. Turned into bolts, screws, rings and springs; structural frames.", """
            Titanium extruded in the Extruder, with graphite as lubricant. Rods are the start of the titanium parts: the Lathe turns them into bolts, screws, rings and springs, and they go into frames and many buildings.
            """);
        text("titanium-gear", "Titanium Gear",
            "Hard-wearing gears for industrial machinery, reactors, fast belts and tier II modules.", """
            Hard-wearing gears from the Gear Press. Industrial machinery, reactors, fast belts, precision components and tier II modules need them.
            """);
        text("titanium-plate", "Titanium Plate",
            "Rolled titanium sheet. The shell of pressure casings and reactors.", """
            Titanium rolled flat in the Metal Press (tier II). Pressure casings are titanium plates bolted round metaglass, and the Pressure Reactor uses them.
            """);
        text("titanium-bolt", "Titanium Bolt",
            "A machined titanium bolt. Machines are bolted together with them.", """
            Turned from titanium rod in the Lathe (tier II). Pressure casings and superalloy frames are bolted with them, and threaded they become screws.
            """);
        text("titanium-screw", "Titanium Screw",
            "A fine threaded fastener for precision assemblies.", """
            A titanium bolt threaded in the Lathe (tier II). Precision components and control units are screwed together.
            """);
        text("titanium-ring", "Titanium Ring",
            "A machined ring: bearing races and flanges.", """
            Turned from titanium rod in the Lathe (tier II). The races of industrial bearings and the flanges of steam turbines.
            """);
        text("titanium-spring", "Titanium Spring",
            "A coil spring for gates, flaps and return mechanisms.", """
            Coiled from titanium rod in the Lathe (tier II). Smart logistics like the Batch Gate and Smart Unloader use them.
            """);
    }

    @Override
    public void create(){
        //tier II: only the ECLIPSE routes make these hot; vanilla titanium, silicon and metaglass stay as they are
        ilmenite = new Item("ilmenite", Color.valueOf("3d393b")){{ hardness = Items.titanium.hardness; cost = Items.titanium.cost * 0.6f; }};
        mineral(ilmenite, Items.titanium);
        titaniumDioxide = new Item("titanium-dioxide", Color.valueOf("f3f3f0")){{ cost = 1f; }};
        titanylSulfateSolution = new CorrosiveLiquid("titanyl-sulfate-solution", Color.valueOf("d9d29a")){{
            effect = StatusEffects.corroded;
            coolant = false;
        }};

        hotTitanium = new Item("hot-titanium", Color.valueOf("e8906a")){{
            cost = 1f;
        }};

        titaniumRod = new Item("titanium-rod", Color.valueOf("8da1e3")){{ cost = 1f; }};

        titaniumGear = new Item("titanium-gear", Color.valueOf("8da1e3")){{ cost = 1.2f; }};

        titaniumPlate = new Item("titanium-plate", Color.valueOf("8da1e3")){{ cost = 1.1f; }};

        titaniumBolt = new Item("titanium-bolt", Color.valueOf("8da1e3")){{ cost = 1f; }};

        titaniumScrew = new Item("titanium-screw", Color.valueOf("a0b2ec")){{ cost = 1f; }};

        titaniumRing = new Item("titanium-ring", Color.valueOf("8da1e3")){{ cost = 1f; }};

        titaniumSpring = new Item("titanium-spring", Color.valueOf("9aaee8")){{ cost = 1f; }};
    }

    @Override
    public void research(Research r){
        r.after(Items.titanium, titaniumRod);
        r.after(titaniumRod, titaniumGear);
    }

    @Override
    public void menu(Menu m){
        m.after(Platinum.cooperite, hotTitanium);
        m.after(hotTitanium, titaniumRod);
        m.after(titaniumRod, titaniumGear);
        m.after(titaniumGear, titaniumPlate);
        m.after(titaniumPlate, titaniumBolt);
        m.after(titaniumBolt, titaniumScrew);
        m.after(titaniumScrew, titaniumRing);
        m.after(titaniumRing, titaniumSpring);
    }
}
