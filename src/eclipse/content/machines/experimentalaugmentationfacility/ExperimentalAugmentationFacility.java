package eclipse.content.machines.experimentalaugmentationfacility;

import arc.graphics.*;
import eclipse.content.augments.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static mindustry.type.ItemStack.*;

public class ExperimentalAugmentationFacility extends Machine{
    public static Block experimentalFacility;

    public ExperimentalAugmentationFacility(){
        name = "Experimental Augmentation Facility";
        description = "Builds tier IV and legendary modules from the most advanced materials available.";
        kind = Kind.assembler;
        wiki = """
            Builds tier IV, unique and legendary modules from the most advanced materials.
            """;
    }

    @Override
    public Block create(){
        return experimentalFacility = new ModuleAssembler("experimental-augmentation-facility"){{
            //every loop the arm brings a core, then a sheet of phase fabric, and the towers strike after each
            drawer = new DrawMulti(new DrawDefault(), Animations.spin("-ring-a", 1.2f, 0f, 2f), Animations.spin("-ring-b", -2f, 0f, 2f),
                new DrawModuleWork.Growing(100, 65f, 56f){{ loopTime = 600f; steps = new float[]{0.31f, 0.81f}; edge = Color.valueOf("e8d8ff"); }},
                new DrawGlowRegion(){{ color = Color.valueOf("c88fff"); }});
            requirements(Category.crafting, with(Items.titanium, 120, Items.phaseFabric, 40, microchip, 60, surgeSuperalloy, 30, superalloyFrame, 20, precisionComponent, 20));
            size = 4;
            health = 1200;
            minTier = maxTier = 4;
            itemCapacity = 80;
            consumePower(8f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return AdvancedModuleAssembler.advancedModuleAssembler;
    }

    @Override
    public Content menuAfter(){
        return AdvancedModuleAssembler.advancedModuleAssembler;
    }
}
