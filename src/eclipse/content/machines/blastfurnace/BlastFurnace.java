package eclipse.content.machines.blastfurnace;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.industrialheater.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.biology.Biology.*;
import static eclipse.content.materials.catalysts.SpentCatalysts.*;
import static eclipse.content.materials.chromium.Chromium.*;
import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.ironoxide.IronOxide.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.magnesium.Magnesium.*;
import static eclipse.content.materials.molybdenum.Molybdenum.*;
import static eclipse.content.materials.nickel.Nickel.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.preciousmetals.PreciousMetals.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.water.Water.*;
import static eclipse.content.materials.beryllium.Beryllium.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.lead.Lead.*;
import static mindustry.type.ItemStack.*;

public class BlastFurnace extends Machine{
    public static Block blastFurnace;

    public BlastFurnace(){
        name = "Blast Furnace";
        description = "Melts and hot-forms with heat from adjacent heaters: hot superalloy, superalloy frames, Kroll titanium (with magnesium under argon), soda-lime glass (sand with soda ash), reinforced glass, platinum sponge from ammonium hexachloroplatinate, and hydrochloric acid with iron oxide roasted out of iron(III) chloride or spent pickle liquor, and sulfide ore minerals smelted into their metal (1.5 per ore). Each recipe stops below the heat it needs.";
        kind = Kind.furnace;
        wiki = """
            The heat-driven furnace. Point heaters at it (industrial, electric or geothermal, through heat exchangers or thermal storage). Hot superalloy from nickel, chromium and cobalt (8 heat, tier III power); superalloy frames hot-formed from superalloy plates, titanium rods and bolts (8 heat, tier III); soda-lime glass from sand with a soda ash flux (6 heat, tier II); reinforced glass from metaglass and titanium (5 heat, tier II); hot titanium by the Kroll process: sand chlorinated with coal, the titanium chloride reduced with magnesium under argon (10 heat, tier III); [accent]platinum sponge[]: ammonium hexachloroplatinate broken down into platinum, giving back ammonium chloride, with hydrochloric acid and nitrogen that vent if nothing takes them (8 heat, tier III); [accent]acid regeneration[]: iron(III) chloride from the Platinum Refinery roasted with water, and spent pickle liquor from the Acid Leaching Vat spray-roasted with oxygen, into hydrochloric acid and iron oxide (6 heat, tier III); [accent]catalyst regeneration[]: spent platinum, molybdenum catalyst or alumina burned clean with oxygen, 3 spent into 2 (6 heat, tier II), and spent polymer catalyst reduced back to titanium with magnesium under argon (10 heat, tier III); [accent]activated carbon[]: petroleum coke or biomass steamed until half the carbon burns away (6 heat, tier II). [accent]Ore refining[]: the sulfide minerals (chalcocite, galena, pentlandite, cobaltite, molybdenite) smelted in air into their metal, 1.5 per ore, giving off sulfur dioxide that vents unless the Absorption Tower takes it (2 heat, tier II); titanium dioxide reduced by the simplified Kroll step, and beryllium hydroxide reduced with magnesium (tier III). Below a recipe's heat the furnace stops. An [accent]iridium[] crucible in the furnace lowers every recipe's heat by 2 (one wears out every 100 heated crafts). Superalloy and glass come out hot: a Vacuum Freezer cools them.

            !warn Most common mistake: not enough heat|A heater only gives its full heat when its whole side touches the furnace. Two Electric Heaters on two sides give 4 + 4 = 8, exactly what superalloy needs.

            !next What comes next|Everything it makes comes out hot. Cool it in a Vacuum Freezer: one freezer keeps up with three furnaces making superalloy (the full line on the Build examples tab).
            """;
    }

    @Override
    public Block create(){
        //Its cost must not need superalloy frames or later components (no circular costs).
        return blastFurnace = new RecipeCrafter("blast-furnace"){{
            requirements(Category.crafting, with(Items.lead, 80, Items.titanium, 80, Items.silicon, 60, Items.graphite, 60, titaniumRod, 20, industrialBearing, 5));
            size = 3;
            health = 700;
            itemCapacity = 20;
            crucible = iridium;
            crucibleHeat = 2f;
            recipe(3, 90f, with(nickel, 2, chromium, 1, cobalt, 1), with(hotSuperalloy, 1)).heat(8f);
            recipe(3, 120f, with(superalloyPlate, 2, titaniumRod, 2, titaniumBolt, 2), with(superalloyFrame, 1)).heat(8f);
            recipe(2, 60f, with(Items.sand, 3, sodaAsh, 1), with(hotMetaglass, 3)).heat(6f);
            recipe(2, 60f, with(Items.metaglass, 2, Items.titanium, 1), with(hotReinforcedGlass, 1)).heat(5f);
            recipe(3, 60f, with(Items.sand, 4, Items.coal, 2, magnesium, 1), with(hotTitanium, 2)).liquidsIn(chlorine, 4f / 60f, argon, 1f / 60f).heat(10f);
            recipe(3, 90f, with(ammoniumHexachloroplatinate, 2), with(platinum, 5, ammoniumChloride, 1))
                .liquidsOut(hydrochloricAcid, 3f / 60f, Liquids.nitrogen, 1f / 60f).vented().heat(8f);
            recipe(3, 60f, with(ferricChloride, 2), with(ironOxide, 1)).liquidsIn(Liquids.water, 9f / 60f).liquidsOut(hydrochloricAcid, 15f / 60f).heat(6f).named(ferricChloride);
            recipe(2, 90f, with(petroleumCoke, 2), with(activatedCarbon, 1)).liquidsIn(steam, 6f / 90f).liquidsOut(flueGas, 6f / 90f).vented().heat(6f);
            recipe(2, 90f, with(biomass, 3), with(activatedCarbon, 1)).liquidsIn(steam, 6f / 90f).liquidsOut(flueGas, 6f / 90f).vented().heat(6f).named(biomass);
            //catalyst regeneration: burn off the deposits; a third is lost each time
            recipe(2, 90f, with(spentPlatinum, 3), with(platinum, 2)).liquidsIn(oxygen, 3f / 90f).liquidsOut(flueGas, 3f / 90f).vented().heat(6f).named(spentPlatinum);
            recipe(2, 90f, with(spentMolybdenumCatalyst, 3), with(molybdenum, 2)).liquidsIn(oxygen, 3f / 90f).liquidsOut(flueGas, 3f / 90f).vented().heat(6f).named(spentMolybdenumCatalyst);
            recipe(2, 90f, with(spentAlumina, 3), with(alumina, 2)).liquidsIn(oxygen, 3f / 90f).liquidsOut(flueGas, 3f / 90f).vented().heat(6f).named(spentAlumina);
            recipe(3, 60f, with(spentPolymerCatalyst, 3, magnesium, 4), with(hotTitanium, 2)).liquidsIn(argon, 1f / 60f).heat(10f).named(spentPolymerCatalyst);
            recipe(3, 60f, ItemStack.empty, with(ironOxide, 1)).liquidsIn(spentPickleLiquor, 6f / 60f, oxygen, 1.5f / 60f).liquidsOut(hydrochloricAcid, 10f / 60f).heat(6f).named(spentPickleLiquor);
            //smelting sulfide minerals in air: 1.5 metal per ore, the sulfur dioxide vented unless captured (oxides: Electric Furnace)
            recipe(2, 60f, with(chalcocite, 2), with(Items.copper, 3)).liquidsOut(sulfurDioxide, 6f / 60f).vented(sulfurDioxide).heat(2f);
            recipe(2, 60f, with(galena, 2), with(Items.lead, 3)).liquidsOut(sulfurDioxide, 6f / 60f).vented(sulfurDioxide).heat(2f);
            recipe(2, 60f, with(pentlandite, 2), with(nickel, 3)).liquidsOut(sulfurDioxide, 6f / 60f).vented(sulfurDioxide).heat(2f);
            recipe(2, 60f, with(cobaltite, 2), with(cobalt, 3)).liquidsOut(sulfurDioxide, 6f / 60f).vented(sulfurDioxide).heat(2f);
            //MoS2: two sulfurs per metal, so twice the sulfur dioxide
            recipe(2, 60f, with(molybdenite, 2), with(molybdenum, 3)).liquidsOut(sulfurDioxide, 12f / 60f).vented(sulfurDioxide).heat(2f);
            //simplified Kroll (the chlorination to titanium tetrachloride folded in), as the sand route above
            recipe(3, 60f, with(titaniumDioxide, 2, Items.coal, 2, magnesium, 2), with(hotTitanium, 4)).liquidsIn(chlorine, 8f / 60f, argon, 2f / 60f)
                .heat(10f).named(titaniumDioxide).milestone("refinery");
            recipe(3, 60f, with(berylliumHydroxide, 1, magnesium, 1), with(Items.beryllium, 2)).heat(6f).milestone("refinery");
            craftEffect = Fx.smeltsmoke;
            drawer = new DrawMulti(new DrawDefault(),
                new DrawParticles(){{ color = Color.valueOf("ffb060"); particles = 10; particleRad = 4f; particleSize = 1f; particleLife = 45f; alpha = 0.8f; }},
                new DrawGlowRegion(){{ color = Color.valueOf("ffb46b"); }}, new DrawHeatInput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return IndustrialHeater.industrialHeater;
    }

    @Override
    public Content menuAfter(){
        return Blocks.surgeSmelter;
    }
}
