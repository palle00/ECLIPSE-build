package eclipse.content.machines.methanepyrolysisreactor;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class MethanePyrolysisReactor extends Machine{
    public static Block methanePyrolysisReactor;

    public MethanePyrolysisReactor(){
        name = "Methane Pyrolysis Reactor";
        description = "Cracks methane into graphite and hydrogen with heat. Graphite without coal, with hydrogen to spare.";
        kind = Kind.furnace;
        chemistry = true;
        wiki = """
            Cracks methane into graphite and hydrogen with heat: graphite without coal, plus hydrogen for chemistry.
            """;
    }

    @Override
    public Block create(){
        return methanePyrolysisReactor = new HeatCrafter("methane-pyrolysis-reactor"){{
            requirements(Category.crafting, with(Items.titanium, 60, Items.graphite, 40, Items.metaglass, 40, pressureCasing, 10, titaniumRod, 10));
            size = 3;
            health = 650;
            itemCapacity = 10;
            liquidCapacity = 30f;
            craftTime = 60f;
            heatRequirement = 10f;
            maxEfficiency = 2f;
            consumeLiquid(methane, 6f / 60f);
            consumePower(0.5f);
            outputItem = new ItemStack(Items.graphite, 2);
            outputLiquid = new LiquidStack(Liquids.hydrogen, 8f / 60f);
            craftEffect = Fx.smeltsmoke;
            //one crust grown and swept off: 72 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 72; interval = 3f; sine = false; }},
                new DrawHeatInput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.graphitePress;
    }

    @Override
    public Content menuAfter(){
        return Blocks.multiPress;
    }
}
