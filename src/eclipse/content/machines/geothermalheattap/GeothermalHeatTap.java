package eclipse.content.machines.geothermalheattap;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.electricheater.*;
import eclipse.content.machines.industrialheater.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class GeothermalHeatTap extends Machine{
    public static Block geothermalHeatTap;

    public GeothermalHeatTap(){
        name = "Geothermal Heat Tap";
        description = "Draws free heat from hot rock and magma rock, with no fuel. Can only be built on hot floors; hotter ground gives more heat.";
        kind = Kind.steam;
        wiki = """
            Free heat with no fuel, but it can only be built on hot rock or magma rock. The hotter the ground under it, the more heat.
            """;
    }

    @Override
    public Block create(){
        return geothermalHeatTap = new GeothermalHeater("geothermal-heat-tap"){{
            requirements(Category.crafting, with(Items.titanium, 40, Items.graphite, 40, Items.metaglass, 20, titaniumRod, 10, pressureCasing, 5));
            size = 2;
            health = 400;
            heatOutput = 3f; //per unit of floor heat: about 6 on full hot rock, 9 on full magma rock
            //the heat plug goes down and up once: 72 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 72; interval = 3f; sine = false; }},
                new DrawHeatOutput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return IndustrialHeater.industrialHeater;
    }

    @Override
    public Content menuAfter(){
        return ElectricHeater.electricHeater;
    }
}
