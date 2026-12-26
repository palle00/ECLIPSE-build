package eclipse.content.machines.anaerobicdigester;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.biochemicalfermenter.*;
import eclipse.content.machines.wastewatertreatmentplant.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.biology.Biology.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.oreprocessing.OreProcessing.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static mindustry.type.ItemStack.*;

public class AnaerobicDigester extends Machine{
    public static Block anaerobicDigester;

    public AnaerobicDigester(){
        name = "Anaerobic Digester";
        description = "Bacteria digest industrial sludge and biomass into methane and fertilizer. Needs no power.";
        kind = Kind.bio;
        chemistry = true;
        wiki = """
            Digests sludge and biomass into methane and fertilizer, without power.
            """;
    }

    @Override
    public Block create(){
        return anaerobicDigester = new GenericCrafter("anaerobic-digester"){{
            requirements(Category.crafting, with(Items.copper, 80, Items.lead, 60, Items.metaglass, 40, Items.graphite, 30, pressureCasing, 10, copperGear, 10));
            size = 3;
            health = 600;
            liquidCapacity = 30f;
            itemCapacity = 10;
            craftTime = 120f;
            consumeItems(with(industrialSludge, 2, biomass, 1));
            outputItem = new ItemStack(fertilizer, 1);
            outputLiquid = new LiquidStack(methane, 4f / 60f);
            //the dome fills and sinks once: 80 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 80; interval = 3f; sine = false; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return WastewaterTreatmentPlant.wastewaterTreatmentPlant;
    }

    @Override
    public Content menuAfter(){
        return BiochemicalFermenter.biochemicalFermenter;
    }
}
