package eclipse.content.materials.copper;

import arc.graphics.*;
import eclipse.content.materials.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Copper parts: gears, wire, magnet wire, cable, plate and foil. */
public class Copper extends MaterialFamily{
    public static Item chalcocite, copperGear, copperWire, magnetWire, insulatedCable, copperPlate, copperFoil;
    public static Liquid copperSulfateSolution;

    public Copper(){
        text("chalcocite", "Chalcocite",
            "Copper sulfide, what copper ore is mined as. Refined into copper: in the Stamp Mill from the first minute, then with more copper per ore in the refining line.", """
            Copper sulfide (Cu2S): every drill on copper ore mines this, not copper. The [accent]Stamp Mill[] refines it one for one with no power, from the first minute. Refine it further for more:
            - [accent]Stamp Mill[]: 1 copper per ore, no power.
            - [accent]Ore Crusher[]: 1 per ore, twice as fast, on power.
            - [accent]Flotation Cell[] (tier I): 1.25 per ore, with water. The wastewater goes to the Wastewater Treatment Plant.
            - [accent]Blast Furnace[] (tier II, heat 2): 1.5 per ore. It gives off sulfur dioxide: vent it, or turn it into sulfuric acid in the Absorption Tower.
            - [accent]Acid Leaching Vat[] then [accent]Electrolyzer[] (tier III): 2 per ore. Sulfuric acid in, nearly all of it back; sulfur and anode slime (gold) on the side.
            - [accent]Pressure Reactor[] then [accent]Electrolyzer[] (tier IV): 3 per ore.
            """);
        text("copper-sulfate-solution", "Copper Sulfate Solution",
            "Blue copper sulfate leached out of chalcocite. Electrowon into copper.", """
            Chalcocite dissolved in sulfuric acid with oxygen, in the Acid Leaching Vat (2 copper per ore) or under pressure in the Pressure Reactor (3 per ore). The Electrolyzer plates the copper out and gives most of the acid back; a little leaves as spent acid, to keep the impurities out.
            """);
        wiki(Items.copper, """
            Never mined as it is: its ore gives chalcocite, which you refine into copper. The Stamp Mill does it from the first minute (one for one, no power); the Ore Crusher does it twice as fast on power.

            !tip More copper from the same drills|Refining further gets more metal per ore: up to 3 per ore with pressure leaching. See the Ores and Metals guide.
            """);
        text("copper-gear", "Copper Gear",
            "Pressed from copper. Moving parts for basic machinery, pumps, sorters and tier I modules.", """
            The first mechanical component, pressed from copper in the Gear Press. Cheap and needed everywhere early: basic machines, sorters, pumps and tier I modules.
            """);
        text("copper-wire", "Copper Wire",
            "Drawn copper wire. Used in electrical machinery, heaters and batteries.", """
            Drawn copper from the Extruder. Electrical machines, heaters, batteries and the superconductor synthesis use it.
            """);
        text("magnet-wire", "Magnet Wire",
            "Copper wire enamelled with epoxy. The windings of motors and generators.", """
            Copper wire coated with epoxy enamel in the Extruder (tier III), so the turns of a winding cannot short. Permanent-magnet motors and the generator of the Methane Turbine are wound with it.
            """);
        text("insulated-cable", "Insulated Cable",
            "Copper wire in synthetic rubber. Carries heavy current safely.", """
            Copper wire sheathed in synthetic rubber in the Circuit Assembler (tier III). Industrial batteries and the Jammer are wired with it.
            """);
        text("copper-plate", "Copper Plate",
            "Rolled copper sheet. Rolled on into copper foil; used in early chemical machines.", """
            Copper rolled flat in the Metal Press (tier I). Rolled thinner it becomes copper foil; the Water Treatment Plant is built from it.
            """);
        text("copper-foil", "Copper Foil",
            "Thin copper sheet. Clads circuit boards and collects current in lithium batteries.", """
            Copper plate rolled thin in the Metal Press (tier I). Circuit boards are copper foil on polyethylene, and lithium batteries use it as the anode current collector, as real ones do.
            """);
    }

    @Override
    public void create(){
        chalcocite = new Item("chalcocite", Color.valueOf("4c5366")){{ hardness = Items.copper.hardness; cost = Items.copper.cost * 0.6f; }};
        mineral(chalcocite, Items.copper);
        copperSulfateSolution = new CorrosiveLiquid("copper-sulfate-solution", Color.valueOf("2f7fd8")){{
            effect = StatusEffects.corroded;
            coolant = false;
        }};

        copperGear = new Item("copper-gear", Color.valueOf("d99d73")){{ cost = 0.6f; }};

        copperWire = new Item("copper-wire", Color.valueOf("e8a070")){{ cost = 0.5f; }};

        magnetWire = new Item("magnet-wire", Color.valueOf("c4703a")){{ cost = 1f; }};

        insulatedCable = new Item("insulated-cable", Color.valueOf("33333b")){{ cost = 1f; }};

        copperPlate = new Item("copper-plate", Color.valueOf("d99d73")){{ cost = 0.6f; }};

        copperFoil = new Item("copper-foil", Color.valueOf("e8a070")){{ cost = 0.6f; }};
    }

    @Override
    public void research(Research r){
        r.after(Items.copper, copperGear);
        r.after(copperGear, copperWire);
    }

    @Override
    public void menu(Menu m){
        m.after(Items.copper, copperGear);
        m.after(copperGear, copperWire);
        m.after(copperWire, magnetWire);
        m.after(magnetWire, insulatedCable);
        m.after(insulatedCable, copperPlate);
        m.after(copperPlate, copperFoil);
    }
}
