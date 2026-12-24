package eclipse.content.machines.experimentalcoreassembler;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.assembler.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static mindustry.type.ItemStack.*;

public class ExperimentalCoreAssembler extends Machine{
    public static Block coreAssembler;

    public ExperimentalCoreAssembler(){
        name = "Experimental Core Assembler";
        description = "Builds experimental cores from precision components, surge superalloy, platinum and phase fabric.";
        kind = Kind.electronics;
        wiki = """
            Builds experimental cores, the top component, from precision components, surge superalloy, platinum and phase fabric.
            """;
    }

    @Override
    public Block create(){
        return coreAssembler = new GenericCrafter("experimental-core-assembler"){{
            requirements(Category.crafting, with(Items.titanium, 120, Items.silicon, 100, Items.surgeAlloy, 40, superalloyFrame, 10, precisionComponent, 20, controlUnit, 5));
            size = 3;
            health = 800;
            itemCapacity = 10;
            craftTime = 180f;
            consumeItems(with(precisionComponent, 2, surgeSuperalloy, 1, platinum, 1, Items.phaseFabric, 1));
            consumePower(4f);
            outputItem = new ItemStack(experimentalCore, 1);
            craftEffect = Fx.smeltsmoke;
            //the rams press one core per craft: 60 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 60; interval = 3f; sine = false; }},
                new DrawGlowRegion(){{ color = Color.valueOf("c88fff"); }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Assembler.assembler;
    }

    @Override
    public Content menuAfter(){
        return Assembler.assembler;
    }
}
