package eclipse.content.machines.watertreatmentplant;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.coolingtower.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class WaterTreatmentPlant extends Machine{
    public static Block waterTreatmentPlant;

    public WaterTreatmentPlant(){
        name = "Water Treatment Plant";
        description = "Filters water into purified water. Rejected salts leave as brine.\nPurified water exits the left side, brine exits the right side.";
        kind = Kind.chemical;
        chemistry = true;
        wiki = """
            The root of the chemical industry. Feed it water (and power): purified water comes out of the left side, brine out of the right.
            Both outputs must be able to leave, or the plant stops: send brine to a Electrolyzer or Lithium Extractor.

            !tip Activated carbon|With activated carbon in it the plant runs 1.5x as fast, using one every 20 crafts.
            """;
    }

    @Override
    public Block create(){
        return waterTreatmentPlant = new RecipeCrafter("water-treatment-plant"){{
            requirements(Category.crafting, with(copperPlate, 30, Items.lead, 50, Items.metaglass, 40, Items.graphite, 25, copperGear, 10));
            size = 2;
            health = 320;
            liquidCapacity = 30f;
            //one recipe: it runs without being picked
            autoSelect = true;
            recipe(1, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(Liquids.water, 18f / 60f).liquidsOut(purifiedWater, 13f / 60f, brine, 5f / 60f)
                .sides(1, 3).filter(activatedCarbon, 20, 1.5f);
            //one stroke of the piston: 60 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 60; interval = 3f; sine = false; }},
                new DrawRecipeOutputs());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.mechanicalPump;
    }

    @Override
    public Content menuAfter(){
        return CoolingTower.coolingTower;
    }
}
