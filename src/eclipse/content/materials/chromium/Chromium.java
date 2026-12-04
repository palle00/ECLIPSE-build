package eclipse.content.materials.chromium;

import arc.graphics.*;
import eclipse.content.materials.nickel.*;
import eclipse.defs.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.content.materials.chromium.Chromium.*;

/** Chromium: its ore (chromite) and the metal. */
public class Chromium extends MaterialFamily{
    public static Item chromite, chromium;
    public static Block oreChromium;

    public Chromium(){
        text("chromite", "Chromite",
            "Chromium-iron oxide, the only chromium ore. Processed into chromium.", """
            Chromium-iron oxide, the only chromium ore. What the chromium veins drop. Three ways to get chromium out of it: crush and sort it in the Ore Crusher (1 chromium per ore), float it in the Flotation Cell with water (1.5 per ore), or leach it in sulfuric acid and electrowin it in the Electrolyzer (2 per ore; acidic waste).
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
