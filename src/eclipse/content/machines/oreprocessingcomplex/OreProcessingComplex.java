package eclipse.content.machines.oreprocessingcomplex;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.pressurereactor.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.chromium.Chromium.*;
import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.gold.Gold.*;
import static eclipse.content.materials.ironoxide.IronOxide.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.molybdenum.Molybdenum.*;
import static eclipse.content.materials.nickel.Nickel.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.preciousmetals.PreciousMetals.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class OreProcessingComplex extends Machine{
    public static Block oreProcessingComplex;

    public OreProcessingComplex(){
        name = "Ore Processing Complex";
        description = "A mineral's whole Advanced Refining line in one building: pressure leaching and the refining after it, 3 metal per ore. Half as fast as the separate line, for more power. Refines a mineral only once your team has refined it in the Pressure Reactor.";
        kind = Kind.chemical;
        chemistry = true;
        wiki = """
            Does in one building what Advanced Refining does in two or three: the Pressure Reactor's pressure leach, then the Electrolyzer, the Crystallizer and the Electric Furnace, or the Chemical Reactor and the Blast Furnace for the precious metals. It gets the same 3 metal per mined ore (1.5 gold per quartz) and the same byproducts.

            The acid, chlorine and brine the refining steps give back go straight back into the leach inside the complex, so only what the line really uses up comes in by pipe: a little sulfuric acid for copper, nickel, cobalt and chromium (spent acid leaves), chlorine, steam and chilled water for lead, sodium hydroxide, hydrochloric acid and hydrogen for tungsten and molybdenum (brine leaves), aqua regia and ammonium chloride for platinum (nitrogen dioxide and hydrochloric acid leave), aqua regia and sulfur dioxide for gold.

            It runs at half the separate line's speed and uses more power for each metal. Tier IV, 80% pressure.

            !warn Learn it first|The complex refines a mineral only after your team has refined that mineral in the Pressure Reactor once. Until then it says "Not learned".

            !tip What it saves|No solution pipes between machines and no acid loop to balance. Bauxite, titanium, beryllium and thorium keep their separate lines.
            """;
    }

    @Override
    public Block create(){
        return oreProcessingComplex = new RecipeCrafter("ore-processing-complex"){{
            requirements(Category.crafting, with(titaniumPlate, 120, Items.silicon, 150, Items.metaglass, 80, pressureCasing, 40, superalloyFrame, 20, controlUnit, 10));
            size = 4;
            health = 1600;
            itemCapacity = 30;
            liquidCapacity = 80f;
            //each recipe is a Pressure Reactor leach and the steps after it, at half the line's speed; the acid the refining returns stays inside
            recipe(4, 180f, with(chalcocite, 4), with(Items.copper, 12, sulfur, 6, anodeSlime, 1)).liquidsIn(sulfuricAcid, 4.5f / 180f)
                .liquidsOut(spentSulfuricAcid, 4.5f / 180f).pressure(0.8f).named(chalcocite).learned();
            recipe(4, 180f, with(galena, 4), with(Items.lead, 12, sulfur, 12)).liquidsIn(chlorine, 4.5f / 180f, steam, 6f / 180f, chilledWater, 9f / 180f)
                .pressure(0.8f).named(galena).learned();
            recipe(4, 180f, with(pentlandite, 4), with(nickel, 12, cobalt, 3, sulfur, 6, anodeSlime, 1)).liquidsIn(sulfuricAcid, 4.5f / 180f)
                .liquidsOut(spentSulfuricAcid, 4.5f / 180f).pressure(0.8f).named(pentlandite).learned();
            recipe(4, 180f, with(cobaltite, 4), with(cobalt, 12, nickel, 3, sulfur, 6)).liquidsIn(sulfuricAcid, 4.5f / 180f)
                .liquidsOut(spentSulfuricAcid, 4.5f / 180f).pressure(0.8f).named(cobaltite).learned();
            recipe(4, 180f, with(chromite, 4), with(chromium, 12, ironOxide, 3)).liquidsIn(sulfuricAcid, 4.5f / 180f)
                .liquidsOut(spentSulfuricAcid, 4.5f / 180f, oxygen, 27f / 180f).sides(1, 3).vented(oxygen).pressure(0.8f).named(chromite).learned();
            recipe(4, 180f, with(wolframite, 4), with(Items.tungsten, 12, ironOxide, 3)).liquidsIn(sodiumHydroxide, 72f / 180f, hydrochloricAcid, 72f / 180f, Liquids.hydrogen, 108f / 180f)
                .liquidsOut(brine, 72f / 180f, steam, 108f / 180f).sides(1, 3).vented(steam).pressure(0.8f).named(wolframite).learned();
            recipe(4, 180f, with(molybdenite, 4), with(molybdenum, 12, sulfur, 12)).liquidsIn(sodiumHydroxide, 72f / 180f, oxygen, 54f / 180f, hydrochloricAcid, 72f / 180f, Liquids.hydrogen, 108f / 180f)
                .liquidsOut(brine, 72f / 180f, steam, 108f / 180f).sides(1, 3).vented(steam).pressure(0.8f).named(molybdenite).learned();
            //the Chemical Reactor's ammonium chloride comes back from the Blast Furnace but for 3 per batch
            recipe(4, 240f, with(nativePlatinum, 5, ammoniumChloride, 3), with(platinum, 15)).liquidsIn(aquaRegia, 15f / 240f)
                .liquidsOut(nitrogenDioxide, 6f / 240f, hydrochloricAcid, 25.5f / 240f).sides(1, 3).pressure(0.8f).named(nativePlatinum).learned();
            recipe(4, 240f, with(isoferroplatinum, 5, ammoniumChloride, 3), with(platinum, 15, ferricChloride, 2)).liquidsIn(aquaRegia, 18f / 240f)
                .liquidsOut(nitrogenDioxide, 6f / 240f, hydrochloricAcid, 25.5f / 240f).sides(1, 3).pressure(0.8f).named(isoferroplatinum).learned();
            recipe(4, 240f, with(cooperite, 5, ammoniumChloride, 3), with(platinum, 15)).liquidsIn(aquaRegia, 18f / 240f)
                .liquidsOut(nitrogenDioxide, 6f / 240f, hydrochloricAcid, 25.5f / 240f, sulfuricAcid, 3f / 240f).sides(1, 3, 0).pressure(0.8f).named(cooperite).learned();
            recipe(4, 240f, with(goldBearingQuartz, 2), with(gold, 3)).liquidsIn(aquaRegia, 6f / 240f, sulfurDioxide, 13.5f / 240f)
                .liquidsOut(nitrogenDioxide, 3f / 240f, acidicWaste, 13.5f / 240f).sides(1, 3).pressure(0.8f).named(goldBearingQuartz).learned();
            //one plate grown and lifted out: 90 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new Animations.DrawWork(90, 3f){{ x = 1f; y = -7f; }},
                new DrawFrames(){{ frames = 90; interval = 3f; sine = false; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return PressureReactor.pressureReactor;
    }

    @Override
    public Content menuAfter(){
        return PressureReactor.pressureReactor;
    }
}
