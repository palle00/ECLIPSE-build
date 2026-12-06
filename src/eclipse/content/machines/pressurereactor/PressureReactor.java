package eclipse.content.machines.pressurereactor;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.airseparationunit.*;
import eclipse.content.machines.chemicalreactor.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.syngas.Syngas.*;
import static eclipse.content.materials.propellants.Propellants.*;
import static eclipse.content.materials.silicones.Silicones.*;
import static eclipse.content.materials.fluorine.Fluorine.*;
import static eclipse.content.materials.catalysts.SpentCatalysts.*;
import static eclipse.content.materials.ironoxide.IronOxide.*;
import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.molybdenum.Molybdenum.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.preciousmetals.PreciousMetals.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.water.Water.*;
import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.chromium.Chromium.*;
import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.gold.Gold.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.nickel.Nickel.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static mindustry.type.ItemStack.*;

public class PressureReactor extends Machine{
    public static Block pressureReactor;

    public PressureReactor(){
        name = "Pressure Reactor";
        description = "Catalytic and high-pressure synthesis: ammonia and methanol (pressurized first), olefins (propylene left, wastewater right), nitrogen dioxide for nitric acid (platinum catalyst, gives off heat), acrylonitrile (molybdenum catalyst), polyethylene, PVC and synthetic rubber (polymer catalyst). Also PTFE, silicone, hydrogen peroxide and methanol from syngas. Catalysts wear out slowly. Tier III power; at tier IV, pressure leaching gets 3 metal per ore out of every metal mineral.";
        kind = Kind.chemical;
        wiki = """
            The big synthesis vessel. Tap it to pick: [accent]ammonia[] (Haber-Bosch: nitrogen + 3 hydrogen, needs 80% pressure; iron oxide in the reactor, the real catalyst, makes it 1.5x as fast; over ruthenium it runs at only 50% pressure), [accent]methanol[] (carbon dioxide + 3 hydrogen, 60% pressure), [accent]urea[] (2 ammonia + carbon dioxide, 70% pressure), [accent]olefins[] (methanol into propylene out of the left and wastewater out of the right), [accent]nitrogen dioxide[] (Ostwald: ammonia burnt with oxygen over platinum gauze, a little heat out of the front; one platinum lasts 60 crafts; rhodium in the reactor makes it 1.5x as fast. The Absorption Tower turns it into nitric acid), [accent]acrylonitrile[] (propylene, ammonia and oxygen over a molybdenum catalyst; 30 crafts each), [accent]hydrotreating[] (naphtha with hydrogen over molybdenum: the sulfur leaves as hydrogen sulfide out of the right, cleaner naphtha out of the left; palladium in the reactor makes it 1.5x as fast), [accent]reforming[] (naphtha over platinum into reformate, left, and hydrogen, right; plain naphtha's sulfur poisons the platinum, so hydrotreat it first), [accent]polyethylene[], [accent]PVC[] (from vinyl chloride) and [accent]synthetic rubber[] (over the polymer catalyst; 12 crafts each). Pressure builds up with power and leaks away while the reactor is idle. All tier III.

            [accent]Advanced Refining[] (tier IV, 80% pressure): pressure leaching gets 3 metal per mined ore out of every metal mineral. The base-metal minerals leave as the same solutions the Acid Leaching Vat makes, half as much again, and go on to the same refining step (the Electrolyzer for copper, nickel, cobalt and chromium; the Crystallizer for lead, tungsten and molybdenum); bauxite gives alumina; the platinum ores and gold-bearing quartz give the acids the precious-metal chain refines. The most metal per ore there is, for the most power.

            !tip Spent catalysts|A worn-out catalyst stays in the reactor as a spent catalyst (up to its item capacity; more is thrown away). Take it out with an unloader and regenerate it in the Blast Furnace, or recycle it.

            [accent]PTFE[] (tier III, 60% pressure): ethylene fluorinated with fluorine; the hydrogen leaves as hydrogen fluoride, for the Electrolyzer to split again.

            [accent]Silicone[] (tier III, 50% pressure): silicon and methyl chloride over copper (one copper lasts 40 crafts), hydrolysed with water; the hydrochloric acid comes back.

            [accent]Hydrogen peroxide[] (tier III): hydrogen and oxygen over palladium (one lasts 60 crafts), a propellant for the Orbital Weapons Platform.
            """;
    }

    @Override
    public Block create(){
        return pressureReactor = new RecipeCrafter("pressure-reactor"){{
            requirements(Category.crafting, with(Items.lead, 80, titaniumPlate, 40, Items.silicon, 60, Items.metaglass, 40, pressureCasing, 15, piston, 4));
            size = 3;
            health = 700;
            itemCapacity = 20;
            liquidCapacity = 40f;
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(Liquids.nitrogen, 3f / 60f, Liquids.hydrogen, 9f / 60f)
                .liquidsOut(ammonia, 6f / 60f).pressure(0.8f).filter(ironOxide, 30, 1.5f);
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(Liquids.nitrogen, 3f / 60f, Liquids.hydrogen, 9f / 60f)
                .liquidsOut(ammonia, 6f / 60f).pressure(0.5f).catalyst(ruthenium, 60).named(ruthenium);
            recipe(3, 60f, ItemStack.empty, with(urea, 1)).liquidsIn(ammonia, 6f / 60f, carbonDioxide, 3f / 60f).pressure(0.7f);
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(carbonDioxide, 3f / 60f, Liquids.hydrogen, 9f / 60f)
                .liquidsOut(methanol, 4f / 60f, wastewater, 2f / 60f).sides(1, 3).pressure(0.6f);
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(methanol, 8f / 60f)
                .liquidsOut(propylene, 4f / 60f, wastewater, 3f / 60f).sides(1, 3);
            //nitric acid itself is finished in the Absorption Tower since 1.2; older configurations name this recipe by nitric acid
            alias(nitricAcid, recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(ammonia, 4f / 60f, oxygen, 7f / 60f)
                .liquidsOut(nitrogenDioxide, 4f / 60f).catalyst(platinum, 60, spentPlatinum).heatOut(1.25f).filter(rhodium, 60, 1.5f));
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(propylene, 3f / 60f, ammonia, 3f / 60f, oxygen, 4f / 60f)
                .liquidsOut(acrylonitrile, 4f / 60f).catalyst(molybdenum, 30, spentMolybdenumCatalyst);
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(naphtha, 6f / 60f, Liquids.hydrogen, 3f / 60f)
                .liquidsOut(hydrotreatedNaphtha, 6f / 60f, hydrogenSulfide, 1f / 60f).sides(1, 3).catalyst(molybdenum, 30, spentMolybdenumCatalyst)
                .filter(palladium, 60, 1.5f);
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(hydrotreatedNaphtha, 6f / 60f)
                .liquidsOut(reformate, 4f / 60f, Liquids.hydrogen, 6f / 60f).sides(1, 3).catalyst(platinum, 60, spentPlatinum);
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(naphtha, 6f / 60f)
                .liquidsOut(reformate, 4f / 60f, Liquids.hydrogen, 6f / 60f).sides(1, 3).catalyst(platinum, 30, spentPlatinum).poisoned(naphtha).named(naphtha);
            recipe(3, 60f, ItemStack.empty, with(polyethylene, 1)).liquidsIn(ethylene, 5f / 60f).catalyst(polymerCatalyst, 12, spentPolymerCatalyst);
            recipe(3, 60f, ItemStack.empty, with(pvc, 2)).liquidsIn(vinylChloride, 6f / 60f).catalyst(polymerCatalyst, 12, spentPolymerCatalyst);
            //CO + 2H2 -> CH3OH, from the Plasma Torch's syngas
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(syngas, 9f / 60f).liquidsOut(methanol, 3f / 60f).pressure(0.6f).named(syngas);
            //H2 + O2 -> H2O2 over palladium (the anthraquinone process, in one step)
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(Liquids.hydrogen, 3f / 60f, oxygen, 3f / 60f).liquidsOut(hydrogenPeroxide, 3f / 60f).catalyst(palladium, 60);
            //the direct process: Si + 2CH3Cl -> (CH3)2SiCl2 over copper, hydrolysed into silicone and hydrochloric acid in the same vessel
            recipe(3, 60f, with(Items.silicon, 1), with(silicone, 1)).liquidsIn(methylChloride, 6f / 60f, Liquids.water, 3f / 60f)
                .liquidsOut(hydrochloricAcid, 6f / 60f).catalyst(Items.copper, 40).pressure(0.5f);
            //C2H4 + 4F2 -> C2F4 + 4HF, polymerized in the same vessel; the hydrogen fluoride goes back to the Electrolyzer
            recipe(3, 60f, ItemStack.empty, with(ptfe, 1)).liquidsIn(ethylene, 3f / 60f, fluorine, 12f / 60f).liquidsOut(hydrogenFluoride, 12f / 60f).pressure(0.6f);
            recipe(3, 60f, with(sulfur, 1), with(syntheticRubber, 2)).liquidsIn(ethylene, 3f / 60f, propylene, 3f / 60f).catalyst(polymerCatalyst, 12, spentPolymerCatalyst);
            //advanced refining: pressure leaching gets 3 metal per ore out of every metal mineral
            recipe(4, 90f, with(chalcocite, 4), with(sulfur, 6)).liquidsIn(sulfuricAcid, 36f / 90f, oxygen, 18f / 90f)
                .liquidsOut(copperSulfateSolution, 36f / 90f).pressure(0.8f).named(chalcocite).milestone("refinery");
            recipe(4, 45f, with(galena, 2), with(sulfur, 6)).liquidsIn(chlorine, 18f / 45f, brine, 18f / 45f, steam, 3f / 45f)
                .liquidsOut(leadChlorideSolution, 18f / 45f).pressure(0.8f).named(galena).milestone("refinery");
            //the same leaches as the Acid Leaching Vat's, dissolving half as much again: the solutions go on to the same refining steps
            recipe(4, 90f, with(pentlandite, 4), with(sulfur, 6)).liquidsIn(sulfuricAcid, 36f / 90f, oxygen, 18f / 90f)
                .liquidsOut(nickelSulfateSolution, 36f / 90f).pressure(0.8f).named(pentlandite).milestone("refinery");
            recipe(4, 90f, with(chromite, 4), with(ironOxide, 3)).liquidsIn(sulfuricAcid, 54f / 90f)
                .liquidsOut(chromiumSulfateSolution, 36f / 90f).pressure(0.8f).named(chromite).milestone("refinery");
            recipe(4, 90f, with(cobaltite, 4), with(sulfur, 6)).liquidsIn(sulfuricAcid, 36f / 90f, oxygen, 18f / 90f)
                .liquidsOut(cobaltSulfateSolution, 36f / 90f).pressure(0.8f).named(cobaltite).milestone("refinery");
            recipe(4, 90f, with(wolframite, 4), with(ironOxide, 3)).liquidsIn(sodiumHydroxide, 72f / 90f)
                .liquidsOut(sodiumTungstateSolution, 36f / 90f).pressure(0.8f).named(wolframite).milestone("refinery");
            recipe(4, 90f, with(molybdenite, 4), with(sulfur, 12)).liquidsIn(sodiumHydroxide, 72f / 90f, oxygen, 54f / 90f)
                .liquidsOut(sodiumMolybdateSolution, 36f / 90f).pressure(0.8f).named(molybdenite).milestone("refinery");
            recipe(4, 90f, with(bauxite, 3), with(alumina, 6, redMud, 1)).liquidsIn(sodiumHydroxide, 12f / 90f, steam, 6f / 90f)
                .pressure(0.8f).named(bauxite).milestone("refinery");
            recipe(4, 120f, with(nativePlatinum, 5), ItemStack.empty).liquidsIn(aquaRegia, 15f / 120f)
                .liquidsOut(chloroplatinicAcid, 24f / 120f, nitrogenDioxide, 6f / 120f).sides(1, 3).pressure(0.8f).named(nativePlatinum).milestone("refinery");
            recipe(4, 120f, with(isoferroplatinum, 5), with(ferricChloride, 2)).liquidsIn(aquaRegia, 18f / 120f)
                .liquidsOut(chloroplatinicAcid, 24f / 120f, nitrogenDioxide, 6f / 120f).sides(1, 3).pressure(0.8f).named(isoferroplatinum).milestone("refinery");
            recipe(4, 120f, with(cooperite, 5), ItemStack.empty).liquidsIn(aquaRegia, 18f / 120f)
                .liquidsOut(chloroplatinicAcid, 24f / 120f, nitrogenDioxide, 6f / 120f, sulfuricAcid, 3f / 120f).sides(1, 3, 0).pressure(0.8f).named(cooperite).milestone("refinery");
            recipe(4, 120f, with(goldBearingQuartz, 2), ItemStack.empty).liquidsIn(aquaRegia, 6f / 120f)
                .liquidsOut(chloroauricAcid, 9f / 120f, nitrogenDioxide, 3f / 120f).sides(1, 3).pressure(0.8f).named(goldBearingQuartz).milestone("refinery");
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(),
                new DrawBubbles(Color.white){{ amount = 5; radius = 0.8f; spread = 1.4f; timeScl = 30f; }}, new DrawDefault(),
                new Animations.DrawMove("-needle"){{ pivotX = 8f; pivotY = 8f; swing = 40f; period = 120f; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return AirSeparationUnit.airSeparationUnit;
    }

    @Override
    public Content menuAfter(){
        return ChemicalReactorDefinition.chemicalReactor;
    }
}
