package eclipse.content.machines.electrolyzer;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.watertreatmentplant.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.fluorine.Fluorine.*;
import static eclipse.content.materials.rareearths.RareEarths.*;
import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.catalysts.SpentCatalysts.*;
import static eclipse.content.materials.chromium.Chromium.*;
import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.magnesium.Magnesium.*;
import static eclipse.content.materials.molybdenum.Molybdenum.*;
import static eclipse.content.materials.nickel.Nickel.*;
import static eclipse.content.materials.nuclear.Nuclear.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.preciousmetals.PreciousMetals.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class Electrolyzer extends Machine{
    public static Block electrolyzer;

    public Electrolyzer(){
        name = "Electrolyzer";
        description = "Splits with electricity. Water into hydrogen (left) and oxygen (right); brine into chlorine (left), hydrogen (right) and sodium hydroxide (front); long water electrolysis into heavy water (front); heavy water into deuterium (left) and oxygen (right); brine into liquid sodium (left) and chlorine (right); alumina into hot aluminium; magnesium from brine; copper, nickel, cobalt and chromium electrowon out of their sulfate solutions, and lead out of molten lead chloride (ore refining); isoferroplatinum leached in sulfuric acid; scrap in sulfuric acid into copper and lead, leaving spent sulfuric acid. Rotate it to aim the gas outputs. Also fluorine from hydrogen fluoride and neodymium from its oxide; cryolite speeds up its aluminium.";
        kind = Kind.electric;
        wiki = """
            Every electrolysis in one machine. Tap it to pick: [accent]water[] (purified water into hydrogen out of the left and oxygen out of the right, 2:1, tier II), [accent]chlor-alkali[] (brine into chlorine left, hydrogen right and sodium hydroxide out of the front, tier II), [accent]Hall-Heroult[] (alumina with petroleum coke anodes into hot aluminium, tier III) [accent]magnesium[] (from brine with hydrochloric acid, tier III), [accent]ore refining[] (copper, nickel, cobalt and chromium plated out of the sulfate solutions the Acid Leaching Vat and the Pressure Reactor make, most of the acid back out of the left, a little spent acid out of the right and oxygen out of the front; nickel brings cobalt and anode slime with gold, palladium and platinum in it, cobalt brings nickel; lead out of molten lead chloride, the chlorine back to the leach; tier III), [accent]isoferroplatinum[] leached in sulfuric acid (2 platinum per ore, tier III) or [accent]electrowinning[] (scrap dissolved in sulfuric acid plated out as copper and lead, tier II; the spent acid leaves as spent sulfuric acid). [accent]Heavy water[] (long electrolysis of purified water concentrates D2O: a trickle out of the front, hydrogen left, oxygen right, tier III), [accent]deuterium[] (heavy water into deuterium left and oxygen right, tier III) and [accent]sodium[] (brine into liquid sodium left and chlorine right, tier III) feed the fusion and breeder reactors. The output sides turn with the machine; arrows show them while you place it.

            !warn Electrodes wear out|Chlor-alkali eats its titanium anode (one titanium plate per 40 crafts) and electrowinning its lead anode (one lead plate per 40 crafts). Feed plates in with the rest, or those recipes stop.

            !warn Each liquid leaves from its own side|Recipes with several liquid outputs send each out of a fixed side, relative to the way the machine faces. Coloured arrows show them while you place it, and the Build examples tab shows every recipe with its pipes on the right sides.

            [accent]Fluorine[] (tier III): hydrogen fluoride split into fluorine (left) and hydrogen (right). [accent]Cryolite[] in the Electrolyzer makes its aluminium 1.5x as fast, one every 20 crafts.
            """;
    }

    @Override
    public Block create(){
        return electrolyzer = new RecipeCrafter("electrolyzer"){{
            requirements(Category.crafting, with(Items.copper, 80, Items.lead, 60, Items.metaglass, 40, Items.silicon, 50, copperGear, 15, copperWire, 20));
            size = 3;
            health = 600;
            itemCapacity = 20;
            liquidCapacity = 40f;
            recipe(2, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(purifiedWater, 12f / 60f)
                .liquidsOut(Liquids.hydrogen, 8f / 60f, oxygen, 4f / 60f).sides(1, 3);
            recipe(2, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(brine, 6f / 60f)
                .liquidsOut(chlorine, 3f / 60f, Liquids.hydrogen, 3f / 60f, sodiumHydroxide, 6f / 60f).sides(1, 3, 0).catalyst(titaniumPlate, 40);
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(purifiedWater, 24f / 60f)
                .liquidsOut(heavyWater, 0.6f / 60f, Liquids.hydrogen, 15f / 60f, oxygen, 7.5f / 60f).sides(0, 1, 3);
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(heavyWater, 6f / 60f)
                .liquidsOut(deuterium, 8f / 60f, oxygen, 4f / 60f).sides(1, 3);
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(brine, 6f / 60f)
                .liquidsOut(liquidSodium, 2f / 60f, chlorine, 3f / 60f).sides(1, 3);
            recipe(3, 90f, ItemStack.empty, with(magnesium, 1)).liquidsIn(brine, 6f / 60f, hydrochloricAcid, 2f / 60f)
                .liquidsOut(chlorine, 2f / 60f).vented();
            recipe(3, 60f, with(alumina, 2, petroleumCoke, 1), with(hotAluminium, 1)).liquidsOut(carbonDioxide, 1f / 60f).vented().filter(cryolite, 20, 1.5f);
            //2HF -> F2 + H2
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(hydrogenFluoride, 6f / 60f).liquidsOut(fluorine, 3f / 60f, Liquids.hydrogen, 3f / 60f).sides(1, 3);
            //molten-salt electrolysis on a carbon anode, as aluminium
            recipe(3, 90f, with(neodymiumOxide, 2, petroleumCoke, 1), with(neodymium, 2)).liquidsOut(carbonDioxide, 3f / 90f).vented();
            //NiSO4 / CoSO4 + H2O -> metal + H2SO4 + 1/2 O2, as copper. Ores used to be leached here in one step (until 1.2);
            //configurations naming those recipes find electrowinning, or are told the leach moved to the Acid Leaching Vat
            Recipe nickelWinning = recipe(3, 90f, ItemStack.empty, with(nickel, 8, cobalt, 2, anodeSlime, 1)).liquidsIn(nickelSulfateSolution, 24f / 90f)
                .liquidsOut(sulfuricAcid, 21f / 90f, spentSulfuricAcid, 3f / 90f, oxygen, 12f / 90f).sides(1, 3, 0);
            alias(anodeSlime, nickelWinning);
            recipe(3, 90f, ItemStack.empty, with(cobalt, 8, nickel, 2)).liquidsIn(cobaltSulfateSolution, 24f / 90f)
                .liquidsOut(sulfuricAcid, 21f / 90f, spentSulfuricAcid, 3f / 90f, oxygen, 12f / 90f).sides(1, 3, 0);
            //Cr2(SO4)3 + 3H2O -> 2Cr + 3H2SO4 + 1.5 O2
            recipe(3, 90f, ItemStack.empty, with(chromium, 8)).liquidsIn(chromiumSulfateSolution, 24f / 90f)
                .liquidsOut(sulfuricAcid, 33f / 90f, spentSulfuricAcid, 3f / 90f, oxygen, 18f / 90f).sides(1, 3, 0);
            moved(tungsten, "eclipse-acid-leaching-vat");
            moved(molybdenum, "eclipse-acid-leaching-vat");
            recipe(3, 120f, with(spentMolybdenumCatalyst, 4), with(molybdenum, 2)).liquidsIn(sulfuricAcid, 4f / 60f)
                .liquidsOut(spentSulfuricAcid, 2f / 60f).named(spentMolybdenumCatalyst);
            recipe(3, 120f, with(isoferroplatinum, 4), with(platinum, 8)).liquidsIn(sulfuricAcid, 4f / 60f).liquidsOut(spentSulfuricAcid, 2f / 60f);
            recipe(2, 60f, with(Items.scrap, 2), with(Items.copper, 2, Items.lead, 1)).liquidsIn(sulfuricAcid, 4f / 60f).liquidsOut(spentSulfuricAcid, 1f / 60f).catalyst(leadPlate, 40);
            //CuSO4 + H2O -> Cu + H2SO4 + O2: the acid goes back to the leach, less a bleed that carries the impurities out
            recipe(3, 90f, ItemStack.empty, with(Items.copper, 8, anodeSlime, 1)).liquidsIn(copperSulfateSolution, 24f / 90f)
                .liquidsOut(sulfuricAcid, 21f / 90f, spentSulfuricAcid, 3f / 90f, oxygen, 12f / 90f).sides(1, 3, 0).named(copperSulfateSolution);
            //molten PbCl2 -> Pb + Cl2: most of the chlorine goes back to the leach
            recipe(3, 90f, with(leadChloride, 8), with(Items.lead, 8)).liquidsOut(chlorine, 21f / 90f).named(leadChloride);
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(purifiedWater, 4f),
                new DrawBubbles(Color.white){{ amount = 24; radius = 1.4f; spread = 9f; timeScl = 30f; }}, new DrawDefault(),
                new DrawGlowRegion(){{ color = EclipsePal.electric; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return WaterTreatmentPlant.waterTreatmentPlant;
    }

    @Override
    public Content menuAfter(){
        return WaterTreatmentPlant.waterTreatmentPlant;
    }
}
