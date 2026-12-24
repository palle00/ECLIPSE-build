package eclipse.content.augments.augmentationhub;

import eclipse.content.augments.*;
import eclipse.content.augments.advancedcoupler.*;
import eclipse.content.augments.militaryaugmentationinterface.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static mindustry.type.ItemStack.*;

public class AugmentationHub extends BlockDefinition{
    public static Block augmentationHub;

    public AugmentationHub(){
        name = "Industrial Augmentation Hub";
        description = "A large augmentation interface with four module slots, for heavily specialized machines.";
        wiki = """
            A large interface with four module slots for heavily upgraded machines.
            """;
    }

    @Override
    public Block create(){
        return augmentationHub = new AugmentationCoupler("augmentation-hub"){{
            requirements(Category.effect, with(Items.titanium, 60, Items.silicon, 40, microchip, 20, superalloyFrame, 10, precisionComponent, 10, controlUnit, 5));
            size = 2;
            health = 500;
            slots = 4;
            wells = new float[][]{{-13f, -13f}, {13f, -13f}, {-13f, 13f}, {13f, 13f}};
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return AdvancedCoupler.advancedCoupler;
    }

    @Override
    public Content menuAfter(){
        return MilitaryAugmentationInterface.militaryInterface;
    }
}
