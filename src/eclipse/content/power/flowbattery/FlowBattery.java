package eclipse.content.power.flowbattery;

import eclipse.content.machines.*;
import eclipse.content.power.lithiumbattery.*;
import eclipse.defs.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.power.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.vanadium.Vanadium.*;
import static mindustry.type.ItemStack.*;

public class FlowBattery extends BlockDefinition{
    public static Block flowBattery;

    public FlowBattery(){
        name = "Vanadium Flow Battery";
        description = "Stores energy in tanks of vanadium electrolyte. The largest battery available.";
        wiki = """
            The largest battery: vanadium electrolyte in big tanks.
            """;
    }

    @Override
    public Block create(){
        return flowBattery = new Battery("flow-battery"){{
            requirements(Category.power, with(vanadium, 60, polyethylene, 40, pressureCasing, 10, pumpUnit, 4, aluminiumWire, 30, carbonFiber, 10));
            size = 3;
            health = 700;
            consumePowerBuffered(120000f);
            baseExplosiveness = 2f;
            drawer = new DrawMulti(new DrawDefault(), Animations.spin("-pump", 4f, -6.75f, -7.5f), Animations.spin("-pump", 4f, 6.75f, -7.5f), new DrawPower());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return LithiumBattery.lithiumBattery;
    }

    @Override
    public Content menuAfter(){
        return LithiumBattery.lithiumBattery;
    }
}
