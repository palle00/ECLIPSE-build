package eclipse.content.machines.hydrogenfuelcell;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.electrolyzer.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.power.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class HydrogenFuelCell extends Machine{
    public static Block hydrogenFuelCell;

    public HydrogenFuelCell(){
        name = "Hydrogen Fuel Cell";
        description = "Combines hydrogen and oxygen to generate power. Emits purified water as a byproduct.";
        kind = Kind.cryo;
        wiki = """
            Combines hydrogen and oxygen into power, giving purified water back. A clean generator for electrolysis setups.
            """;
    }

    @Override
    public Block create(){
        return hydrogenFuelCell = new ConsumeGenerator("hydrogen-fuel-cell"){{
            requirements(Category.power, with(Items.copper, 50, Items.lead, 40, Items.metaglass, 20, Items.graphite, 30, Items.silicon, 40, copperWire, 15));
            size = 2;
            health = 300;
            liquidCapacity = 20f;
            powerProduction = 3.5f; //210/s: one electrolyzer (120/s) feeds 1.33 cells, about +160/s net
            consumeLiquids(LiquidStack.with(Liquids.hydrogen, 6f / 60f, oxygen, 3f / 60f));
            outputLiquid = new LiquidStack(purifiedWater, 3f / 60f);
            generateEffect = Fx.none;
            //three reactions in turn: 60 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 60; interval = 3f; sine = false; }},
                new DrawGlowRegion(){{ color = Color.valueOf("7fc8ff"); }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Electrolyzer.electrolyzer;
    }

    @Override
    public Content menuAfter(){
        return Blocks.steamGenerator;
    }
}
