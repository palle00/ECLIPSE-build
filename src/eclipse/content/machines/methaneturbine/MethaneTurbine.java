package eclipse.content.machines.methaneturbine;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.distillationcolumn.*;
import eclipse.content.machines.hydrogenfuelcell.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static mindustry.type.ItemStack.*;

public class MethaneTurbine extends Machine{
    public static Block methaneTurbine;

    public MethaneTurbine(){
        name = "Methane Turbine";
        description = "Burns methane to generate a large amount of power. Exhaust leaves as flue gas; pipe it to a scrubber or gas separator, or it is vented. Optional oxygen gives 25% more power.";
        kind = Kind.combustion;
        wiki = """
            Burns methane for a large amount of power. Pipe the flue gas to a scrubber or gas separator, or it is vented.

            !tip Oxygen-enriched|Pipe in oxygen (optional) and it burns hotter: 25% more power (450/s) on the same fuel. Electrolysis, algae and the chlorine scrubber all make oxygen as a byproduct.
            """;
    }

    @Override
    public Block create(){
        return methaneTurbine = new OxygenBoost.Generator("methane-turbine"){{
            requirements(Category.power, with(Items.lead, 50, Items.titanium, 40, Items.silicon, 30, industrialBearing, 10, magnetWire, 20, rotor, 4));
            size = 2;
            health = 320;
            liquidCapacity = 20f;
            powerProduction = 6f; //360/s
            consumeLiquid(methane, 6f / 60f);
            consumeLiquid(oxygen, 1.5f / 60f).boost();
            outputLiquid = new LiquidStack(flueGas, 12f / 60f);
            generateEffect = Fx.generatespark;
            effectChance = 0.05f;
            //three turns of the wheel: 48 frames x 2 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 48; interval = 2f; sine = false; }},
                new DrawGlowRegion(){{ color = Color.valueOf("ff9a4a"); }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return DistillationColumn.distillationColumn;
    }

    @Override
    public Content menuAfter(){
        return HydrogenFuelCell.hydrogenFuelCell;
    }
}
