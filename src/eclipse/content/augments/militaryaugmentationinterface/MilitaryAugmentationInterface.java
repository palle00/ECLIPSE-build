package eclipse.content.augments.militaryaugmentationinterface;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.augments.augmentationcoupler.*;
import eclipse.content.augments.chemicalaugmentationinterface.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.gold.Gold.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class MilitaryAugmentationInterface extends BlockDefinition{
    public static Block militaryInterface;

    public MilitaryAugmentationInterface(){
        name = "Military Augmentation Interface";
        description = "A coupler for turrets: three module slots, military modules only.";
        wiki = """
            A coupler for turrets: three slots, military modules only.
            """;
    }

    @Override
    public Block create(){
        return militaryInterface = new AugmentationCoupler("military-augmentation-interface"){{
            requirements(Category.effect, with(Items.titanium, 40, Items.silicon, 30, microchip, 5, gold, 6, precisionComponent, 5, circuitBoard, 4));
            health = 260;
            slots = 3;
            wells = new float[][]{{0f, -6.5f}, {-6.5f, 6.5f}, {6.5f, 6.5f}};
            moduleSize = 12.5f;
            onlyCategory = ModuleCategory.military;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return AugmentationCouplerDefinition.augmentationCoupler;
    }

    @Override
    public Content menuAfter(){
        return ChemicalAugmentationInterface.chemicalInterface;
    }
}
