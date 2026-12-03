package eclipse.content.machines.distillationcolumn;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.watertreatmentplant.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static mindustry.type.ItemStack.*;

public class DistillationColumn extends Machine{
    public static Block distillationColumn;

    public DistillationColumn(){
        name = "Distillation Column";
        description = "Separates crude oil into fractions and cokes the residue into petroleum coke, with some sulfur.\nNaphtha exits the left side, methane the right side, diesel the front; sour gas (hydrogen sulfide) the back, vented if nothing takes it.";
        kind = Kind.chemical;
        wiki = """
            Separates crude oil: naphtha leaves the left side, methane (refinery gas) the right side and diesel the front; the heavy residue is coked into petroleum coke, with a little sulfur. The sour gas, [accent]hydrogen sulfide[], leaves the back. It is vented if nothing takes it, with a leak warning; send it to a pair of Chemical Reactors running the Claus process to turn it into sulfur (and some heat). This is where the oil route to plastics, fuel, graphite and acid starts.

            !tip Feed the oil from the side|The back is where the sour gas leaves: bring the oil in with a conduit, which never takes gas back.
            """;
    }

    @Override
    public Block create(){
        return distillationColumn = new RecipeCrafter("distillation-column"){{
            requirements(Category.crafting, with(Items.lead, 100, Items.metaglass, 60, Items.titanium, 60, Items.silicon, 40, pressureCasing, 10, pumpUnit, 2));
            size = 3;
            health = 700;
            liquidCapacity = 50f;
            itemCapacity = 10;
            //one recipe: it runs without being picked
            autoSelect = true;
            recipe(1, 60f, ItemStack.empty, with(sulfur, 1, petroleumCoke, 1)).liquidsIn(Liquids.oil, 12f / 60f)
                .liquidsOut(naphtha, 6f / 60f, methane, 4f / 60f, diesel, 3f / 60f, hydrogenSulfide, 3f / 60f).sides(1, 3, 0, 2).vented(hydrogenSulfide);
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(Liquids.oil, 4f),
                new DrawBubbles(Color.valueOf("8a8a8a")){{ amount = 10; radius = 1.6f; spread = 4f; timeScl = 40f; }},
                new DrawDefault(), new DrawRecipeOutputs());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return WaterTreatmentPlant.waterTreatmentPlant;
    }

    @Override
    public Content menuAfter(){
        return Blocks.plastaniumCompressor;
    }
}
