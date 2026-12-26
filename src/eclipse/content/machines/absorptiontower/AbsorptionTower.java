package eclipse.content.machines.absorptiontower;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.chemicalreactor.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class AbsorptionTower extends Machine{
    public static Block absorptionTower;

    public AbsorptionTower(){
        name = "Absorption Tower";
        description = "A packed column that washes gases into liquids: nitric acid from nitrogen dioxide, sulfuric acid from sulfur dioxide, sulfur dioxide out of flue gas, soda ash from carbon dioxide, and chlorine scrubbed into brine.";
        kind = Kind.chemical;
        chemistry = true;
        wiki = """
            Where gases go. Tap it to pick a recipe:
            - [accent]Nitric acid[]: nitrogen dioxide (from the Pressure Reactor's Ostwald recipe or the Platinum Refinery) with oxygen and water.
            - [accent]Sulfuric acid[]: sulfur dioxide with oxygen and water, the contact process. It gives off a little heat.
            - [accent]Flue gas scrubbing[]: sodium sulfite in the tower takes the sulfur dioxide out of flue gas and gives it back pure, out of the left; a little sodium hydroxide makes up what is lost with the wastewater, out of the right. The rest of the flue gas leaves clean.
            - [accent]Soda ash[]: carbon dioxide with sodium hydroxide.
            - [accent]Chlorine scrubbing[]: chlorine with sodium hydroxide, through a nickel bed that breaks the bleach down: brine out of the left, oxygen out of the right. The safe way to get rid of chlorine, and the brine goes back to chlor-alkali.
            - [accent]NO2 scrubbing[]: nitrogen dioxide reduced with urea into plain nitrogen (tier III), when you need the nitrogen dioxide gone rather than turned into acid.

            !tip Put one on every vent|A machine venting a toxic gas shows puffs and says so in its status. Pipe the gas here instead.
            """;
    }

    @Override
    public Block create(){
        return absorptionTower = new RecipeCrafter("absorption-tower"){{
            requirements(Category.crafting, with(Items.titanium, 50, Items.metaglass, 40, Items.lead, 40, pressureCasing, 5, pumpUnit, 1));
            size = 2;
            health = 320;
            liquidCapacity = 30f;
            recipe(2, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(nitrogenDioxide, 4f / 60f, oxygen, 1f / 60f, Liquids.water, 2f / 60f)
                .liquidsOut(nitricAcid, 4f / 60f);
            recipe(2, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(sulfurDioxide, 6f / 60f, oxygen, 3f / 60f, Liquids.water, 6f / 60f)
                .liquidsOut(sulfuricAcid, 6f / 60f).heatOut(0.6f);
            recipe(2, 120f, ItemStack.empty, ItemStack.empty).liquidsIn(flueGas, 24f / 120f, sodiumHydroxide, 1f / 120f)
                .liquidsOut(sulfurDioxide, 2f / 120f, wastewater, 2f / 120f).sides(1, 3);
            recipe(2, 60f, ItemStack.empty, with(sodaAsh, 1)).liquidsIn(sodiumHydroxide, 4f / 60f, carbonDioxide, 2f / 60f);
            recipe(2, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(chlorine, 3f / 60f, sodiumHydroxide, 6f / 60f)
                .liquidsOut(brine, 6f / 60f, oxygen, 1.5f / 60f).sides(1, 3);
            recipe(3, 60f, with(urea, 2), ItemStack.empty).liquidsIn(nitrogenDioxide, 9f / 60f).liquidsOut(Liquids.nitrogen, 10f / 60f);
            //the wash turns into the recipe's product from tray to tray: 40 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new Animations.DrawRecipeTint("-tint"), new DrawFrames(){{ frames = 40; interval = 3f; sine = false; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return ChemicalReactorDefinition.chemicalReactor;
    }

    @Override
    public Content menuAfter(){
        return ChemicalReactorDefinition.chemicalReactor;
    }
}
