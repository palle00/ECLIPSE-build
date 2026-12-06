package eclipse.content.materials.rareearths;

import arc.graphics.*;
import eclipse.content.materials.*;
import eclipse.content.materials.cobalt.*;
import eclipse.content.materials.nuclear.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Rare earths: the rest of monazite after the thorium, separated into neodymium for neodymium magnets. */
public class RareEarths extends MaterialFamily{
    public static Item neodymiumOxide, neodymium, neodymiumMagnet;
    public static Liquid rareEarthSolution;

    public RareEarths(){
        text("rare-earth-solution", "Rare-Earth Solution",
            "The rare earths of monazite dissolved in nitric acid, beside the thorium. Separated by solvent extraction. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            Most of monazite is not thorium but rare-earth phosphate. The Acid Leaching Vat's monazite leach gives this solution out of its right side, beside the thorium nitrate solution; if nothing takes it, it is vented. The Solvent Extraction Unit pulls neodymium oxide out of it with diesel; the lighter rare earths stay behind as acidic waste.
            [scarlet]Corrosive.[]
            """);
        text("neodymium-oxide", "Neodymium Oxide",
            "Neodymium separated from the rare earths. Reduced to the metal in the Electrolyzer.", """
            The Solvent Extraction Unit's product from rare-earth solution; the Ore Washer also finds a little in crushed scrap, on any map. The Electrolyzer reduces it with petroleum coke into neodymium.
            """);
        text("neodymium", "Neodymium",
            "A rare-earth metal. Alloyed with iron into the strongest permanent magnets.", """
            Electrolyzed from neodymium oxide. The Electric Furnace alloys it with iron (from iron oxide and coke) into neodymium magnets.
            """);
        text("neodymium-magnet", "Neodymium Magnet",
            "The strongest permanent magnet. Half a magnet per permanent magnet motor.", """
            Neodymium, iron and a little carbon, cast in the Electric Furnace. The Assembler builds two permanent magnet motors with one neodymium magnet, where the AlNiCo recipe needs a magnet per motor.
            """);
    }

    @Override
    public void create(){
        rareEarthSolution = new CorrosiveLiquid("rare-earth-solution", Color.valueOf("c9a3c4")){{
            effect = StatusEffects.corroded;
            coolant = false;
        }};
        neodymiumOxide = new Item("neodymium-oxide", Color.valueOf("b8a6d6")){{ cost = 1.2f; }};
        neodymium = new Item("neodymium", Color.valueOf("c4c0d0")){{ cost = 1.5f; }};
        neodymiumMagnet = new Item("neodymium-magnet", Color.valueOf("8a8ea0")){{ cost = 1.8f; }};
    }

    @Override
    public void menu(Menu m){
        m.after(Nuclear.thoriumNitrateSolution, rareEarthSolution);
        m.after(Nuclear.thoriumNitrate, neodymiumOxide, neodymium);
        m.after(Cobalt.alnicoMagnet, neodymiumMagnet);
    }
}
