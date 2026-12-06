package eclipse.content.machines.acidleachingvat;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.chemicalreactor.*;
import eclipse.content.machines.vacuumfreezer.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.fluorine.Fluorine.*;
import static eclipse.content.materials.phosphorus.Phosphorus.*;
import static eclipse.content.materials.rareearths.RareEarths.*;
import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.beryllium.Beryllium.*;
import static eclipse.content.materials.chromium.Chromium.*;
import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.molybdenum.Molybdenum.*;
import static eclipse.content.materials.nickel.Nickel.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static eclipse.content.materials.ironoxide.IronOxide.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.nuclear.Nuclear.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class AcidLeachingVat extends Machine{
    public static Block acidLeachingVat;

    public AcidLeachingVat(){
        name = "Acid Leaching Vat";
        description = "Leaches metal minerals into solutions for refining (2 metal per ore, tier III), or dissolves scrap in hydrochloric acid for titanium, copper and lead. Also phosphate rock into phosphoric acid; monazite also gives rare-earth solution.";
        kind = Kind.chemical;
        wiki = """
            The Chemical Leaching step of ore refining (tier III). Tap it to pick a mineral:
            - [accent]Chalcocite[]: sulfuric acid and oxygen into copper sulfate solution, for the Electrolyzer. Sulfur on the side.
            - [accent]Galena[]: chlorine in hot brine (steam) into lead chloride solution, for the Crystallizer. Sulfur on the side.
            - [accent]Ilmenite[]: sulfuric acid into titanyl sulfate solution, for the Crystallizer. The iron settles out as iron oxide.
            - [accent]Monazite[]: nitric acid into thorium nitrate solution, for the Solvent Extraction Unit, and rare-earth solution out of the right side (vented if nothing takes it), for neodymium.
            - [accent]Beryl[]: sulfuric acid into beryllium sulfate solution, for the Crystallizer. The silica stays behind as sand.
            - [accent]Pentlandite[] and [accent]cobaltite[]: sulfuric acid and oxygen into nickel and cobalt sulfate solution, for the Electrolyzer. Sulfur on the side.
            - [accent]Chromite[]: sulfuric acid into chromium sulfate solution, for the Electrolyzer. The iron settles out as iron oxide.
            - [accent]Wolframite[]: sodium hydroxide into sodium tungstate solution, for the Crystallizer. The iron settles out as iron oxide.
            - [accent]Molybdenite[]: sodium hydroxide and oxygen into sodium molybdate solution, for the Crystallizer. Sulfur on the side.

            [accent]Scrap[] (tier II) is its oldest job: dissolved in hydrochloric acid, it gives titanium, copper and lead. Scrap is mostly iron: it leaves dissolved, as spent pickle liquor, and must be removed. Spray-roast it in the Blast Furnace and most of the hydrochloric acid comes back, with iron oxide. A good use for scrap walls and sand-mining waste.

            [accent]Phosphate rock[] (tier III): sulfuric acid into phosphoric acid (left) and gypsum; the fluoride leaves as hydrogen fluoride out of the right, vented if nothing takes it.
            """;
    }

    @Override
    public Block create(){
        return acidLeachingVat = new RecipeCrafter("acid-leaching-vat"){{
            requirements(Category.crafting, with(Items.lead, 60, Items.titanium, 60, Items.silicon, 50, Items.metaglass, 50, pressureCasing, 10, titaniumGear, 5));
            size = 3;
            health = 600;
            itemCapacity = 20;
            liquidCapacity = 40f;
            wasChemicalReactor = true;
            //the old vat's only recipe stays first: vats in old saves keep making it
            recipe(2, 90f, with(Items.scrap, 3), with(Items.titanium, 1, Items.copper, 1, Items.lead, 1)).liquidsIn(hydrochloricAcid, 6f / 60f)
                .liquidsOut(spentPickleLiquor, 3f / 60f).named(Items.scrap);
            //chemical leaching of the metal minerals: 2 metal per ore (2.5 for titanium and beryllium) once the solution is refined
            recipe(3, 90f, with(chalcocite, 4), with(sulfur, 4)).liquidsIn(sulfuricAcid, 24f / 90f, oxygen, 12f / 90f)
                .liquidsOut(copperSulfateSolution, 24f / 90f).named(chalcocite);
            recipe(3, 90f, with(galena, 4), with(sulfur, 8)).liquidsIn(chlorine, 24f / 90f, brine, 24f / 90f, steam, 6f / 90f)
                .liquidsOut(leadChlorideSolution, 24f / 90f).named(galena);
            recipe(3, 90f, with(ilmenite, 4), with(ironOxide, 2)).liquidsIn(sulfuricAcid, 15f / 90f)
                .liquidsOut(titanylSulfateSolution, 15f / 90f).named(ilmenite);
            recipe(3, 90f, with(monazite, 4), ItemStack.empty).liquidsIn(nitricAcid, 24f / 90f)
                .liquidsOut(thoriumNitrateSolution, 6f / 90f, rareEarthSolution, 12f / 90f).sides(-1, 3).vented(rareEarthSolution).named(monazite);
            //apatite + sulfuric acid -> phosphoric acid + gypsum; its fluoride leaves as hydrogen fluoride
            recipe(3, 90f, with(phosphateRock, 2), with(gypsum, 3)).liquidsIn(sulfuricAcid, 15f / 90f)
                .liquidsOut(phosphoricAcid, 9f / 90f, hydrogenFluoride, 3f / 90f).sides(1, 3).vented(hydrogenFluoride).named(phosphateRock);
            recipe(3, 90f, with(beryl, 4), with(Items.sand, 2)).liquidsIn(sulfuricAcid, 15f / 90f)
                .liquidsOut(berylliumSulfateSolution, 15f / 90f).named(beryl);
            //NiS / CoS + H2SO4 + 1/2 O2 -> sulfate + S + H2O, as chalcocite
            recipe(3, 90f, with(pentlandite, 4), with(sulfur, 4)).liquidsIn(sulfuricAcid, 24f / 90f, oxygen, 12f / 90f)
                .liquidsOut(nickelSulfateSolution, 24f / 90f).named(pentlandite);
            recipe(3, 90f, with(cobaltite, 4), with(sulfur, 4)).liquidsIn(sulfuricAcid, 24f / 90f, oxygen, 12f / 90f)
                .liquidsOut(cobaltSulfateSolution, 24f / 90f).named(cobaltite);
            //Cr2(SO4)3 takes 1.5 sulfuric acid per chromium; the iron settles out as iron oxide
            recipe(3, 90f, with(chromite, 4), with(ironOxide, 2)).liquidsIn(sulfuricAcid, 36f / 90f)
                .liquidsOut(chromiumSulfateSolution, 24f / 90f).named(chromite);
            //FeWO4 + 2NaOH -> Na2WO4 + Fe(OH)2
            recipe(3, 90f, with(wolframite, 4), with(ironOxide, 2)).liquidsIn(sodiumHydroxide, 48f / 90f)
                .liquidsOut(sodiumTungstateSolution, 24f / 90f).named(wolframite);
            //MoS2 + 2NaOH + 1.5 O2 -> Na2MoO4 + 2S + H2O (simplified: the sulfur taken off as sulfur)
            recipe(3, 90f, with(molybdenite, 4), with(sulfur, 8)).liquidsIn(sodiumHydroxide, 48f / 90f, oxygen, 36f / 90f)
                .liquidsOut(sodiumMolybdateSolution, 24f / 90f).named(molybdenite);
            craftEffect = Fx.smeltsmoke;
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(hydrochloricAcid, 4f),
                new DrawBubbles(Color.valueOf("f4f7c8")){{ amount = 14; radius = 1.5f; spread = 4.5f; timeScl = 30f; }},
                new DrawDefault());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return ChemicalReactorDefinition.chemicalReactor;
    }

    @Override
    public Content menuAfter(){
        return VacuumFreezer.vacuumFreezer;
    }
}
