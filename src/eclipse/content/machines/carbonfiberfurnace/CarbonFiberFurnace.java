package eclipse.content.machines.carbonfiberfurnace;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.gasseparator.*;
import eclipse.content.machines.steamcracker.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static mindustry.type.ItemStack.*;

public class CarbonFiberFurnace extends Machine{
    public static Block carbonFiberFurnace;

    public CarbonFiberFurnace(){
        name = "Carbon Fiber Furnace";
        description = "Spins acrylonitrile into fiber and carbonizes it. Needs a lot of heat from adjacent heaters. Gives off flue gas.";
        kind = Kind.furnace;
        wiki = """
            Spins acrylonitrile into fiber and carbonizes it. It needs a lot of heat, so plan two heaters or a heat exchanger network. Gives off flue gas.
            """;
    }

    @Override
    public Block create(){
        return carbonFiberFurnace = new HeatCrafter("carbon-fiber-furnace"){{
            requirements(Category.crafting, with(Items.graphite, 60, Items.titanium, 80, Items.silicon, 60, superalloyPlate, 10, industrialBearing, 10, superalloyFrame, 10));
            size = 3;
            health = 700;
            liquidCapacity = 30f;
            itemCapacity = 10;
            craftTime = 60f;
            heatRequirement = 12f;
            maxEfficiency = 2f;
            consumeLiquids(LiquidStack.with(acrylonitrile, 4f / 60f, Liquids.nitrogen, 2f / 60f));
            consumePower(1f);
            outputItem = new ItemStack(carbonFiber, 1);
            outputLiquid = new LiquidStack(flueGas, 2f / 60f);
            ignoreLiquidFullness = true;
            craftEffect = Fx.smeltsmoke;
            //one spool filled and changed: 72 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 72; interval = 3f; sine = false; }},
                new DrawHeatInput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return GasSeparator.gasSeparator;
    }

    @Override
    public Content menuAfter(){
        return SteamCracker.steamCracker;
    }
}
