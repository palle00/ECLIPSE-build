package eclipse.content.augments.matterreplicator;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.experimentalaugmentationfacility.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.preciousmetals.PreciousMetals.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static mindustry.type.ItemStack.*;

public class MatterReplicator extends ModuleFamily{
    public static AugmentModule matterReplicator;

    public MatterReplicator(){
        text("matter-replicator", "Matter Replicator",
            "[purple]Legendary.[] 80% more output per cycle with no slowdown, above the usual 50% cap. One per machine; replaces other efficiency modules.");
        wiki = """
            Legendary: 80% more output per cycle with no slowdown, above the 50% cap ordinary modules stop at. One per machine, and it takes the efficiency slot (no Output Amplifier or Precision Fabricator alongside it).
            """;
    }

    @Override
    public void create(){
        matterReplicator = module("matter-replicator", ModuleCategory.legendary, 4, 4f, 3600f,
            with(Items.phaseFabric, 60, surgeSuperalloy, 30, microchip, 60, highPuritySilicon, 40, rhodium, 10),
            m -> { m.yieldBonus = 0.8f; m.legendary = true; m.exclusiveGroup = "efficiency"; m.fit = itemProducers; });
    }

    @Override
    public void research(Research r){
        r.after(ExperimentalAugmentationFacility.experimentalFacility, matterReplicator);
    }
}
