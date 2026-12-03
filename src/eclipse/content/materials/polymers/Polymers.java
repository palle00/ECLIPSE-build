package eclipse.content.materials.polymers;

import arc.graphics.*;
import eclipse.content.materials.lead.*;
import eclipse.content.materials.petrochemicals.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Plastics and composites: polyethylene and its catalyst, PVC and vinyl chloride, rubber, epoxy, carbon fibre and carbon composite. */
public class Polymers extends MaterialFamily{
    public static Item polyethylene, polymerCatalyst, pvc, syntheticRubber, epoxyResin, carbonFiber, carbonComposite;
    public static Liquid vinylChloride;

    public Polymers(){
        text("polyethylene", "Polyethylene",
            "A tough, chemically resistant plastic made from ethylene. Used for casings and corrosion-proof equipment.", """
            The first ECLIPSE plastic, polymerized from ethylene in the Pressure Reactor with a polymer catalyst. Ethylene comes from naphtha in the Steam Cracker, so polyethylene needs the whole oil line: Distillation Column, heater and cracker.

            It goes into casings, circuit boards, microchip packaging and corrosion-proof liquid blocks.
            """);
        text("polymer-catalyst", "Polymer Catalyst",
            "A titanium chloride (Ziegler-Natta) catalyst. Enables polymerization and is only slowly used up.", """
            A titanium chloride catalyst made in the Chemical Reactor from titanium and chlorine. The Pressure Reactor and the Pressure Reactor hold it while they work and only use one up every several crafts, so a small supply lasts a long time.
            """);
        text("vinyl-chloride", "Vinyl Chloride",
            "The monomer of PVC, made from ethylene and chlorine, or from ethylene and hydrochloric acid with oxygen.", """
            Two routes, one product: the Steam Cracker cracks ethylene and chlorine into vinyl chloride and hydrogen chloride (direct chlorination), and the Chemical Reactor turns ethylene, hydrochloric acid and oxygen into vinyl chloride (oxychlorination, which gives off a little heat). Run both and the hydrochloric acid one makes, the other uses: the balanced plant. The Pressure Reactor polymerizes it into PVC.
            """);
        text("pvc", "PVC",
            "Polyvinyl chloride: a cheap, chlorine-based plastic. Corrosion-proof pipes and cable insulation.", """
            Polymerized from vinyl chloride in the Pressure Reactor over the polymer catalyst. More than half of it is chlorine, so it's where surplus chlorine from chlor-alkali goes. PVC conduits carry acids at a lower cost than polymer conduits, and the Circuit Assembler insulates cable with it instead of rubber.
            """);
        text("synthetic-rubber", "Synthetic Rubber",
            "Vulcanized ethylene-propylene rubber. Used for seals, gaskets and belts in advanced machinery.", """
            Rubber polymerized from ethylene and propylene with a polymer catalyst and vulcanized with sulfur. Seals and belts for advanced machinery.
            """);
        text("epoxy-resin", "Epoxy Resin",
            "A hard-setting resin. Binds carbon fiber into composite.", """
            A hard-setting resin from propylene, chlorine and sodium hydroxide. It binds carbon fiber into carbon composite.
            """);
        text("carbon-fiber", "Carbon Fiber",
            "Strong, light fiber made by carbonizing acrylonitrile at very high temperature.", """
            Acrylonitrile spun and carbonized at very high heat in the Carbon Fiber Furnace. Pressed with epoxy it becomes carbon composite.
            """);
        text("carbon-composite", "Carbon Composite",
            "Carbon fiber set in epoxy. A light, extremely strong armor material.", """
            Carbon fiber set in epoxy: light and extremely strong. Composite walls, robots, late units and the orbital platform are built with it.
            """);
    }

    @Override
    public void create(){
        polyethylene = new Item("polyethylene", Color.valueOf("e3ecf0")){{
            flammability = 0.3f;
            cost = 1.2f;
        }};

        polymerCatalyst = new Item("polymer-catalyst", Color.valueOf("b07ad6")){{
            cost = 1.5f;
        }};

        pvc = new Item("pvc", Color.valueOf("dfe3e6")){{
            flammability = 0.1f;
            cost = 1.1f;
        }};

        vinylChloride = new Liquid("vinyl-chloride", Color.valueOf("c8d8b8")){{
            gas = true;
            flammability = 0.6f;
            coolant = false;
        }};

        syntheticRubber = new Item("synthetic-rubber", Color.valueOf("3a3a40")){{
            flammability = 0.4f;
            cost = 1.3f;
        }};

        epoxyResin = new Item("epoxy-resin", Color.valueOf("e0a94a")){{
            flammability = 0.3f;
            cost = 1.3f;
        }};

        carbonFiber = new Item("carbon-fiber", Color.valueOf("2b2d33")){{
            cost = 1.6f;
        }};

        carbonComposite = new Item("carbon-composite", Color.valueOf("4a5260")){{
            cost = 2f;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Petrochemicals.sulfur, polyethylene);
        r.after(Petrochemicals.sulfur, polymerCatalyst);
        r.after(polyethylene, pvc);
        r.after(polyethylene, syntheticRubber);
        r.after(polyethylene, epoxyResin);
        r.after(syntheticRubber, carbonFiber);
        r.after(carbonFiber, carbonComposite);
    }

    @Override
    public void menu(Menu m){
        m.after(Items.plastanium, polyethylene);
        m.after(polyethylene, polymerCatalyst, pvc);
        m.after(Petrochemicals.ethylene, vinylChloride);
        m.after(Lead.leadAcidCell, syntheticRubber);
        m.after(syntheticRubber, epoxyResin);
        m.after(epoxyResin, carbonFiber);
        m.after(carbonFiber, carbonComposite);
    }
}
