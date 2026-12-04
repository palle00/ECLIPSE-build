package eclipse.content.materials.cobalt;

import arc.graphics.*;
import eclipse.content.materials.chromium.*;
import eclipse.content.materials.nickel.*;
import eclipse.content.materials.superalloy.*;
import eclipse.defs.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.nickel.Nickel.*;
import static eclipse.content.materials.superalloy.Superalloy.*;

/** Cobalt: its ore (cobaltite), the metal and the alnico magnets it goes into. */
public class Cobalt extends MaterialFamily{
    public static Item cobaltite, cobalt, alnicoMagnet;
    public static Block oreCobalt;

    public Cobalt(){
        text("cobaltite", "Cobaltite",
            "Cobalt sulfarsenide, a cobalt ore that carries nickel. Processed into cobalt.", """
            Cobalt sulfarsenide, a cobalt ore that carries nickel. What the cobalt veins drop. Three ways to get cobalt out of it: crush and sort it in the Ore Crusher (1 cobalt per ore), float it in the Flotation Cell with water (1.5 per ore, with nickel), or leach it in sulfuric acid and electrowin it in the Electrolyzer (2 per ore, with nickel; acidic waste).
            """);
        text("cobalt", "Cobalt",
            "A dense metal that keeps alloys strong at high temperature.", """
            A dense metal that keeps alloys strong in heat. It goes into superalloy and AlNiCo magnets. Its ore is found at medium distance from the core; the Ore Washer and the Mineral Separator also recover it.
            """);
        text("alnico-magnet", "AlNiCo Magnet",
            "An aluminium-nickel-cobalt permanent magnet. Used in motors, turbines and magnetic confinement.", """
            An aluminium-nickel-cobalt magnet melted in the Electric Furnace (power, no heat). Motors, turbines, control units and drones use it.
            """);
        text("ore-cobalt", "Cobalt Ore",
            "", """
            Found at medium distance from the starting core, in smaller veins than nickel.
            """);
    }

    @Override
    public void create(){
        cobalt = new Item("cobalt", Color.valueOf("4f6fd1")){{
            hardness = 3;
            cost = 1.1f;
        }};

        cobaltite = new Item("cobaltite", Color.valueOf("8f95b8")){{ hardness = cobalt.hardness; cost = cobalt.cost * 0.6f; }};

        alnicoMagnet = new Item("alnico-magnet", Color.valueOf("c04a4a")){{ cost = 1.6f; }};

        oreCobalt = new OreBlock("ore-cobalt", cobaltite);
        mineral(cobaltite, cobalt);
        vein(oreCobalt, 22f, 0.86f, 0.81f, 0.20f);
    }

    @Override
    public void research(Research r){
        r.after(Nickel.nickel, cobalt);
        r.after(cobalt, alnicoMagnet);
    }

    @Override
    public void menu(Menu m){
        m.after(Chromium.chromite, cobaltite);
        m.after(Chromium.chromium, cobalt);
        m.after(Superalloy.superalloyFrame, alnicoMagnet);
        m.after(Chromium.oreChromium, oreCobalt);
    }
}
