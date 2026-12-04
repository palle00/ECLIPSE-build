package eclipse.content.materials.aetherite;

import arc.graphics.*;
import eclipse.content.materials.platinum.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.platinum.Platinum.*;

/** Aetherite: its ore, the crystal and the superconductors made from it. */
public class Aetherite extends MaterialFamily{
    public static Item aetherite, superconductor, superconductingMotor;
    public static Block oreAetherite;

    public Aetherite(){
        text("aetherite", "Aetherite",
            "A rare energy crystal, found deep in far-off ground or washed out of crushed ore. Stores enormous amounts of energy; used in Tier V modules and Aetherite Capacitors.", """
            A rare energy crystal. Deposits lie farthest from your core and need a carbide drill; the Ore Washer turns up one now and then.

            Aetherite powers Tier V modules, Aetherite Capacitors, superconductors and the Orbital Weapons Platform's strikes.
            """);
        text("superconductor", "Superconductor",
            "An exotic ceramic that carries current without resistance when kept cold. Made in the Chemical Synthesis Complex; needed for the World Engine and the Temporal Interference Array.", """
            The most advanced material, synthesized in the Chemical Synthesis Complex from copper wire and aetherite in nitric acid, under pressure, over platinum, cooled by liquid nitrogen. The World Engine, the Temporal Interference Array and the Orbital Weapons Platform need it.
            """);
        text("superconducting-motor", "Superconducting Motor",
            "A motor with superconducting windings, kept cold with liquid nitrogen.", """
            Superconductor windings in a superalloy housing, cooled with liquid nitrogen while it is built in the Assembler (tier V). The Titan Manufacturing Complex and the Lattice Drill are driven by them.
            """);
        text("ore-aetherite", "Aetherite Deposit",
            "Rare aetherite crystals, found far from the starting core on new sectors. Needs a carbide drill or better.", """
            Energy crystals in small deposits, the farthest of all from the starting core. Mine them with a Carbide Drill.
            """);
    }

    @Override
    public void create(){
        aetherite = new Item("aetherite", Color.valueOf("7fe0ff")){{ cost = 2.5f; hardness = 4; radioactivity = 0.1f; }};

        superconductor = new Item("superconductor", Color.valueOf("8fd0ff")){{ cost = 3f; }};

        superconductingMotor = new Item("superconducting-motor", Color.valueOf("8fd0ff")){{ cost = 3.5f; }};

        oreAetherite = new OreBlock("ore-aetherite", aetherite);
        minedAsIs(aetherite);
        vein(oreAetherite, 14f, 0.91f, 0.86f, 0.55f);
    }

    @Override
    public void research(Research r){
        r.after(Items.phaseFabric, aetherite);
        r.after(aetherite, superconductor);
    }

    @Override
    public void menu(Menu m){
        m.after(Items.phaseFabric, aetherite);
        m.after(aetherite, superconductor);
        m.after(superconductor, superconductingMotor);
        m.after(Platinum.oreCooperite, oreAetherite);
    }
}
