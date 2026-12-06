package eclipse.content.materials.bromine;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.materials.*;
import eclipse.content.materials.acids.*;
import eclipse.content.materials.water.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Bromine: freed from brine with chlorine, and made into a heavy bromide drilling fluid for the Lattice Drill. */
public class Bromine extends MaterialFamily{
    public static Liquid bromine, drillingFluid;

    public Bromine(){
        text("bromine", "Bromine",
            "A dense, red-brown liquid freed from brine by chlorine. Made into drilling fluid. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            Chlorine bubbled through brine in the Chemical Reactor drives out the little bromide in it as bromine. With more brine it becomes drilling fluid.
            [scarlet]Corrosive and toxic:[] a machine venting it leaks.
            """);
        text("drilling-fluid", "Drilling Fluid",
            "A heavy bromide brine. Cools and clears the Lattice Drill's heads: the strongest boost it takes.", """
            Bromine dissolved in brine in the Chemical Reactor. The Lattice Drill takes it as its boost: 3x, more than any coolant. It isn't a coolant for turrets.
            """);
    }

    @Override
    public void create(){
        bromine = new CorrosiveLiquid("bromine", Color.valueOf("a8402a")){{
            effect = StatusEffects.corroded;
            coolant = false;
            viscosity = 0.7f;
        }};
        drillingFluid = new Liquid("drilling-fluid", Color.valueOf("8a9aa8")){{
            coolant = false;
            viscosity = 0.8f;
        }};
        Chemistry.markToxic(bromine);
    }

    @Override
    public void menu(Menu m){
        m.after(Acids.chlorine, bromine);
        m.after(Water.brine, drillingFluid);
    }
}
