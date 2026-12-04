package eclipse.content.materials.aluminium;

import arc.graphics.*;
import eclipse.content.materials.aetherite.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.content.materials.aluminium.Aluminium.*;

/** Aluminium by the Bayer and Hall-Heroult processes: bauxite, red mud, alumina, the metal and its parts. */
public class Aluminium extends MaterialFamily{
    public static Item bauxite, redMud, alumina, hotAluminium, aluminium, aluminiumPlate, aluminiumFoil, aluminiumWire;
    public static Block oreBauxite;

    public Aluminium(){
        text("bauxite", "Bauxite",
            "Aluminium ore. Refined into alumina with hot sodium hydroxide.", """
            Aluminium ore. The Alumina Refinery digests it in hot sodium hydroxide (the Bayer process), and the Electrolyzer smelts the alumina into aluminium.
            """);
        text("red-mud", "Red Mud",
            "The residue of alumina refining: iron and titanium oxides. Take it away, or smelt the titanium out of it.", """
            What is left of bauxite after alumina refining: iron and titanium oxides. It is waste, so belt it away from the Alumina Refinery or the refinery stops; the Electric Furnace smelts titanium out of it, as real red mud is mined for its metals.
            """);
        text("alumina", "Alumina",
            "Aluminium oxide refined from bauxite with hot sodium hydroxide. Smelted electrically into aluminium.", """
            Aluminium oxide, digested out of bauxite with hot sodium hydroxide in the Alumina Refinery. It has one job: being smelted into aluminium in the power-hungry Electrolyzer.
            """);
        text("hot-aluminium", "Hot Aluminium",
            "Aluminium fresh from the smelter's electrolytic cell. Cool it in a vacuum freezer before use.", """
            Aluminium straight from the Electrolyzer, too hot to use. Belt it to a Vacuum Freezer set to aluminium.
            """);
        text("aluminium", "Aluminium",
            "A light, highly conductive metal. Used in heat exchangers and turbines.", """
            A light, conductive metal smelted from alumina with petroleum coke anodes (or remelted from scrap in the Electric Furnace) and a huge electric current. Plan plenty of power for the Electrolyzer.

            Used in turbines, heat exchangers, magnets, robots, the first fast belts and many mid-game machines.
            """);
        text("aluminium-plate", "Aluminium Plate",
            "Rolled aluminium sheet. Heat exchanger fins; rolled on into aluminium foil.", """
            Aluminium rolled flat in the Metal Press (tier III). Heat exchangers are built from it, and it rolls on into aluminium foil.
            """);
        text("aluminium-foil", "Aluminium Foil",
            "Thin aluminium sheet for capacitors and lithium batteries.", """
            Aluminium plate rolled thin in the Metal Press (tier III). The cathode current collector of lithium batteries and the electrodes of capacitors.
            """);
        text("aluminium-wire", "Aluminium Wire",
            "Light, conductive wire for power storage and lines.", """
            Aluminium drawn in the Extruder (tier III). Lithium and vanadium flow batteries are wired with it.
            """);
        text("ore-bauxite", "Bauxite",
            "", """
            Aluminium ore, fairly common and found from close to the core outward, since aluminium is needed from mid-game on. Any basic drill mines it. No bauxite on the map? The Electric Furnace remelts scrap into aluminium.
            """);
    }

    @Override
    public void create(){
        bauxite = new Item("bauxite", Color.valueOf("c4875a")){{ hardness = 2; cost = 0.7f; }};

        redMud = new Item("red-mud", Color.valueOf("9c4632")){{ cost = 0.3f; }};

        alumina = new Item("alumina", Color.valueOf("ece8e2")){{
            cost = 0.8f;
        }};

        hotAluminium = new Item("hot-aluminium", Color.valueOf("ffb27a")){{
            cost = 1.1f;
        }};

        aluminium = new Item("aluminium", Color.valueOf("b9c4cf")){{
            cost = 1.1f;
        }};

        aluminiumPlate = new Item("aluminium-plate", Color.valueOf("b9c4cf")){{ cost = 1.2f; }};

        aluminiumFoil = new Item("aluminium-foil", Color.valueOf("d6dde3")){{ cost = 1.2f; }};

        aluminiumWire = new Item("aluminium-wire", Color.valueOf("c9d2da")){{ cost = 1.1f; }};

        oreBauxite = new OreBlock("ore-bauxite", bauxite);
        chemistryOnly(bauxite, aluminium); //refined through alumina (Alumina Refinery, Electrolyzer)
        vein(oreBauxite, 25f, 0.845f, 0.795f, 0.05f);
    }

    @Override
    public void research(Research r){
        r.after(Items.titanium, alumina);
        r.after(alumina, aluminium);
    }

    @Override
    public void menu(Menu m){
        m.after(Items.carbide, bauxite);
        m.after(bauxite, redMud);
        m.after(redMud, alumina);
        m.after(alumina, hotAluminium);
        m.after(hotAluminium, aluminium);
        m.after(aluminium, aluminiumPlate);
        m.after(aluminiumPlate, aluminiumFoil);
        m.after(aluminiumFoil, aluminiumWire);
        m.after(Aetherite.oreAetherite, oreBauxite);
    }
}
