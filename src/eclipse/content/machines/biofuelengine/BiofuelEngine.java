package eclipse.content.machines.biofuelengine;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.biochemicalfermenter.*;
import eclipse.content.machines.combinedcycleturbine.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.consumers.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.biology.Biology.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class BiofuelEngine extends Machine{
    public static Block biofuelEngine;

    public BiofuelEngine(){
        name = "Biofuel Engine";
        description = "Burns biofuel, diesel, hydrotreated naphtha or reformate (1.5x the power) for power. Exhaust leaves as flue gas; pipe it away to use it, or it is vented. Optional oxygen gives 25% more power.";
        kind = Kind.combustion;
        wiki = """
            Burns biofuel or diesel for power (150/s either way). Biofuel is renewable if you run biomass growers and a fermenter; diesel is the Distillation Column's surplus, which little else uses.

            !tip Oxygen-enriched|Pipe in oxygen (optional) and it burns hotter: 25% more power, on top of reformate's 1.5x on the same fuel. Electrolysis, algae and the chlorine scrubber all make oxygen as a byproduct.
            """;
    }

    @Override
    public Block create(){
        return biofuelEngine = new OxygenBoost.Generator("biofuel-engine"){{
            requirements(Category.power, with(Items.copper, 50, Items.lead, 40, Items.graphite, 30, Items.silicon, 20, copperGear, 15, titaniumRod, 5));
            size = 2;
            health = 300;
            liquidCapacity = 20f;
            powerProduction = 2.5f;
            //diesel too: the distillation column makes more than anything else uses
            consume(new ConsumeLiquidFilter(l -> l == biofuel || l == diesel || l == hydrotreatedNaphtha || l == reformate, 4f / 60f){
                @Override
                public float liquidEfficiencyMultiplier(Liquid liquid){
                    return liquid == reformate ? 1.5f : 1f;
                }
            });
            consumeLiquid(oxygen, 1f / 60f).boost();
            outputLiquid = new LiquidStack(flueGas, 6f / 60f);
            generateEffect = Fx.generatespark;
            effectChance = 0.05f;
            //two turns of the crank, every cylinder fires once: 40 frames x 2 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 40; interval = 2f; sine = false; }},
                new DrawGlowRegion(){{ color = Color.valueOf("f0c64a"); }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return BiochemicalFermenter.biochemicalFermenter;
    }

    @Override
    public Content menuAfter(){
        return CombinedCycleTurbineDefinition.combinedCycleTurbine;
    }
}
