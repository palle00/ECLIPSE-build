package eclipse.content.materials.molybdenum;

import arc.graphics.*;
import eclipse.content.materials.cobalt.*;
import eclipse.content.materials.nickel.*;
import eclipse.content.materials.tungsten.*;
import eclipse.defs.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.content.materials.molybdenum.Molybdenum.*;

/** Molybdenum: its ore (molybdenite) and the metal. */
public class Molybdenum extends MaterialFamily{
    public static Item molybdenite, molybdenum;
    public static Block oreMolybdenum;

    public Molybdenum(){
        text("molybdenite", "Molybdenite",
            "Molybdenum disulfide, the molybdenum ore. Processed into molybdenum.", """
            Molybdenum disulfide, the molybdenum ore. What the molybdenum veins drop. Three ways to get molybdenum out of it: crush and sort it in the Ore Crusher (1 molybdenum per ore), float it in the Flotation Cell with water (1.5 per ore, with sulfur), or leach it in sulfuric acid and electrowin it in the Electrolyzer (2 per ore, with sulfur; acidic waste).
            """);
        text("molybdenum", "Molybdenum",
            "A refractory metal with a very high melting point. Its silicide makes excellent electric heating elements.", """
            A refractory metal. Its ore is fairly common; the Ore Washer also separates it from crushed scrap.

            Molybdenum makes electric heating elements and is the catalyst of the Pressure Reactor.
            """);
        text("ore-molybdenum", "Molybdenum Ore",
            "", """
            A fairly common ore, found a short way from the starting core.
            """);
    }

    @Override
    public void create(){
        molybdenum = new Item("molybdenum", Color.valueOf("8c9bb0")){{
            hardness = 3;
            cost = 1.1f;
        }};

        molybdenite = new Item("molybdenite", Color.valueOf("6f7686")){{ hardness = molybdenum.hardness; cost = molybdenum.cost * 0.6f; }};

        oreMolybdenum = new OreBlock("ore-molybdenum", molybdenite);
        mineral(molybdenite, molybdenum);
        vein(oreMolybdenum, 22f, 0.86f, 0.81f, 0.15f);
    }

    @Override
    public void research(Research r){
        r.after(Nickel.nickel, molybdenum);
    }

    @Override
    public void menu(Menu m){
        m.after(Tungsten.wolframite, molybdenite);
        m.after(Cobalt.cobalt, molybdenum);
        m.after(Tungsten.oreTungsten, oreMolybdenum);
    }
}
