package eclipse.content.augments.chemicalaugmentationinterface;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.augments.advancedcoupler.*;
import eclipse.content.augments.augmentationcoupler.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static mindustry.type.ItemStack.*;

public class ChemicalAugmentationInterface extends BlockDefinition{
    public static Block chemicalInterface;

    public ChemicalAugmentationInterface(){
        name = "Chemical Augmentation Interface";
        description = "A coupler for chemical plants: three module slots and a large coolant tank. Only accepts chemical modules.";
        wiki = """
            A coupler for chemical machines: three slots, chemical modules only, and a large coolant tank for modules that need cooling.
            """;
    }

    @Override
    public Block create(){
        return chemicalInterface = new AugmentationCoupler("chemical-augmentation-interface"){{
            requirements(Category.effect, with(polyethylene, 20, reinforcedGlass, 15, microchip, 5, Items.titanium, 20, pressureCasing, 10, circuitBoard, 4));
            health = 200;
            slots = 3;
            wells = new float[][]{{-6.5f, -6.5f}, {6.5f, -6.5f}, {-6.5f, 6.5f}};
            moduleSize = 12.5f;
            onlyCategory = ModuleCategory.chemical;
            liquidCapacity = 60f;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return AugmentationCouplerDefinition.augmentationCoupler;
    }

    @Override
    public Content menuAfter(){
        return AdvancedCoupler.advancedCoupler;
    }
}
