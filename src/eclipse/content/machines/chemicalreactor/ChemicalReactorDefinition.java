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

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.biology.Biology.*;
import static eclipse.content.materials.glass.Glass.*;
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
        description = "Small-batch chemistry. Select a reaction: hydrochloric acid, neutralizing acidic waste into brine, soda ash, flue gas scrubbing, nitric acid from nitrogen dioxide (tier II), pyratite, aqua regia, ammonium nitrate, fertilizer, polymer catalyst, epoxy resin, blast compound (ANFO, with diesel), ammonium chloride or platinum salt (tier III).";
        kind = Kind.chemical;
        wiki = """
            The workhorse of small-batch chemistry. Tap it to pick a reaction: [accent]hydrochloric acid[] (hydrogen + chlorine) and [accent]neutralizing[] acidic waste with sodium hydroxide into brine (salt water, back to chlor-alkali), [accent]soda ash[] (sodium hydroxide carbonated with captured carbon dioxide), [accent]flue gas scrubbing[] (sodium hydroxide captures the sulfur dioxide, recovered as sulfuric acid out of the left, wastewater out of the right), [accent]nitric acid[] (the Platinum Refinery's nitrogen dioxide absorbed in water) (tier II); [accent]pyratite[] (magnesium and ammonium nitrate); [accent]aqua regia[] (3 hydrochloric : 1 nitric acid), [accent]ammonium nitrate[] (ammonia + nitric acid), [accent]fertilizer[] (ammonia + sulfuric acid), the [accent]polymer catalyst[] (titanium chlorinated with chlorine), [accent]epoxy resin[] (propylene, chlorine and sodium hydroxide; wastewater out) [accent]blast compound[] (ANFO: ammonium nitrate + diesel), [accent]ammonium chloride[] (ammonia + hydrochloric acid) and [accent]ammonium hexachloroplatinate[] (chloroplatinic acid precipitated with ammonium chloride; hydrochloric acid out) (tier III).

            !warn Acids need the right pipes|Ordinary conduits corrode. Use polymer or plated conduits for acids and chlorine, and give every waste product somewhere to go.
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
            recipe(2, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(Liquids.hydrogen, 3f / 60f, chlorine, 3f / 60f).liquidsOut(hydrochloricAcid, 6f / 60f);
            recipe(2, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(acidicWaste, 6f / 60f, sodiumHydroxide, 3f / 60f)
                .liquidsOut(brine, 8f / 60f);
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(hydrochloricAcid, 6f / 60f, nitricAcid, 2f / 60f).liquidsOut(aquaRegia, 8f / 60f);
            recipe(3, 60f, ItemStack.empty, with(ammoniumNitrate, 1)).liquidsIn(ammonia, 3f / 60f, nitricAcid, 3f / 60f);
            recipe(3, 60f, ItemStack.empty, with(fertilizer, 2)).liquidsIn(ammonia, 3f / 60f, sulfuricAcid, 3f / 60f);
            recipe(3, 120f, with(Items.titanium, 1), with(polymerCatalyst, 1)).liquidsIn(chlorine, 3f / 60f);
            recipe(3, 90f, ItemStack.empty, with(epoxyResin, 1)).liquidsIn(propylene, 3f / 60f, chlorine, 3f / 60f, sodiumHydroxide, 2f / 60f)
                .liquidsOut(wastewater, 2f / 60f);
            recipe(3, 60f, with(ammoniumNitrate, 2), with(Items.blastCompound, 2)).liquidsIn(diesel, 1f / 60f);
            recipe(3, 60f, with(magnesium, 1, ammoniumNitrate, 1), with(Items.pyratite, 2));
            recipe(2, 120f, ItemStack.empty, ItemStack.empty).liquidsIn(flueGas, 12f / 60f, sodiumHydroxide, 2f / 60f)
                .liquidsOut(sulfuricAcid, 1f / 60f, wastewater, 4f / 60f).sides(1, 3);
            recipe(2, 60f, ItemStack.empty, with(sodaAsh, 1)).liquidsIn(sodiumHydroxide, 4f / 60f, carbonDioxide, 2f / 60f);
            recipe(2, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(nitrogenDioxide, 3f / 60f, Liquids.water, 1f / 60f).liquidsOut(nitricAcid, 2f / 60f);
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
