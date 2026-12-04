package eclipse.content.materials.nickel;

import arc.graphics.*;
import eclipse.content.materials.machineparts.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.content.materials.nickel.Nickel.*;

/** Nickel: its ore (pentlandite) and the metal. */
public class Nickel extends MaterialFamily{
    public static Item pentlandite, nickel;
    public static Block oreNickel;

    public Nickel(){
        text("pentlandite", "Pentlandite",
            "Nickel-iron sulfide, the main nickel ore. Real nickel ores carry cobalt and platinum-group metals. Processed into nickel.", """
            Nickel-iron sulfide, the main nickel ore. Real nickel ores carry cobalt and platinum-group metals. What the nickel veins drop. Three ways to get nickel out of it: crush and sort it in the Ore Crusher (1 nickel per ore), float it in the Flotation Cell with water (1.5 per ore, with cobalt), or leach it in sulfuric acid and electrowin it in the Electrolyzer (2 per ore, with cobalt and a little platinum (most of the world's platinum really comes out of nickel refining); acidic waste).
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
