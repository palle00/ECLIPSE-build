package eclipse.content.materials.cobalt;

import arc.graphics.*;
import eclipse.content.materials.*;
import eclipse.content.materials.chromium.*;
import eclipse.content.materials.nickel.*;
import eclipse.content.materials.superalloy.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.nickel.Nickel.*;
import static eclipse.content.materials.superalloy.Superalloy.*;

/** Cobalt: its ore (cobaltite), the metal, the cobalt sulfate its refining goes through and the alnico magnets it goes into. */
public class Cobalt extends MaterialFamily{
    public static Item cobaltite, cobalt, alnicoMagnet;
    public static Liquid cobaltSulfateSolution;
    public static Block oreCobalt;

    public Cobalt(){
        text("cobaltite", "Cobaltite",
            "Cobalt sulfarsenide, what cobalt ore is mined as. It carries nickel. Refined into cobalt.", """
            Cobalt sulfarsenide: every drill on cobalt ore mines this, not cobalt. It carries nickel. Refine it for cobalt:
            - [accent]Stamp Mill[] or [accent]Ore Crusher[]: 1 cobalt per ore.
            - [accent]Flotation Cell[] (tier I): 1.25 per ore, with water. The wastewater goes to the Wastewater Treatment Plant.
            - [accent]Blast Furnace[] (tier II, heat 2): 1.5 per ore. It gives off sulfur dioxide: vent it, or turn it into sulfuric acid in the Absorption Tower.
            - [accent]Acid Leaching Vat[] then [accent]Electrolyzer[] (tier III): 2 per ore, with nickel. Sulfuric acid in, nearly all of it back; sulfur on the side.
            - [accent]Pressure Reactor[] then [accent]Electrolyzer[] (tier IV): 3 per ore.
            """);
        text("cobalt-sulfate-solution", "Cobalt Sulfate Solution",
            "Red cobalt sulfate leached out of cobaltite. Electrowon into cobalt.", """
            Cobaltite dissolved in sulfuric acid with oxygen, in the Acid Leaching Vat (2 cobalt per ore) or under pressure in the Pressure Reactor (3 per ore). The Electrolyzer plates the cobalt out, with some nickel, and gives most of the acid back; a little leaves as spent acid, to keep the impurities out.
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
        cobaltSulfateSolution = new CorrosiveLiquid("cobalt-sulfate-solution", Color.valueOf("d0607a")){{
            effect = StatusEffects.corroded;
            coolant = false;
        }};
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
