package eclipse.content.augments.ancientefficiencycore;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.experimentalaugmentationfacility.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.preciousmetals.PreciousMetals.*;
import static eclipse.content.materials.vanadium.Vanadium.*;
import static mindustry.type.ItemStack.*;

public class AncientEfficiencyCore extends ModuleFamily{
    public static AugmentModule zeroPointEfficiencyCore;

    public AncientEfficiencyCore(){
        text("ancient-efficiency-core", "Zero-Point Efficiency Core",
            "[purple]Legendary.[] Cuts the machine's power draw by 70% and returns a quarter of its inputs. One per machine; replaces other efficiency modules.");
        wiki = """
            Legendary: cuts the machine's power draw by 70% (ordinary modules stop at 50%) and returns a quarter of its inputs. One per machine, and it takes the efficiency slot (no Output Amplifier, Precision Fabricator or Matter Replicator alongside it).
            """;
    }

    @Override
    public void create(){
        //internal name kept from before the rename so existing saves keep their modules
        zeroPointEfficiencyCore = module("ancient-efficiency-core", ModuleCategory.legendary, 4, 0f, 3600f,
            with(Items.phaseFabric, 50, platinum, 40, vanadium, 40, microchip, 50, ruthenium, 10),
            m -> { m.powerReduction = 0.7f; m.inputSaving = 0.25f; m.legendary = true; m.exclusiveGroup = "efficiency";
                m.fit = itemConsumers; });
    }

    @Override
    public void research(Research r){
        r.after(ExperimentalAugmentationFacility.experimentalFacility, zeroPointEfficiencyCore);
    }
}
