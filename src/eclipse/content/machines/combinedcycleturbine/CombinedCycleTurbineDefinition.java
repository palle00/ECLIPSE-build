package eclipse.content.machines.combinedcycleturbine;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.methaneturbine.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static mindustry.type.ItemStack.*;

public class CombinedCycleTurbineDefinition extends Machine{
    public static Block combinedCycleTurbine;

    public CombinedCycleTurbineDefinition(){
        name = "Combined-Cycle Turbine";
        description = "A large gas turbine: more power per methane than the Methane Turbine. Its hot exhaust also gives heat out of the front; put an Industrial Boiler there for even more power. Pipe the flue gas away, or it is vented.";
        kind = Kind.combustion;
        wiki = """
            Burns methane for 2,400 power/s, twice the Methane Turbine's power per methane. The exhaust is still hot: 13 heat leaves the front (rotate it to aim). An Industrial Boiler there takes 10 of it, enough to run one Steam Turbine at half speed, another 700/s. Pipe the flue gas to a scrubber or gas separator, or it is vented.
            """;
    }

    @Override
    public Block create(){
        return combinedCycleTurbine = new CombinedCycleTurbine("combined-cycle-turbine"){{
            requirements(Category.power, with(Items.titanium, 200, superalloyFrame, 20, pressureCasing, 20, industrialBearing, 20, rotor, 10, permanentMagnetMotor, 6));
            size = 4;
            health = 1100;
            liquidCapacity = 80f;
            powerProduction = 40f; //2400/s
            heatOutput = 40f / 3f; //a 3x3 Industrial Boiler in front gets 3/4: 10 heat, steam for half a Steam Turbine (+700/s)
            consumeLiquid(methane, 20f / 60f); //120 power per methane: twice the Methane Turbine, beating heater + boiler (70)
            outputLiquid = new LiquidStack(flueGas, 23f / 60f);
            generateEffect = Fx.generatespark;
            effectChance = 0.08f;
            //two turns of the shaft: 40 frames x 2 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 40; interval = 2f; sine = false; }},
                new DrawGlowRegion(){{ color = Color.valueOf("ff9a4a"); }}, new DrawHeatOutput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return MethaneTurbine.methaneTurbine;
    }

    @Override
    public Content menuAfter(){
        return MethaneTurbine.methaneTurbine;
    }
}
