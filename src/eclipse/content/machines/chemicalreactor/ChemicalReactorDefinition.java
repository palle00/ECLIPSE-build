package eclipse.content.machines.chemicalreactor;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.electrolyzer.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.bromine.Bromine.*;
import static eclipse.content.materials.biochemistry.Biochemistry.*;
import static eclipse.content.materials.propellants.Propellants.*;
import static eclipse.content.materials.silicones.Silicones.*;
import static eclipse.content.materials.phosphorus.Phosphorus.*;
import static eclipse.content.materials.fluorine.Fluorine.*;
import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.catalysts.SpentCatalysts.*;
import static eclipse.content.materials.biology.Biology.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.ironoxide.IronOxide.*;
import static eclipse.content.materials.gold.Gold.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.magnesium.Magnesium.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class ChemicalReactorDefinition extends Machine{
    public static Block chemicalReactor;

    public ChemicalReactorDefinition(){
        name = "Chemical Reactor";
        description = "Small-batch chemistry. Select a reaction: hydrochloric acid (gives off heat), neutralizing acidic waste into brine (tier II), pyratite, aqua regia, ammonium nitrate, fertilizer, polymer catalyst, epoxy resin, blast compound (ANFO, with diesel), ammonium chloride, platinum salt, vinyl chloride, the two Claus stages for sulfur, renewing spent polymer catalyst with chlorine, gold from chloroauric acid with sulfur dioxide (tier III), or thermite from iron oxide and aluminium (tier II). Also cryolite, superphosphate and phosphoric acid from biomass, methyl chloride and silicone oil, sodium hypochlorite and hydrazine, bromine and drilling fluid, and fertilizer from gypsum, spent enzyme or chitin. Gas washing is done in the Absorption Tower.";
        kind = Kind.chemical;
        wiki = """
            The workhorse of small-batch chemistry. Tap it to pick a reaction: [accent]hydrochloric acid[] (hydrogen burned in chlorine; the reaction gives a little heat out of the front) and [accent]neutralizing[] acidic waste with sodium hydroxide into brine (salt water, back to chlor-alkali) (tier II); [accent]pyratite[] (magnesium and ammonium nitrate); [accent]aqua regia[] (3 hydrochloric : 1 nitric acid), [accent]ammonium nitrate[] (ammonia + nitric acid), [accent]fertilizer[] (ammonia + sulfuric acid, or granulated urea: 3 per urea), the [accent]polymer catalyst[] (titanium chlorinated with chlorine), [accent]epoxy resin[] (propylene, chlorine and sodium hydroxide; wastewater out) [accent]blast compound[] (ANFO: ammonium nitrate + diesel), [accent]ammonium chloride[] (ammonia + hydrochloric acid) and [accent]ammonium hexachloroplatinate[] (chloroplatinic acid precipitated with ammonium chloride; hydrochloric acid out) (tier III).

            [accent]Gold[] (tier III): chloroauric acid reduced with sulfur dioxide; the hydrochloric and sulfuric acid left over leave mixed, as acidic waste.

            [accent]Claus process[] (tier III): the thermal stage burns hydrogen sulfide with oxygen into sulfur dioxide and gives off heat out of the front; the catalytic stage reacts hydrogen sulfide with that sulfur dioxide over an alumina catalyst into sulfur. One reactor of each at the same speed balance exactly: a third of the hydrogen sulfide to the thermal stage.

            Soda ash, flue gas scrubbing and nitric acid from nitrogen dioxide moved to the [accent]Absorption Tower[] in ECLIPSE 1.2.

            !warn Acids need the right pipes|Ordinary conduits corrode. Use polymer or plated conduits for acids and chlorine, and give every waste product somewhere to go.

            [accent]Cryolite[] (alumina, hydrogen fluoride and sodium hydroxide; wastewater out) and [accent]fertilizer from gypsum[] (with ammonia and carbon dioxide) (tier III).

            [accent]Phosphorus chemistry[] (tier III): triple superphosphate (phosphate rock and phosphoric acid: 4 fertilizer), phosphoric acid from biomass ash with sulfuric acid (on any map), and pyratite from red phosphorus and coal.

            [accent]Methyl chloride[] (methanol and hydrochloric acid; water out of the right) and [accent]silicone oil[] from silicone (tier III; the oil tier II).

            [accent]Sodium hypochlorite[] (chlorine in sodium hydroxide) and [accent]hydrazine[] (sodium hypochlorite and ammonia), both with brine out of the right (tier III).

            [accent]Biochemistry[] (tier II): fertilizer from spent enzyme, or from chitin with sulfuric acid, and chitosan from chitin with sodium hydroxide.

            [accent]Bromine[] (chlorine through brine) and [accent]drilling fluid[] (bromine in brine) (tier II).
            """;
    }

    @Override
    public Block create(){
        return chemicalReactor = new RecipeCrafter("chemical-reactor"){{
            requirements(Category.crafting, with(Items.lead, 60, Items.titanium, 40, Items.metaglass, 40, Items.silicon, 30, pressureCasing, 5));
            size = 2;
            health = 320;
            itemCapacity = 10;
            liquidCapacity = 20f;
            recipe(2, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(Liquids.hydrogen, 3f / 60f, chlorine, 3f / 60f).liquidsOut(hydrochloricAcid, 6f / 60f).heatOut(0.6f);
            recipe(2, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(acidicWaste, 6f / 60f, sodiumHydroxide, 3f / 60f)
                .liquidsOut(brine, 8f / 60f).discharge();
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(hydrochloricAcid, 6f / 60f, nitricAcid, 2f / 60f).liquidsOut(aquaRegia, 8f / 60f);
            recipe(3, 60f, ItemStack.empty, with(ammoniumNitrate, 1)).liquidsIn(ammonia, 3f / 60f, nitricAcid, 3f / 60f);
            recipe(3, 60f, ItemStack.empty, with(fertilizer, 2)).liquidsIn(ammonia, 3f / 60f, sulfuricAcid, 3f / 60f);
            //triple superphosphate: Ca3(PO4)2 + 4H3PO4 -> 3Ca(H2PO4)2
            recipe(3, 60f, with(phosphateRock, 1), with(fertilizer, 4)).liquidsIn(phosphoricAcid, 6f / 60f).named(phosphateRock);
            //the phosphate in biomass ash, leached: phosphorus on any map
            recipe(3, 90f, with(biomass, 3), ItemStack.empty).liquidsIn(sulfuricAcid, 3f / 90f).liquidsOut(phosphoricAcid, 3f / 90f).named(biomass);
            recipe(3, 60f, with(phosphorus, 1, Items.coal, 1), with(Items.pyratite, 3)).named(phosphorus);
            //Cl2 + 2NaOH -> NaOCl + NaCl + H2O
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(chlorine, 3f / 60f, sodiumHydroxide, 6f / 60f).liquidsOut(sodiumHypochlorite, 3f / 60f, brine, 3f / 60f).sides(1, 3);
            //Olin Raschig: NaOCl + 2NH3 -> N2H4 + NaCl + H2O
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(sodiumHypochlorite, 3f / 60f, ammonia, 6f / 60f).liquidsOut(hydrazine, 3f / 60f, brine, 3f / 60f).sides(1, 3);
            //CH3OH + HCl -> CH3Cl + H2O
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(methanol, 3f / 60f, hydrochloricAcid, 3f / 60f).liquidsOut(methylChloride, 3f / 60f, Liquids.water, 3f / 60f).sides(1, 3);
            recipe(2, 60f, with(silicone, 1), ItemStack.empty).liquidsOut(siliconeOil, 6f / 60f);
            //protein hydrolysis: spent enzyme and chitin are nitrogen-rich
            recipe(2, 60f, with(spentEnzyme, 2), with(fertilizer, 1)).named(spentEnzyme);
            recipe(2, 60f, with(chitin, 2), with(fertilizer, 2)).liquidsIn(sulfuricAcid, 2f / 60f).named(chitin);
            //deacetylation in hot sodium hydroxide
            recipe(2, 60f, with(chitin, 2), with(chitosan, 1)).liquidsIn(sodiumHydroxide, 3f / 60f);
            //Cl2 + 2Br- -> Br2 + 2Cl-: the bromide is a trace in brine, so it takes a lot of brine
            recipe(2, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(brine, 6f / 60f, chlorine, 1f / 60f).liquidsOut(bromine, 1f / 60f);
            recipe(2, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(bromine, 2f / 60f, brine, 4f / 60f).liquidsOut(drillingFluid, 6f / 60f);
            //Merseburg: CaSO4 + 2NH3 + CO2 + H2O -> (NH4)2SO4 + CaCO3
            recipe(3, 60f, with(gypsum, 1), with(fertilizer, 2)).liquidsIn(ammonia, 6f / 60f, carbonDioxide, 3f / 60f).named(gypsum);
            //Al(OH)3 + 6HF + 3NaOH -> Na3AlF6 + 6H2O
            recipe(3, 60f, with(alumina, 1), with(cryolite, 2)).liquidsIn(hydrogenFluoride, 12f / 60f, sodiumHydroxide, 6f / 60f).liquidsOut(wastewater, 6f / 60f);
            recipe(2, 60f, with(urea, 1), with(fertilizer, 3)).named(urea);
            recipe(3, 120f, with(Items.titanium, 1), with(polymerCatalyst, 1)).liquidsIn(chlorine, 3f / 60f);
            recipe(3, 90f, ItemStack.empty, with(epoxyResin, 1)).liquidsIn(propylene, 3f / 60f, chlorine, 3f / 60f, sodiumHydroxide, 2f / 60f)
                .liquidsOut(wastewater, 2f / 60f);
            recipe(3, 60f, with(ammoniumNitrate, 2), with(Items.blastCompound, 2)).liquidsIn(diesel, 1f / 60f);
            recipe(3, 60f, with(magnesium, 1, ammoniumNitrate, 1), with(Items.pyratite, 2));
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(ethylene, 3f / 60f, hydrochloricAcid, 3f / 60f, oxygen, 1.5f / 60f)
                .liquidsOut(vinylChloride, 3f / 60f).heatOut(0.75f);
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(hydrogenSulfide, 6f / 60f, oxygen, 9f / 60f).liquidsOut(sulfurDioxide, 6f / 60f).heatOut(3f);
            recipe(3, 60f, ItemStack.empty, with(sulfur, 6)).liquidsIn(hydrogenSulfide, 12f / 60f, sulfurDioxide, 6f / 60f).catalyst(alumina, 40, spentAlumina);
            recipe(2, 60f, with(ironOxide, 1, aluminium, 2), with(thermite, 2));
            recipe(3, 60f, ItemStack.empty, with(gold, 2)).liquidsIn(chloroauricAcid, 6f / 60f, sulfurDioxide, 9f / 60f).liquidsOut(acidicWaste, 9f / 60f);
            recipe(3, 90f, with(spentPolymerCatalyst, 3), with(polymerCatalyst, 2)).liquidsIn(chlorine, 3f / 90f).named(spentPolymerCatalyst);
            //moved to the Absorption Tower in 1.2
            moved(sulfuricAcid, "eclipse-absorption-tower");
            moved(sodaAsh, "eclipse-absorption-tower");
            moved(nitricAcid, "eclipse-absorption-tower");
            recipe(3, 60f, ItemStack.empty, with(ammoniumChloride, 2)).liquidsIn(ammonia, 3f / 60f, hydrochloricAcid, 3f / 60f);
            recipe(3, 60f, with(ammoniumChloride, 1), with(ammoniumHexachloroplatinate, 1)).liquidsIn(chloroplatinicAcid, 4f / 60f)
                .liquidsOut(hydrochloricAcid, 2f / 60f);
            //Erekir-native: Erekir's own liquids feed the ECLIPSE chains
            recipe(2, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(Liquids.ozone, 2f / 60f).liquidsOut(oxygen, 3f / 60f);
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(Liquids.arkycite, 8f / 60f)
                .liquidsOut(naphtha, 4f / 60f, methane, 3f / 60f).sides(1, 3);
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(),
                new DrawBubbles(Color.white){{ amount = 10; radius = 1f; spread = 3f; timeScl = 30f; }}, new DrawDefault());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Electrolyzer.electrolyzer;
    }

    @Override
    public Content menuAfter(){
        return Electrolyzer.electrolyzer;
    }
}
