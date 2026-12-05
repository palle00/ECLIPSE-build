package eclipse.content.materials.nickel;

import arc.graphics.*;
import eclipse.content.materials.*;
import eclipse.content.materials.machineparts.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.content.materials.nickel.Nickel.*;

/** Nickel: its ore (pentlandite), the metal and the nickel sulfate its refining goes through. */
public class Nickel extends MaterialFamily{
    public static Item pentlandite, nickel;
    public static Liquid nickelSulfateSolution;
    public static Block oreNickel;

    public Nickel(){
        text("pentlandite", "Pentlandite",
            "Nickel-iron sulfide, what nickel ore is mined as. Real nickel ores carry cobalt and platinum-group metals. Refined into nickel.", """
            Nickel-iron sulfide: every drill on nickel ore mines this, not nickel. Real nickel ores carry cobalt and platinum-group metals, and its refining gives them too. Refine it for nickel:
            - [accent]Stamp Mill[] or [accent]Ore Crusher[]: 1 nickel per ore.
            - [accent]Flotation Cell[] (tier I): 1.25 per ore, with water. The wastewater goes to the Wastewater Treatment Plant.
            - [accent]Blast Furnace[] (tier II, heat 2): 1.5 per ore. It gives off sulfur dioxide: vent it, or turn it into sulfuric acid in the Absorption Tower.
            - [accent]Acid Leaching Vat[] then [accent]Electrolyzer[] (tier III): 2 per ore, with cobalt and anode slime (gold, palladium and platinum: most of the world's platinum really comes out of nickel refining). Sulfuric acid in, nearly all of it back; sulfur on the side.
            - [accent]Pressure Reactor[] then [accent]Electrolyzer[] (tier IV): 3 per ore.
            """);
        text("nickel-sulfate-solution", "Nickel Sulfate Solution",
            "Green nickel sulfate leached out of pentlandite. Electrowon into nickel.", """
            Pentlandite dissolved in sulfuric acid with oxygen, in the Acid Leaching Vat (2 nickel per ore) or under pressure in the Pressure Reactor (3 per ore). The Electrolyzer plates the nickel out, with some cobalt and anode slime, and gives most of the acid back; a little leaves as spent acid, to keep the impurities out.
            """);
        text("nickel", "Nickel",
            "A tough, corrosion-resistant metal. The base of superalloys.", """
            The most common new metal. Nickel ore appears even close to your core; without it, wash crushed scrap in the Ore Washer.

            Nickel is the base of superalloy and part of AlNiCo magnets, so you will need a steady supply from the mid game on.
            """);
        text("ore-nickel", "Nickel Ore",
            "", """
            The most common ECLIPSE ore; veins can appear close to the starting core. Any basic drill mines it.
            """);
    }

    @Override
    public void create(){
        nickel = new Item("nickel", Color.valueOf("b4c2a6")){{
            hardness = 2;
            cost = 0.8f;
        }};

        pentlandite = new Item("pentlandite", Color.valueOf("b8a46a")){{ hardness = nickel.hardness; cost = nickel.cost * 0.6f; }};

        oreNickel = new OreBlock("ore-nickel", pentlandite);
        mineral(pentlandite, nickel);
        vein(oreNickel, 26f, 0.84f, 0.79f, 0.00f);
        nickelSulfateSolution = new CorrosiveLiquid("nickel-sulfate-solution", Color.valueOf("3fae74")){{
            effect = StatusEffects.corroded;
            coolant = false;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Items.titanium, nickel);
    }

    @Override
    public void menu(Menu m){
        m.after(Items.titanium, pentlandite);
        m.after(MachineParts.industrialBearing, nickel);
        m.after(Blocks.oreThorium, oreNickel);
    }
}
