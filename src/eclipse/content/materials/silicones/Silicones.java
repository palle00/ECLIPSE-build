package eclipse.content.materials.silicones;

import arc.graphics.*;
import eclipse.content.materials.*;
import eclipse.content.materials.petrochemicals.*;
import eclipse.content.materials.fluorine.*;
import eclipse.defs.*;
import mindustry.type.*;

/** Silicones: methyl chloride, silicone (the direct process), and silicone oil, a coolant and lubricant. */
public class Silicones extends MaterialFamily{
    public static Item silicone;
    public static Liquid methylChloride, siliconeOil;

    public Silicones(){
        text("methyl-chloride", "Methyl Chloride",
            "Methanol and hydrochloric acid made into a gas. Reacted with silicon into silicone.", """
            The Chemical Reactor makes it from methanol and hydrochloric acid, with water out of the right. The Pressure Reactor reacts it with silicon over copper into silicone, giving the hydrochloric acid back.
            """);
        text("silicone", "Silicone",
            "A silicon-oxygen polymer that stays flexible from frost to furnace heat. Sealant, oil and the Self-Sealing Conduit.", """
            Silicon and methyl chloride over a copper catalyst in the Pressure Reactor (the direct process), then hydrolysed: the hydrochloric acid comes back. The Chemical Reactor thins it into silicone oil; as sealant it builds the Self-Sealing Conduit.
            """);
        text("silicone-oil", "Silicone Oil",
            "A stable oil that neither freezes nor boils off. A coolant between water and cryofluid, and a lubricant.", """
            Silicone thinned in the Chemical Reactor. Turrets and machines that take a coolant take it: it cools better than water, not as well as cryofluid, and needs no cryofluid mixer. The Assembler uses it to lubricate sealed industrial bearings.
            """);
    }

    @Override
    public void create(){
        silicone = new Item("silicone", Color.valueOf("9fb8c8")){{ cost = 1.3f; }};
        methylChloride = new Liquid("methyl-chloride", Color.valueOf("d4e0c8")){{
            gas = true;
            coolant = false;
        }};
        siliconeOil = new Liquid("silicone-oil", Color.valueOf("b8d0dc")){{
            heatCapacity = 0.7f;
            temperature = 0.35f;
            viscosity = 0.6f;
        }};
    }

    @Override
    public void menu(Menu m){
        m.after(Fluorine.ptfe, silicone);
        m.after(Petrochemicals.methanol, methylChloride);
        m.after(methylChloride, siliconeOil);
    }
}
