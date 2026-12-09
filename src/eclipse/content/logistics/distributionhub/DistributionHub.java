package eclipse.content.logistics.distributionhub;

import eclipse.content.logistics.*;
import eclipse.content.logistics.threewaysorter.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class DistributionHub extends BlockDefinition{
    public static Block distributionHub;

    public DistributionHub(){
        name = "Distribution Hub";
        description = "A 2x2 routing junction: four item rules to the left, front or right, plus a fallback side. Input from the back.\nHandles 40 items/s. Needs a little power.";
        wiki = """
            A 2x2 sorter with four item rules and a fallback side, at 40 items per second. Needs a little power.
            """;
    }

    @Override
    public Block create(){
        return distributionHub = new FilterRouter("distribution-hub"){{
            requirements(Category.distribution, with(Items.titanium, 30, Items.silicon, 30, microchip, 4, titaniumGear, 4, precisionComponent, 2, circuitBoard, 2));
            size = 2;
            health = 400;
            slots = 4;
            itemsPerSecond = 40f;
            consumePower(0.3f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return ThreeWaySorter.threeWaySorter;
    }

    @Override
    public Content menuAfter(){
        return Blocks.distributor;
    }
}
