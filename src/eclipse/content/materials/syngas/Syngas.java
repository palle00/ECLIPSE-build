package eclipse.content.materials.syngas;

import arc.graphics.*;
import eclipse.content.materials.*;
import eclipse.content.materials.petrochemicals.*;
import eclipse.defs.*;
import mindustry.type.*;

/** Syngas: hydrogen and carbon monoxide from the Plasma Torch, made into methanol. */
public class Syngas extends MaterialFamily{
    public static Liquid syngas;

    public Syngas(){
        text("syngas", "Syngas",
            "Hydrogen and carbon monoxide: what is left of waste broken down in a plasma arc. Made into methanol.", """
            The Plasma Torch's gas, out of its right side. The Pressure Reactor turns it into methanol (carbon monoxide and twice the hydrogen), the start of olefins, methyl chloride and the rest of the C1 chemistry.
            """);
    }

    @Override
    public void create(){
        syngas = new Liquid("syngas", Color.valueOf("b8b0a0")){{
            gas = true;
            coolant = false;
            flammability = 1f;
        }};
    }

    @Override
    public void menu(Menu m){
        m.after(Petrochemicals.methanol, syngas);
    }
}
