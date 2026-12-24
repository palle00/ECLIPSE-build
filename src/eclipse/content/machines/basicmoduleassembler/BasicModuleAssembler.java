package eclipse.content.machines.basicmoduleassembler;

import arc.graphics.*;
import eclipse.content.augments.*;
import eclipse.content.augments.augmentationcoupler.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.copper.Copper.*;
import static mindustry.type.ItemStack.*;

public class BasicModuleAssembler extends Machine{
    public static Block basicModuleAssembler;

    public BasicModuleAssembler(){
        name = "Basic Module Assembler";
        description = "Builds tier I upgrade modules. Select the module to build.";
        kind = Kind.assembler;
        wiki = """
            Builds tier I modules. Tap it to choose the module; it then accepts only that module's ingredients.
            """;
    }

    @Override
    public Block create(){
        return basicModuleAssembler = new ModuleAssembler("basic-module-assembler"){{
            requirements(Category.crafting, with(Items.copper, 80, Items.lead, 60, Items.silicon, 50, Items.graphite, 30, copperGear, 20));
            size = 2;
            health = 320;
            minTier = maxTier = 1;
            consumePower(1f);
            //one module per loop: the gear drops, the case closes over it, the screwdrivers go in
            drawer = new DrawMulti(new DrawDefault(),
                new DrawModuleWork.Halves(90, 32f, 32f){{ loopTime = 360f; from = 22f / 90f; to = 42f / 90f; lit = 82f / 90f; }},
                new DrawGlowRegion(){{ color = Color.valueOf("9dffb0"); }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return AugmentationCouplerDefinition.augmentationCoupler;
    }

    @Override
    public Content menuAfter(){
        return Blocks.incinerator;
    }
}
