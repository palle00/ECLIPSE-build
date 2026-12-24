package eclipse.content.machines.industrialheater;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.distillationcolumn.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class IndustrialHeater extends Machine{
    public static Block industrialHeater;

    public IndustrialHeater(){
        name = "Industrial Heater";
        description = "Burns methane to produce heat. Outputs heat in the direction it faces. Exhaust leaves as flue gas; pipe it away to use it, or it is vented. Optional oxygen gives 25% more heat.";
        kind = Kind.combustion;
        wiki = """
            Burns methane into heat and sends it out of the side it faces. Its flue gas is vented unless you pipe it away.

            !tip Oxygen-enriched|Pipe in oxygen (optional) and it burns hotter: 25% more heat (6.25) on the same fuel. Electrolysis, algae and the chlorine scrubber all make oxygen as a byproduct.
            """;
    }

    @Override
    public Block create(){
        return industrialHeater = new OxygenBoost.Heater("industrial-heater"){{
            requirements(Category.crafting, with(Items.lead, 40, Items.graphite, 30, Items.silicon, 20, Items.metaglass, 20, titaniumRod, 5));
            size = 2;
            health = 300;
            liquidCapacity = 20f;
            heatOutput = 5f;
            consumeLiquid(methane, 5f / 60f); //70 power per methane through a boiler: below the Combined-Cycle Turbine
            consumeLiquid(oxygen, 1.25f / 60f).boost(); //87.5 with oxygen: still below it
            outputLiquid = new LiquidStack(flueGas, 10f / 60f);
            ignoreLiquidFullness = true;
            //the flames flare up once round the burner: 48 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 48; interval = 3f; sine = false; }},
                new DrawHeatOutput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return DistillationColumn.distillationColumn;
    }

    @Override
    public Content menuAfter(){
        return DistillationColumn.distillationColumn;
    }
}
