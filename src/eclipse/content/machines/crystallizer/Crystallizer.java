package eclipse.content.machines.crystallizer;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.lithiumextractor.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.biology.Biology.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.lithium.Lithium.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.water.Water.*;
import static eclipse.content.materials.beryllium.Beryllium.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.molybdenum.Molybdenum.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static mindustry.type.ItemStack.*;

public class Crystallizer extends Machine{
    public static Block crystallizer;

    public Crystallizer(){
        name = "Crystallizer";
        description = "Cools solutions with chilled water until crystals drop out: iron(III) chloride from spent pickle liquor, ammonium sulfate fertilizer from spent sulfuric acid, lithium from brine, and the crystals and oxides of ore refining.";
        kind = Kind.cryo;
        chemistry = true;
        wiki = """
            Turns liquids back into solids. Most recipes are cooled with chilled water from a Cooling Tower. Tap it to pick:
            - [accent]Iron(III) chloride[]: spent pickle liquor oxidized with chlorine and crystallized (tier III). For the Blast Furnace (back into hydrochloric acid) or for etching circuit boards.
            - [accent]Fertilizer[]: spent sulfuric acid neutralized with ammonia into ammonium sulfate (tier II). A good home for spent acid when you don't regenerate it.
            - [accent]Lithium[]: brine with soda ash, the Lithium Extractor's chemistry twice as fast (tier II).
            - [accent]Ore refining[] (tier III): lead chloride out of cooled lead chloride solution (the brine goes back to the leach), titanium dioxide out of titanyl sulfate solution with steam, beryllium hydroxide out of beryllium sulfate solution with ammonia, and tungsten and molybdenum trioxide out of their sodium solutions with hydrochloric acid (the sodium leaves as brine, for the Electrolyzer).

            Only the named crystals come out: anything else dissolved in the solution stays in it.
            """;
    }

    @Override
    public Block create(){
        return crystallizer = new RecipeCrafter("crystallizer"){{
            requirements(Category.crafting, with(Items.titanium, 40, Items.metaglass, 40, Items.lead, 30, pressureCasing, 4, pumpUnit, 1));
            size = 2;
            health = 320;
            liquidCapacity = 30f;
            recipe(3, 60f, ItemStack.empty, with(ferricChloride, 2)).liquidsIn(spentPickleLiquor, 6f / 60f, chlorine, 3f / 60f, chilledWater, 3f / 60f);
            recipe(2, 60f, ItemStack.empty, with(fertilizer, 2)).liquidsIn(spentSulfuricAcid, 6f / 60f, ammonia, 12f / 60f, chilledWater, 3f / 60f);
            recipe(2, 30f, with(sodaAsh, 1), with(lithium, 1)).liquidsIn(brine, 6f / 30f, chilledWater, 3f / 30f);
            //refining: lead chloride drops out of cooled brine; titanyl sulfate hydrolyses; ammonia precipitates beryllium hydroxide
            recipe(3, 60f, ItemStack.empty, with(leadChloride, 8)).liquidsIn(leadChlorideSolution, 24f / 60f, chilledWater, 6f / 60f).liquidsOut(brine, 24f / 60f);
            recipe(3, 60f, ItemStack.empty, with(titaniumDioxide, 5)).liquidsIn(titanylSulfateSolution, 15f / 60f, steam, 6f / 60f).liquidsOut(spentSulfuricAcid, 15f / 60f);
            recipe(3, 60f, ItemStack.empty, with(berylliumHydroxide, 5, fertilizer, 5)).liquidsIn(berylliumSulfateSolution, 15f / 60f, ammonia, 30f / 60f);
            //the brine goes back to the Electrolyzer for sodium hydroxide and chlorine
            recipe(3, 60f, ItemStack.empty, with(tungstenTrioxide, 8)).liquidsIn(sodiumTungstateSolution, 24f / 60f, hydrochloricAcid, 48f / 60f).liquidsOut(brine, 48f / 60f);
            recipe(3, 60f, ItemStack.empty, with(molybdenumTrioxide, 8)).liquidsIn(sodiumMolybdateSolution, 24f / 60f, hydrochloricAcid, 48f / 60f).liquidsOut(brine, 48f / 60f);
            //one crop of crystals, scraped off: 60 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new Animations.DrawWork(60, 3f),
                new DrawFrames(){{ frames = 60; interval = 3f; sine = false; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return LithiumExtractor.lithiumExtractor;
    }

    @Override
    public Content menuAfter(){
        return LithiumExtractor.lithiumExtractor;
    }
}
