package eclipse.content.machines.thermalwasteprocessor;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.wastewatertreatmentplant.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.oreprocessing.OreProcessing.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class ThermalWasteProcessor extends Machine{
    public static Block thermalWasteProcessor;

    public ThermalWasteProcessor(){
        name = "Thermal Waste Processor";
        description = "Burns down industrial sludge with heat from adjacent heaters, recovering scrap and sand. Gives off flue gas.";
        kind = Kind.furnace;
        chemistry = true;
        wiki = """
            Burns industrial sludge with heat from adjacent heaters, recovering scrap and sand. Gives off flue gas.
            """;
    }

    @Override
    public Block create(){
        return thermalWasteProcessor = new HeatCrafter("thermal-waste-processor"){{
            requirements(Category.crafting, with(Items.lead, 60, Items.graphite, 40, Items.titanium, 30, Items.metaglass, 20, titaniumRod, 10));
            size = 2;
            health = 340;
            itemCapacity = 10;
            liquidCapacity = 20f;
            craftTime = 90f;
            heatRequirement = 5f;
            maxEfficiency = 2f;
            consumeItem(industrialSludge, 2);
            outputItems = with(Items.scrap, 1, Items.sand, 1);
            outputLiquid = new LiquidStack(flueGas, 2f / 60f);
            ignoreLiquidFullness = true;
            craftEffect = Fx.smeltsmoke;
            //one step of the hearth: 45 frames x 2 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 45; interval = 2f; sine = false; }},
                new DrawHeatInput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return WastewaterTreatmentPlant.wastewaterTreatmentPlant;
    }

    @Override
    public Content menuAfter(){
        return WastewaterTreatmentPlant.wastewaterTreatmentPlant;
    }
}
