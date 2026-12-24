package eclipse.content.machines.coolingtower;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.watertreatmentplant.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class CoolingTower extends Machine{
    public static Block coolingTower;

    public CoolingTower(){
        name = "Cooling Tower";
        description = "Cools water by evaporation into chilled water, a cheap coolant. Some water is lost to the air.";
        kind = Kind.steam;
        wiki = """
            Cools water by evaporation into chilled water, a cheap coolant. Some water is lost. Runs faster on ice and snow.
            """;
    }

    @Override
    public Block create(){
        return coolingTower = new AttributeCrafter("cooling-tower"){{
            attribute = Biomes.cold;
            baseEfficiency = 1f;
            boostScale = 0.15f;
            maxBoost = 0.6f;
            requirements(Category.crafting, with(Items.copper, 60, Items.lead, 60, Items.metaglass, 40, copperGear, 15, rotor, 2));
            size = 3;
            health = 500;
            liquidCapacity = 40f;
            consumeLiquid(Liquids.water, 12f / 60f);
            consumePower(0.4f);
            outputLiquid = new LiquidStack(chilledWater, 10f / 60f);
            //half a turn of the sprinkler: 60 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 60; interval = 3f; sine = false; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return WaterTreatmentPlant.waterTreatmentPlant;
    }

    @Override
    public Content menuAfter(){
        return Blocks.cryofluidMixer;
    }
}
