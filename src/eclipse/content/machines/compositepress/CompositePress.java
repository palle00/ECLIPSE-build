package eclipse.content.machines.compositepress;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.carbonfiberfurnace.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static mindustry.type.ItemStack.*;

public class CompositePress extends Machine{
    public static Block compositePress;

    public CompositePress(){
        name = "Composite Press";
        description = "Lays carbon fiber in epoxy resin and cures it into carbon composite.";
        kind = Kind.press;
        wiki = """
            Lays carbon fiber in epoxy and cures it into carbon composite, the end of the methanol route.
            """;
    }

    @Override
    public Block create(){
        return compositePress = new GenericCrafter("composite-press"){{
            requirements(Category.crafting, with(Items.graphite, 40, Items.titanium, 60, Items.silicon, 40, syntheticRubber, 20, piston, 4, precisionComponent, 5));
            size = 2;
            health = 380;
            itemCapacity = 10;
            craftTime = 90f;
            consumeItems(with(carbonFiber, 2, epoxyResin, 1));
            consumePower(1.5f);
            outputItem = new ItemStack(carbonComposite, 2);
            craftEffect = Fx.pulverizeMedium;
            //one panel laid, soaked and cooked: 72 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 72; interval = 3f; sine = false; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return CarbonFiberFurnace.carbonFiberFurnace;
    }

    @Override
    public Content menuAfter(){
        return CarbonFiberFurnace.carbonFiberFurnace;
    }
}
