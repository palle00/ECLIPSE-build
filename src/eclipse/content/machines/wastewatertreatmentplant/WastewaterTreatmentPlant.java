package eclipse.content.machines.wastewatertreatmentplant;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.gasseparator.*;
import eclipse.content.machines.industrialheater.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.biochemistry.Biochemistry.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.oreprocessing.OreProcessing.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class WastewaterTreatmentPlant extends Machine{
    public static Block wastewaterTreatmentPlant;

    public WastewaterTreatmentPlant(){
        name = "Wastewater Treatment Plant";
        description = "Settles and filters wastewater into purified water, leaving industrial sludge.";
        kind = Kind.chemical;
        chemistry = true;
        wiki = """
            Settles wastewater into purified water and industrial sludge. Put one after scrubbers and the methanol route.

            !tip Activated carbon|With activated carbon in it the plant runs 1.5x as fast, using one every 20 crafts.

            With [accent]chitosan[] in it, it treats twice the wastewater per batch, one chitosan each.
            """;
    }

    @Override
    public Block create(){
        return wastewaterTreatmentPlant = new RecipeCrafter("wastewater-treatment-plant"){{
            requirements(Category.crafting, with(Items.copper, 60, Items.lead, 60, Items.metaglass, 40, Items.graphite, 30, copperGear, 15));
            size = 2;
            health = 320;
            liquidCapacity = 30f;
            itemCapacity = 10;
            //one recipe: it runs without being picked
            autoSelect = true;
            recipe(1, 120f, ItemStack.empty, with(industrialSludge, 1)).liquidsIn(wastewater, 8f / 60f).liquidsOut(purifiedWater, 6f / 60f)
                .filter(activatedCarbon, 20, 1.5f);
            //chitosan clumps the dirt: twice the water per batch
            recipe(1, 120f, with(chitosan, 1), with(industrialSludge, 2)).liquidsIn(wastewater, 16f / 60f).liquidsOut(purifiedWater, 12f / 60f).named(chitosan);
            //one turn of the drum: 60 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 60; interval = 3f; sine = false; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return IndustrialHeater.industrialHeater;
    }

    @Override
    public Content menuAfter(){
        return GasSeparator.gasSeparator;
    }
}
