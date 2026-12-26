package eclipse.content.machines.flarestack;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.absorptiontower.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static mindustry.type.ItemStack.*;

public class FlareStack extends Machine{
    public static Block flareStack;

    public FlareStack(){
        name = "Flare Stack";
        description = "Burns whatever combustible gas reaches it: hydrogen, methane, ethylene, propylene or hydrogen sulfide. Makes nothing; its exhaust is vented (hydrogen sulfide burns to sulfur dioxide, which you can collect).";
        kind = Kind.combustion;
        chemistry = true;
        wiki = """
            The safety valve of a chemical plant: it burns the combustible gases you have no use for, so the machine making them never stops on a full output. It takes [accent]hydrogen[], [accent]methane[], [accent]ethylene[], [accent]propylene[] and [accent]hydrogen sulfide[], whichever arrives (12 per second), and vents the exhaust. Hydrogen sulfide burns into sulfur dioxide: pipe it to an Absorption Tower, or it leaks.

            It only burns what burns. Chlorine, nitrogen dioxide, sulfur dioxide and hydrogen chloride go to the Absorption Tower instead.

            !warn It's a waste|Every unit it burns could have been fuel or feedstock. A flare that is always lit means a gas has no proper home yet. Flaring also resets the zero-discharge milestone.
            """;
    }

    @Override
    public Block create(){
        return flareStack = new RecipeCrafter("flare-stack"){{
            requirements(Category.crafting, with(Items.lead, 20, Items.titanium, 15, Items.graphite, 10));
            size = 1;
            health = 150;
            liquidCapacity = 24f;
            autoSelect = true;
            recipe(1, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(Liquids.hydrogen, 12f / 60f).named(Liquids.hydrogen).discharge();
            recipe(1, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(methane, 12f / 60f).liquidsOut(flueGas, 12f / 60f).vented().named(methane).discharge();
            recipe(1, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(ethylene, 12f / 60f).liquidsOut(flueGas, 18f / 60f).vented().named(ethylene).discharge();
            recipe(1, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(propylene, 12f / 60f).liquidsOut(flueGas, 24f / 60f).vented().named(propylene).discharge();
            recipe(1, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(hydrogenSulfide, 12f / 60f).liquidsOut(sulfurDioxide, 12f / 60f).vented(sulfurDioxide).named(hydrogenSulfide).discharge();
            clipSize = 32f; //the flame reaches over the neighbours
            drawer = new DrawMulti(new DrawDefault(), new DrawGlowRegion(){{ color = EclipsePal.heatGlow; }},
                new Animations.DrawWarmFrames("-flame", 24, 3f){{ layer = Layer.blockOver; lightRadius = 40f; lightColor = EclipsePal.heatGlow; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return AbsorptionTower.absorptionTower;
    }

    @Override
    public Content menuAfter(){
        return AbsorptionTower.absorptionTower;
    }
}
