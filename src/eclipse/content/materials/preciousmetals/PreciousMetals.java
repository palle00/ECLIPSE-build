package eclipse.content.materials.preciousmetals;

import arc.graphics.*;
import eclipse.content.materials.*;
import eclipse.content.materials.gold.*;
import eclipse.content.materials.platinum.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/**
 * The platinum-group route: anode slime from nickel refining, the mixed precious-metal solution, its separation in the
 * Solvent Extraction Unit, and palladium.
 */
public class PreciousMetals extends MaterialFamily{
    public static Item anodeSlime, palladium;
    public static Liquid preciousMetalSolution, pgmSolution;

    public PreciousMetals(){
        text("anode-slime", "Anode Slime",
            "The sludge slow, pure nickel refining leaves under its anodes: gold, palladium and platinum.", """
            Real platinum mostly comes out of nickel refining, and this is how: the Electrolyzer's slow, pure pentlandite recipe gives less nickel but leaves anode slime (a quarter gold, a quarter palladium and over one platinum's worth per unit). The Platinum Refinery dissolves it into a precious-metal solution. Only pentlandite gives slime.
            """);
        text("precious-metal-solution", "Precious-Metal Solution",
            "Gold, palladium and platinum dissolved together in aqua regia. Parted in the Solvent Extraction Unit. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            The Platinum Refinery's solution of anode slime or heavy concentrate: per 12 units, one gold, one palladium and five platinum. The Solvent Extraction Unit pulls the gold out first; what is left is the PGM solution.
            [scarlet]Corrosive.[]
            """);
        text("pgm-solution", "PGM Solution",
            "The precious-metal solution with its gold removed: palladium and platinum. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            The raffinate of the Solvent Extraction Unit's gold recipe. A second unit pulls the palladium out of it; what is left is chloroplatinic acid, which joins the platinum chain.
            [scarlet]Corrosive.[]
            """);
        text("palladium", "Palladium",
            "A platinum-group metal and the best hydrogenation catalyst. Speeds up hydrotreating.", """
            Parted from the PGM solution in the Solvent Extraction Unit. In the Pressure Reactor it makes hydrotreating 1.5x as fast (one used per 60 crafts), and Reaction Accelerator IV modules are built with it.
            """);
    }

    @Override
    public void create(){
        anodeSlime = new Item("anode-slime", Color.valueOf("3c3a34")){{ cost = 1.2f; }};
        palladium = new Item("palladium", Color.valueOf("d8dbe2")){{ hardness = 4; cost = 1.8f; }};
        preciousMetalSolution = new CorrosiveLiquid("precious-metal-solution", Color.valueOf("b88a3a")){{
            viscosity = 0.6f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};
        pgmSolution = new CorrosiveLiquid("pgm-solution", Color.valueOf("a8583a")){{
            viscosity = 0.6f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Gold.gold, palladium);
    }

    @Override
    public void menu(Menu m){
        m.after(Gold.heavyConcentrate, anodeSlime);
        m.after(Gold.gold, palladium);
        m.after(Gold.chloroauricAcid, preciousMetalSolution, pgmSolution);
    }
}
