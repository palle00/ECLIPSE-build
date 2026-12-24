package eclipse.content.machines.industrialboiler;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.biofuelengine.*;
import eclipse.content.power.heatexchanger.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class IndustrialBoiler extends Machine{
    public static Block industrialBoiler;

    public IndustrialBoiler(){
        name = "Industrial Boiler";
        description = "Boils purified water into steam using heat. More heat produces more steam.";
        kind = Kind.steam;
        wiki = """
            Boils purified water into steam with heat. More heat gives more steam. Pair it with Steam Turbines; a Fission Reactor is its best heat source.
            """;
    }

    @Override
    public Block create(){
        return industrialBoiler = new HeatCrafter("industrial-boiler"){{
            requirements(Category.power, with(reinforcedGlass, 30, Items.titanium, 60, pumpUnit, 2, Items.graphite, 40, pressureCasing, 15));
            size = 3;
            health = 650;
            liquidCapacity = 60f;
            heatRequirement = 10f;
            maxEfficiency = 20f; //up to 200 heat: a fission reactor (80) drives it at 8x, a breeder reactor (200) at 20x
            consumeLiquid(purifiedWater, 6f / 60f);
            outputLiquid = new LiquidStack(steam, 12f / 60f);
            //the pressure climbs and is let off once: 72 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 72; interval = 3f; sine = false; }},
                new DrawHeatInput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return HeatExchanger.heatExchanger;
    }

    @Override
    public Content menuAfter(){
        return BiofuelEngine.biofuelEngine;
    }
}
