package eclipse.content.machines.lithiumextractor;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.thermalwasteprocessor.*;
import eclipse.content.machines.watertreatmentplant.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.lithium.Lithium.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class LithiumExtractor extends Machine{
    public static Block lithiumExtractor;

    public LithiumExtractor(){
        name = "Lithium Extractor";
        description = "Precipitates lithium carbonate out of brine with soda ash.";
        kind = Kind.chemical;
        chemistry = true;
        wiki = """
            Precipitates lithium out of brine with soda ash (as lithium carbonate, the way real brine lithium is won). A good use for the brine from water treatment and neutralizing.
            """;
    }

    @Override
    public Block create(){
        return lithiumExtractor = new GenericCrafter("lithium-extractor"){{
            requirements(Category.crafting, with(Items.lead, 60, Items.titanium, 40, Items.silicon, 40, Items.metaglass, 40, pressureCasing, 5, titaniumRod, 5));
            size = 2;
            health = 320;
            liquidCapacity = 30f;
            itemCapacity = 10;
            craftTime = 90f;
            consumeLiquid(brine, 6f / 60f);
            consumeItem(sodaAsh, 1);
            consumePower(1f);
            outputItem = new ItemStack(lithium, 1);
            craftEffect = Fx.pulverizeSmall;
            //one batch, stirred and pressed: 72 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 72; interval = 3f; sine = false; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return WaterTreatmentPlant.waterTreatmentPlant;
    }

    @Override
    public Content menuAfter(){
        return ThermalWasteProcessor.thermalWasteProcessor;
    }
}
