package eclipse.content.augments.advancedcoupler;

import eclipse.content.augments.*;
import eclipse.content.augments.augmentationcoupler.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static mindustry.type.ItemStack.*;

public class AdvancedCoupler extends BlockDefinition{
    public static Block advancedCoupler;

    public AdvancedCoupler(){
        name = "Advanced Coupler";
        description = "An augmentation coupler with two module slots.";
        wiki = """
            A coupler with two module slots.
            """;
    }

    @Override
    public Block create(){
        return advancedCoupler = new AugmentationCoupler("advanced-coupler"){{
            requirements(Category.effect, with(Items.titanium, 20, Items.silicon, 20, aluminium, 10, microchip, 5, precisionComponent, 2, circuitBoard, 2));
            health = 180;
            slots = 2;
            wells = new float[][]{{-6.5f, 0f}, {6.5f, 0f}};
            moduleSize = 12.5f;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return AugmentationCouplerDefinition.augmentationCoupler;
    }

    @Override
    public Content menuAfter(){
        return AugmentationCouplerDefinition.augmentationCoupler;
    }
}
