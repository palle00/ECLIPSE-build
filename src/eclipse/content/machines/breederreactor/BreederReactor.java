package eclipse.content.machines.breederreactor;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.fissionreactor.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.heat.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.nuclear.Nuclear.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static mindustry.type.ItemStack.*;

public class BreederReactor extends Machine{
    public static Block breederReactor;

    public BreederReactor(){
        name = "Breeder Reactor";
        description = "A fast reactor with a thorium blanket: 2.5 times the Fission Reactor's power, and every fuel rod comes out as two spent rods to reprocess. Cooled with liquid sodium. Point it at an Industrial Boiler.";
        kind = Kind.reactor;
        wiki = """
            Burns thorium fuel rods into 267 heat out of the front. An Industrial Boiler there covers 3 of its 4 front tiles and takes 200 of it, 2.5 times what a Fission Reactor gives: the boiler's full speed, enough for 10 Steam Turbines (14,000 power/s). Its thorium blanket breeds new fuel: every rod leaves two spent rods, and the Reprocessing Plant turns each into 2 thorium, so the fuel cycle grows. Cooled with liquid sodium from the Electrolyzer. Its boiler needs a lot of purified water and gives a lot of steam, so use several pipes.
            """;
    }

    @Override
    public Block create(){
        return breederReactor = new HeatProducer("breeder-reactor"){{
            requirements(Category.power, with(Items.thorium, 300, Items.lead, 400, tungstenPlate, 60, pressureCasing, 60, superalloyFrame, 40, controlUnit, 20));
            size = 4;
            health = 2200;
            itemCapacity = 10;
            liquidCapacity = 40f;
            craftTime = 600f;
            //a 3x3 Industrial Boiler touches 3 of the 4 front tiles, so it gets 3/4 of this: 200 heat, its full speed
            heatOutput = 800f / 3f;
            warmupRate = 0.04f;
            consumeItem(thoriumFuelRod, 1);
            consumeLiquid(liquidSodium, 2f / 60f);
            outputItem = new ItemStack(spentFuelRod, 2);
            //one blanket bred and harvested: 100 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 100; interval = 3f; sine = false; }},
                new DrawGlowRegion(){{ color = Color.valueOf("ff7ad1"); }}, new DrawHeatOutput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return FissionReactor.fissionReactor;
    }

    @Override
    public Content menuAfter(){
        return FissionReactor.fissionReactor;
    }
}
