package eclipse.content.materials.propellants;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.materials.*;
import eclipse.content.materials.nitrogenchemistry.*;
import eclipse.content.materials.petrochemicals.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Rocket propellants for the Orbital Weapons Platform (hydrogen peroxide; hydrazine and dinitrogen tetroxide) and oxyliquit. */
public class Propellants extends MaterialFamily{
    public static Item oxyliquit;
    public static Liquid hydrogenPeroxide, sodiumHypochlorite, hydrazine, dinitrogenTetroxide;

    public Propellants(){
        text("hydrogen-peroxide", "Hydrogen Peroxide",
            "A strong oxidizer that decomposes into steam and oxygen. A propellant on its own.", """
            Hydrogen and oxygen joined over palladium in the Pressure Reactor (the anthraquinone process). Concentrated, it is a monopropellant: the Orbital Weapons Platform charges 1.25x as fast on it as on reformate and oxygen.
            """);
        text("sodium-hypochlorite", "Sodium Hypochlorite",
            "Bleach: chlorine absorbed in sodium hydroxide. The oxidizer that makes hydrazine. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            The Chemical Reactor absorbs chlorine in sodium hydroxide into it, with brine out of the right. With ammonia it makes hydrazine.
            [scarlet]Corrosive.[]
            """);
        text("hydrazine", "Hydrazine",
            "A toxic rocket fuel that ignites on contact with dinitrogen tetroxide.", """
            Ammonia oxidized by sodium hypochlorite in the Chemical Reactor (the Olin Raschig process), brine out of the right. With dinitrogen tetroxide it is the best propellant: the Orbital Weapons Platform charges 1.5x as fast.
            [scarlet]Toxic:[] a machine venting it leaks.
            """);
        text("dinitrogen-tetroxide", "Dinitrogen Tetroxide",
            "Nitrogen dioxide cooled until it pairs up. The oxidizer for hydrazine.", """
            The Vacuum Freezer cools nitrogen dioxide with cryofluid until two molecules join into one. Burned with hydrazine in the Orbital Weapons Platform.
            [scarlet]Toxic:[] a machine venting it leaks.
            """);
        text("oxyliquit", "Oxyliquit",
            "Petroleum coke soaked in condensed oxygen: a cheap, powerful blasting charge.", """
            The Vacuum Freezer soaks petroleum coke in oxygen it condenses with liquid nitrogen. The Bombard and the Ripple fire it as shells with a wide blast.
            """);
    }

    @Override
    public void create(){
        hydrogenPeroxide = new Liquid("hydrogen-peroxide", Color.valueOf("d8eef4")){{
            coolant = false;
            explosiveness = 0.4f;
        }};
        sodiumHypochlorite = new CorrosiveLiquid("sodium-hypochlorite", Color.valueOf("e4f0b0")){{
            effect = StatusEffects.corroded;
            coolant = false;
        }};
        hydrazine = new Liquid("hydrazine", Color.valueOf("c8d8f0")){{
            coolant = false;
            flammability = 1.2f;
            explosiveness = 0.6f;
        }};
        dinitrogenTetroxide = new Liquid("dinitrogen-tetroxide", Color.valueOf("c8703a")){{
            coolant = false;
        }};
        Chemistry.markToxic(hydrazine, dinitrogenTetroxide);
        oxyliquit = new Item("oxyliquit", Color.valueOf("4a5a78")){{ cost = 1f; explosiveness = 1.4f; flammability = 0.8f; }};
    }

    @Override
    public void menu(Menu m){
        m.after(Items.blastCompound, oxyliquit);
        m.after(NitrogenChemistry.nitrogenDioxide, dinitrogenTetroxide);
        m.after(NitrogenChemistry.ammonia, hydrazine);
        m.after(Petrochemicals.methanol, hydrogenPeroxide);
        m.after(hydrogenPeroxide, sodiumHypochlorite);
    }
}
