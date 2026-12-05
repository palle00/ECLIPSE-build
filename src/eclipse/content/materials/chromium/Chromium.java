package eclipse.content.materials.chromium;

import arc.graphics.*;
import eclipse.content.materials.*;
import eclipse.content.materials.nickel.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.content.materials.chromium.Chromium.*;

/** Chromium: its ore (chromite), the metal and the chromium sulfate its refining goes through. */
public class Chromium extends MaterialFamily{
    public static Item chromite, chromium;
    public static Liquid chromiumSulfateSolution;
    public static Block oreChromium;

    public Chromium(){
        text("chromite", "Chromite",
            "Chromium-iron oxide, what chromium ore is mined as. Refined into chromium.", """
            Chromium-iron oxide: every drill on chromium ore mines this, not chromium. Refine it for chromium:
            - [accent]Stamp Mill[] or [accent]Ore Crusher[]: 1 chromium per ore.
            - [accent]Flotation Cell[] (tier I): 1.25 per ore, with water. The wastewater goes to the Wastewater Treatment Plant.
            - [accent]Electric Furnace[] (tier II): 1.5 per ore, reduced with graphite; the iron leaves as iron oxide.
            - [accent]Acid Leaching Vat[] then [accent]Electrolyzer[] (tier III): 2 per ore. Sulfuric acid in, nearly all of it back; the iron settles out as iron oxide.
            - [accent]Pressure Reactor[] then [accent]Electrolyzer[] (tier IV): 3 per ore.
            """);
        text("chromium-sulfate-solution", "Chromium Sulfate Solution",
            "Violet chromium(III) sulfate leached out of chromite. Electrowon into chromium.", """
            Chromite dissolved in sulfuric acid, in the Acid Leaching Vat (2 chromium per ore) or under pressure in the Pressure Reactor (3 per ore); the iron settles out as iron oxide. The Electrolyzer plates the chromium out, the way electrolytic chromium is really made, and gives most of the acid back.
            """);
        text("chromium", "Chromium",
            "A hard metal that protects alloys from heat and oxidation.", """
            A hard metal for heat-resistant alloys, mainly superalloy. Its ore is fairly common but sits a little away from the starting core. The Ore Washer also recovers it from scrap.
            """);
        text("ore-chromium", "Chromium Ore",
            "", """
            A common ore found a little away from the starting core.
            """);
    }

    @Override
    public void create(){
        chromium = new Item("chromium", Color.valueOf("c3cedb")){{
            hardness = 3;
            cost = 1f;
        }};

        chromite = new Item("chromite", Color.valueOf("4e4a52")){{ hardness = chromium.hardness; cost = chromium.cost * 0.6f; }};

        oreChromium = new OreBlock("ore-chromium", chromite);
        mineral(chromite, chromium);
        vein(oreChromium, 24f, 0.85f, 0.80f, 0.10f);
        chromiumSulfateSolution = new CorrosiveLiquid("chromium-sulfate-solution", Color.valueOf("7a5a9a")){{
            effect = StatusEffects.corroded;
            coolant = false;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Nickel.nickel, chromium);
    }

    @Override
    public void menu(Menu m){
        m.after(Nickel.pentlandite, chromite);
        m.after(Nickel.nickel, chromium);
        m.after(Nickel.oreNickel, oreChromium);
    }
}
