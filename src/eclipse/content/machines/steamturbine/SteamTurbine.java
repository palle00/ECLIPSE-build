package eclipse.content.machines.steamturbine;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.industrialboiler.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.power.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class SteamTurbine extends Machine{
    public static Block steamTurbine;

    public SteamTurbine(){
        name = "Steam Turbine";
        description = "Generates power from steam and returns most of the water as purified water.";
        kind = Kind.steam;
        wiki = """
            Turns steam into power and returns most of the water as purified water, so a boiler loop needs little fresh water.
            """;
    }

    @Override
    public Block create(){
        return steamTurbine = new ConsumeGenerator("steam-turbine"){{
            requirements(Category.power, with(aluminium, 60, cobalt, 20, industrialBearing, 20, superalloyFrame, 5, titaniumRing, 20, permanentMagnetMotor, 4));
            size = 3;
            health = 600;
            liquidCapacity = 40f;
            powerProduction = 70f / 3f; //1,400/s: a fission reactor + boiler + 4 turbines gives 5,600/s, a breeder reactor's 10 give 14,000/s
            //70 power per heat through a boiler: below the Electric Heater's 75 per heat, or heaters and turbines would make free power
            consumeLiquid(steam, 24f / 60f);
            outputLiquid = new LiquidStack(purifiedWater, 10f / 60f);
            generateEffect = Fx.steam;
            effectChance = 0.04f;
            //two turns of the shaft: 40 frames x 2 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 40; interval = 2f; sine = false; }},
                new DrawGlowRegion(){{ color = Color.valueOf("9fd8ff"); }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return IndustrialBoiler.industrialBoiler;
    }

    @Override
    public Content menuAfter(){
        return IndustrialBoiler.industrialBoiler;
    }
}
