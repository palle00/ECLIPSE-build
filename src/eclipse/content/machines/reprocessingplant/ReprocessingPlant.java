package eclipse.content.machines.reprocessingplant;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.fissionreactor.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.nuclear.Nuclear.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static mindustry.type.ItemStack.*;

public class ReprocessingPlant extends Machine{
    public static Block reprocessingPlant;

    public ReprocessingPlant(){
        name = "Reprocessing Plant";
        description = "Dissolves spent fuel rods in nitric acid and extracts the thorium with a solvent carried in diesel (PUREX). Produces acidic waste.";
        kind = Kind.chemical;
        chemistry = true;
        wiki = """
            Recovers thorium from spent fuel rods: the rods are dissolved in nitric acid and the thorium extracted with a solvent carried in diesel, as real PUREX plants use kerosene. Produces acidic waste.
            """;
    }

    @Override
    public Block create(){
        return reprocessingPlant = new ChemicalReactor("reprocessing-plant"){{
            requirements(Category.crafting, with(polyethylene, 40, reinforcedGlass, 30, Items.titanium, 60, Items.silicon, 40, pressureCasing, 20, industrialBearing, 5));
            size = 3;
            health = 700;
            itemCapacity = 10;
            liquidCapacity = 30f;
            craftTime = 120f;
            consumeItem(spentFuelRod, 1);
            consumeLiquids(LiquidStack.with(nitricAcid, 4f / 60f, diesel, 1f / 60f));
            consumePower(2f);
            outputItem = new ItemStack(Items.thorium, 2);
            outputLiquid = new LiquidStack(acidicWaste, 3f / 60f);
            //one fuel rod chopped up: 84 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 84; interval = 3f; sine = false; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return FissionReactor.fissionReactor;
    }

    @Override
    public Content menuAfter(){
        return Blocks.phaseWeaver;
    }
}
