package eclipse.content.materials.lead;

import arc.graphics.*;
import eclipse.content.materials.polymers.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Lead plate and the lead-acid cells made from it. */
public class Lead extends MaterialFamily{
    public static Item galena, leadChloride, leadPlate, leadAcidCell;
    public static Liquid leadChlorideSolution;

    public Lead(){
        text("galena", "Galena",
            "Lead sulfide, what lead ore is mined as. Refined into lead: in the Stamp Mill from the first minute, then with more lead per ore in the refining line.", """
            Lead sulfide (PbS): every drill on lead ore mines this, not lead. The [accent]Stamp Mill[] refines it one for one with no power, from the first minute. Refine it further for more:
            - [accent]Stamp Mill[]: 1 lead per ore, no power.
            - [accent]Ore Crusher[]: 1 per ore, twice as fast, on power.
            - [accent]Flotation Cell[] (tier I): 1.25 per ore, with water.
            - [accent]Blast Furnace[] (tier II, heat 2): 1.5 per ore, with sulfur dioxide to vent or capture.
            - [accent]Acid Leaching Vat[] (chlorine in hot brine), [accent]Crystallizer[], [accent]Electrolyzer[] (tier III): 2 per ore. The electrolysis gives back most of the chlorine, and sulfur comes out on the side.
            - The same with the [accent]Pressure Reactor[] leaching (tier IV): 3 per ore.
            """);
        text("lead-chloride-solution", "Lead Chloride Solution",
            "Lead chloride dissolved in hot brine. Cooled in the Crystallizer, the lead chloride drops out.", """
            Galena leached with chlorine in hot brine (the Acid Leaching Vat, or the Pressure Reactor for more). Lead chloride dissolves well only while the brine is hot, so cooling it in the Crystallizer drops it out as crystals and the brine goes back to the leach.
            """);
        text("lead-chloride", "Lead Chloride",
            "White lead chloride crystals. Melted and electrolysed into lead and chlorine.", """
            Crystals from cooled lead chloride solution. The Electrolyzer melts and splits them: lead, and most of the chlorine the leach used, back for the next batch.
            """);
        wiki(Items.lead, """
            Never mined as it is: its ore gives galena, which you refine into lead. The Stamp Mill does it from the first minute (one for one, no power); the Ore Crusher does it twice as fast on power.

            !tip More lead from the same drills|Refining further gets more metal per ore: up to 3 per ore with pressure leaching. See the Ores and Metals guide.
            """);
        text("lead-plate", "Lead Plate",
            "Rolled lead sheet. The plates of lead-acid cells, and the lining of acid plants.", """
            Lead rolled flat in the Metal Press (tier I). Lead-acid cells are built round lead plates, and the Sulfuric Acid Plant is lined with them, as real lead chambers were.
            """);
        text("lead-acid-cell", "Lead-Acid Cell",
            "A rechargeable cell of lead plates in sulfuric acid, sealed in a polyethylene case. Building block of industrial energy storage.", """
            A rechargeable cell: lead plates, a polyethylene case and sulfuric acid. The Assembler makes it, and the Industrial Battery is built from it. A good first use for your sulfuric acid line.
            """);
    }

    @Override
    public void create(){
        galena = new Item("galena", Color.valueOf("8c919e")){{ hardness = Items.lead.hardness; cost = Items.lead.cost * 0.6f; }};
        mineral(galena, Items.lead);
        leadChloride = new Item("lead-chloride", Color.valueOf("ecece6")){{ cost = 0.8f; }};
        leadChlorideSolution = new Liquid("lead-chloride-solution", Color.valueOf("c9cdbb")){{
            temperature = 0.65f;
            coolant = false;
        }};

        leadPlate = new Item("lead-plate", Color.valueOf("8c7fa9")){{ cost = 0.6f; }};

        leadAcidCell = new Item("lead-acid-cell", Color.valueOf("7f9a63")){{
            explosiveness = 0.1f;
            cost = 1.5f;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Polymers.polyethylene, leadAcidCell);
    }

    @Override
    public void menu(Menu m){
        m.after(Items.lead, leadPlate);
        m.after(Polymers.polymerCatalyst, leadAcidCell);
    }
}
