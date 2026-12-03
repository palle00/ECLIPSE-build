package eclipse.content.machines.sulfuricacidplant;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.compositepress.*;
import eclipse.content.machines.distillationcolumn.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class SulfuricAcidPlant extends Machine{
    public static Block sulfuricAcidPlant;

    public SulfuricAcidPlant(){
        name = "Sulfuric Acid Plant";
        description = "Burns sulfur in oxygen: absorbed in water into sulfuric acid in one step, or as sulfur dioxide for the Absorption Tower and gold refining. Regenerates spent sulfuric acid. Gives off heat out of the front.";
        kind = Kind.chemical;
        wiki = """
            Tap it to pick a recipe:
            - [accent]Sulfuric acid[]: sulfur burned in oxygen and absorbed in purified water, in one step. The reaction gives off 1.75 heat out of the front: lead it through a Heat Exchanger to a machine that needs a little heat, or gather several plants' heat for an Industrial Boiler.
            - [accent]Sulfur dioxide[]: sulfur burned in oxygen, with no water. For the Absorption Tower (which makes the acid from it) and for reducing gold. Less heat, since the absorption step happens elsewhere.
            - [accent]Regeneration[]: spent sulfuric acid cracked in a methane flame back into sulfur dioxide, out of the left (tier III). The flame's flue gas leaves out of the right, or is vented. The sulfur dioxide becomes fresh acid in the Absorption Tower: recovered acid costs methane and power, but no sulfur.

            !tip Heat is lost if nothing takes it|The plant never stops for its heat, but heat nobody uses is wasted.
            """;
    }

    @Override
    public Block create(){
        return sulfuricAcidPlant = new RecipeCrafter("sulfuric-acid-plant"){{
            requirements(Category.crafting, with(leadPlate, 30, Items.titanium, 40, Items.metaglass, 50, Items.silicon, 30, pressureCasing, 10));
            size = 2;
            health = 320;
            liquidCapacity = 30f;
            itemCapacity = 10;
            wasHeatProducer = true;
            //the 1.1 plant's only recipe stays first: plants in old saves keep making it
            recipe(1, 60f, with(sulfur, 1), ItemStack.empty).liquidsIn(oxygen, 4f / 60f, purifiedWater, 4f / 60f)
                .liquidsOut(sulfuricAcid, 8f / 60f).heatOut(1.75f);
            recipe(1, 60f, with(sulfur, 1), ItemStack.empty).liquidsIn(oxygen, 3f / 60f).liquidsOut(sulfurDioxide, 3f / 60f).heatOut(0.9f);
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(spentSulfuricAcid, 6f / 60f, methane, 2f / 60f)
                .liquidsOut(sulfurDioxide, 6f / 60f, flueGas, 4f / 60f).sides(1, 3).vented(flueGas).named(spentSulfuricAcid);
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(sulfuricAcid, 3f),
                new DrawBubbles(Color.valueOf("fff4b0")){{ amount = 8; radius = 1f; spread = 2.4f; timeScl = 30f; }}, new DrawDefault(),
                new DrawGlowRegion("-flame"){{ color = EclipsePal.heatGlow; alpha = 0.9f; glowScale = 2f; glowIntensity = 0.5f; }}, new DrawHeatOutput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return DistillationColumn.distillationColumn;
    }

    @Override
    public Content menuAfter(){
        return CompositePress.compositePress;
    }
}
