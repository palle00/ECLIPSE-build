package eclipse.content.machines.electricheater;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.industrialheater.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.heat.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.molybdenum.Molybdenum.*;
import static mindustry.type.ItemStack.*;

public class ElectricHeater extends Machine{
    public static Block electricHeater;

    public ElectricHeater(){
        name = "Electric Heater";
        description = "Turns power into heat with molybdenum disilicide elements. Outputs heat in the direction it faces.";
        kind = Kind.electric;
        wiki = """
            Turns power into heat. No fuel, no exhaust: the simplest heater if you have power to spare.
            """;
    }

    @Override
    public Block create(){
        return electricHeater = new HeatProducer("electric-heater"){{
            requirements(Category.crafting, with(molybdenum, 20, Items.silicon, 30, Items.lead, 30, Items.graphite, 20, heatingCoil, 4, copperWire, 20));
            size = 2;
            health = 300;
            heatOutput = 4f;
            consumePower(5f); //300/s for 4 heat: more than a boiler and turbine get back from it (70/s per heat), so no free power
            drawer = new DrawMulti(new DrawDefault(),
                new DrawGlowRegion("-coils"){{ color = Color.valueOf("ff6a3d"); alpha = 0.9f; glowScale = 5f; glowIntensity = 0.3f; }},
                new DrawHeatOutput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return IndustrialHeater.industrialHeater;
    }

    @Override
    public Content menuAfter(){
        return IndustrialHeater.industrialHeater;
    }
}
