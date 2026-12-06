package eclipse.content.machines.electricfurnace;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.blastfurnace.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.phosphorus.Phosphorus.*;
import static eclipse.content.materials.fluorine.Fluorine.*;
import static eclipse.content.materials.rareearths.RareEarths.*;
import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.ironoxide.IronOxide.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.nickel.Nickel.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.preciousmetals.PreciousMetals.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static eclipse.content.materials.beryllium.Beryllium.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.nuclear.Nuclear.*;
import static eclipse.content.materials.chromium.Chromium.*;
import static eclipse.content.materials.molybdenum.Molybdenum.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class ElectricFurnace extends Machine{
    public static Block electricFurnace;

    public ElectricFurnace(){
        name = "Electric Furnace";
        description = "Melts and sinters with electricity alone: AlNiCo magnets (induction), hot tungsten carbide (sintered with a cobalt binder), silicon (sand reduced with graphite in the arc; the CO2 is vented or piped off), graphite from petroleum coke, aluminium remelted from scrap, titanium out of red mud, hot surge superalloy (electric arc under argon), and ore refining: oxide minerals reduced with graphite (1.5 metal per ore), tungsten and molybdenum trioxide reduced with hydrogen. Also hydrogen fluoride from fluorite, red phosphorus, and neodymium magnets.";
        kind = Kind.electric;
        wiki = """
            The power-only furnace: the platinum metals' insoluble residue fused with sodium hydroxide into a residue solution (tier III), induction melting of aluminium, nickel and cobalt into AlNiCo magnets (tier III; with iron oxide reduced by graphite, real alnico's iron, 3 magnets instead of 2), sintering of tungsten and graphite in a cobalt binder into cemented tungsten carbide (tier III), silicon from sand and graphite in the arc, the real way (tier II; carbon dioxide out, vented when not piped), graphite from petroleum coke (tier III), secondary aluminium remelted from scrap (tier III; aluminium on any map), titanium smelted out of red mud (tier III), and the electric arc under argon that bonds surge alloy into superalloy (tier V, 7680 power/s). [accent]Ore refining[]: the oxide minerals (ilmenite, monazite, beryl, chromite, wolframite) reduced with graphite into their metal, 1.5 per ore (tier II); thorium nitrate calcined and reduced, and tungsten and molybdenum trioxide reduced with hydrogen (the water leaves as steam), the last steps of their leaching routes (tier III). Carbide and surge superalloy come out hot: a Vacuum Freezer cools them. Built with heating coils.

            !next What comes next|Its metals come out hot: cool them in a Vacuum Freezer before use.

            [accent]Hydrogen fluoride[] (tier II): fluorite roasted with sulfuric acid gives hydrogen fluoride and gypsum.

            [accent]Red phosphorus[] (tier III): phosphoric acid reduced with petroleum coke; flue gas is vented.
            """;
    }

    @Override
    public Block create(){
        //Its cost must not need anything it makes (no circular costs).
        return electricFurnace = new RecipeCrafter("electric-furnace"){{
            requirements(Category.crafting, with(Items.lead, 60, Items.titanium, 80, Items.silicon, 60, tungstenRod, 10, heatingCoil, 4, industrialBearing, 5));
            size = 3;
            health = 700;
            itemCapacity = 20;
            recipe(3, 60f, with(aluminium, 1, nickel, 1, cobalt, 1), with(alnicoMagnet, 2));
            //H3PO4 reduced by carbon: P + CO + water, both leaving as flue gas
            recipe(3, 60f, with(petroleumCoke, 2), with(phosphorus, 2)).liquidsIn(phosphoricAcid, 6f / 60f).liquidsOut(flueGas, 6f / 60f).vented();
            //CaF2 + H2SO4 -> CaSO4 + 2HF, roasted
            recipe(2, 60f, with(fluorite, 1), with(gypsum, 1)).liquidsIn(sulfuricAcid, 3f / 60f).liquidsOut(hydrogenFluoride, 6f / 60f);
            recipe(3, 90f, with(insolubleResidue, 2), ItemStack.empty).liquidsIn(sodiumHydroxide, 4f / 90f).liquidsOut(residueSolution, 6f / 90f);
            recipe(3, 60f, with(aluminium, 1, nickel, 1, cobalt, 1, ironOxide, 1, Items.graphite, 1), with(alnicoMagnet, 3)).named(ironOxide);
            //Nd2Fe14B, mostly iron: the oxide is reduced by the coke in the melt
            recipe(3, 60f, with(neodymium, 1, ironOxide, 2, petroleumCoke, 1), with(neodymiumMagnet, 2)).liquidsOut(carbonDioxide, 3f / 60f).vented();
            recipe(3, 120f, with(tungsten, 2, Items.graphite, 2, cobalt, 1), with(hotTungstenCarbide, 2));
            recipe(2, 60f, with(Items.sand, 2, Items.graphite, 1), with(hotSilicon, 2)).liquidsOut(carbonDioxide, 1f / 60f).vented();
            recipe(5, 120f, with(Items.surgeAlloy, 1, superalloy, 2), with(hotSurgeSuperalloy, 1)).liquidsIn(argon, 1f / 60f);
            recipe(3, 120f, with(petroleumCoke, 2), with(Items.graphite, 2));
            recipe(3, 90f, with(Items.scrap, 4), with(hotAluminium, 1)); //aluminium from scrap, on any map
            recipe(3, 120f, with(redMud, 4), with(hotTitanium, 1));
            //oxide minerals reduced with graphite: 1.5 metal per ore (a game-level step)
            recipe(2, 60f, with(ilmenite, 2, Items.graphite, 1), with(Items.titanium, 3, ironOxide, 1));
            recipe(2, 60f, with(monazite, 2, Items.graphite, 1), with(Items.thorium, 3));
            recipe(2, 60f, with(beryl, 2, Items.graphite, 1), with(Items.beryllium, 3, Items.sand, 1));
            recipe(2, 60f, with(chromite, 2, Items.graphite, 1), with(chromium, 3, ironOxide, 1));
            recipe(2, 60f, with(wolframite, 2, Items.graphite, 1), with(tungsten, 3, ironOxide, 1));
            //WO3 / MoO3 + 3H2 -> metal + 3H2O
            recipe(3, 60f, with(tungstenTrioxide, 2), with(tungsten, 2)).liquidsIn(Liquids.hydrogen, 18f / 60f).liquidsOut(steam, 18f / 60f).vented()
                .named(tungstenTrioxide);
            recipe(3, 60f, with(molybdenumTrioxide, 2), with(molybdenum, 2)).liquidsIn(Liquids.hydrogen, 18f / 60f).liquidsOut(steam, 18f / 60f).vented();
            //Th(NO3)4 -> ThO2 + 4NO2 + O2, then reduced: all the nitrate leaves as nitrogen dioxide for the Absorption Tower
            recipe(3, 60f, with(thoriumNitrate, 1, Items.graphite, 1), with(Items.thorium, 4)).liquidsOut(nitrogenDioxide, 12f / 60f, oxygen, 3f / 60f)
                .sides(1, 3).vented(nitrogenDioxide, oxygen).named(thoriumNitrate).milestone("refinery");
            craftEffect = Fx.smeltsmoke;
            drawer = new DrawMulti(new DrawDefault(), new DrawGlowRegion(){{ color = Color.valueOf("ff6a3d"); }},
                new DrawArcSmelt(){{ x = -1f; particles = 14; particleRad = 3.5f; particleLen = 2f; alpha = 0.6f; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return BlastFurnace.blastFurnace;
    }

    @Override
    public Content menuAfter(){
        return BlastFurnace.blastFurnace;
    }
}
