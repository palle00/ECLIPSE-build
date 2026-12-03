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
 * Solvent Extraction Unit into palladium, and the insoluble residue's rhodium, iridium and ruthenium.
 */
public class PreciousMetals extends MaterialFamily{
    public static Item anodeSlime, palladium, insolubleResidue, rhodium, iridium, ruthenium;
    public static Liquid preciousMetalSolution, pgmSolution, residueSolution, iridiumRutheniumSolution;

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
        text("insoluble-residue", "Insoluble Residue",
            "What aqua regia can't dissolve in anode slime and heavy concentrate: rhodium, iridium and ruthenium.", """
            Left behind when the Platinum Refinery dissolves anode slime or heavy concentrate: these three metals resist even aqua regia. The Electric Furnace fuses the residue with sodium hydroxide into a residue solution, which the Solvent Extraction Unit parts.
            """);
        text("residue-solution", "Residue Solution",
            "The fused residue dissolved: rhodium, iridium and ruthenium. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            From the Electric Furnace. The Solvent Extraction Unit pulls rhodium out of it; what is left is an iridium-ruthenium solution.
            [scarlet]Corrosive.[]
            """);
        text("iridium-ruthenium-solution", "Iridium-Ruthenium Solution",
            "The residue solution with its rhodium removed. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            The last step of the platinum-group cascade: the Solvent Extraction Unit parts it into iridium and ruthenium together.
            [scarlet]Corrosive.[]
            """);
        text("rhodium", "Rhodium",
            "The rarest platinum-group metal. Makes the Ostwald process faster.", """
            From the Solvent Extraction Unit. In the Pressure Reactor's Ostwald recipe it runs 1.5x as fast (one used every 60 crafts), and the Matter Replicator is built with it. Its catalyst effect is a balance choice, not chemistry.
            """);
        text("iridium", "Iridium",
            "The densest, most heat-proof metal. A crucible that lowers the Blast Furnace's heat needs.", """
            From the Solvent Extraction Unit, with ruthenium. In the Blast Furnace it is a crucible: every heated recipe needs 2 less heat while one is in the furnace, and one wears out every 100 heated crafts. The Superconducting Busbar is built with it.
            """);
        text("ruthenium", "Ruthenium",
            "A platinum-group metal that makes ammonia at half the pressure.", """
            From the Solvent Extraction Unit, with iridium. The Pressure Reactor's low-pressure ammonia recipe runs over it at 50% pressure instead of 80% (one used every 60 crafts), and the Zero-Point Efficiency Core is built with it. Its catalyst effect is a balance choice.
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
        insolubleResidue = new Item("insoluble-residue", Color.valueOf("6a6660")){{ cost = 1.4f; }};
        rhodium = new Item("rhodium", Color.valueOf("e6dfe2")){{ hardness = 4; cost = 2.2f; }};
        iridium = new Item("iridium", Color.valueOf("c6cbd6")){{ hardness = 5; cost = 2.2f; }};
        ruthenium = new Item("ruthenium", Color.valueOf("9ca2ac")){{ hardness = 4; cost = 2.2f; }};
        residueSolution = new CorrosiveLiquid("residue-solution", Color.valueOf("7a6a8a")){{
            viscosity = 0.6f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};
        iridiumRutheniumSolution = new CorrosiveLiquid("iridium-ruthenium-solution", Color.valueOf("5a7088")){{
            viscosity = 0.6f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Gold.gold, palladium);
        r.after(palladium, rhodium);
        r.after(palladium, iridium);
        r.after(palladium, ruthenium);
    }

    @Override
    public void menu(Menu m){
        m.after(Gold.heavyConcentrate, anodeSlime);
        m.after(Gold.gold, palladium, rhodium, iridium, ruthenium);
        m.after(anodeSlime, insolubleResidue);
        m.after(Gold.chloroauricAcid, preciousMetalSolution, pgmSolution, residueSolution, iridiumRutheniumSolution);
    }
}
