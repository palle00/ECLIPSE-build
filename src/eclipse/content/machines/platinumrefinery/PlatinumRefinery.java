package eclipse.content.machines.platinumrefinery;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.aluminarefinery.*;
import eclipse.content.machines.pressurereactor.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.catalysts.SpentCatalysts.*;
import static eclipse.content.materials.gold.Gold.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.preciousmetals.PreciousMetals.*;
import static mindustry.type.ItemStack.*;

public class PlatinumRefinery extends Machine{
    public static Block platinumRefinery;

    public PlatinumRefinery(){
        name = "Platinum Refinery";
        description = "Dissolves platinum and gold ores in aqua regia (into chloroplatinic and chloroauric acid), spent platinum catalyst, or trace platinum out of scrap. Gives off nitrogen dioxide.";
        kind = Kind.chemical;
        wiki = """
            The first step of platinum refining. Tap it to pick what to dissolve in aqua regia:
            - [accent]Native platinum[]: chloroplatinic acid out of the left, nitrogen dioxide out of the right.
            - [accent]Isoferroplatinum[]: the same, plus iron(III) chloride as an item.
            - [accent]Cooperite[]: the same, plus sulfuric acid out of the front.
            - [accent]Spent platinum[]: worn catalyst gauze, recycled: like an ore, 2.5 platinum per 4 spent through the chain.
            - [accent]Gold-bearing quartz[]: all its gold into chloroauric acid (left), nitrogen dioxide (right). The Chemical Reactor reduces the acid to gold with sulfur dioxide.
            - [accent]Chloroauric acid from heavy concentrate[]: a quick leach that takes only the gold; the platinum metals in it are lost.
            - [accent]Precious-metal solution[]: anode slime or heavy concentrate dissolved (gold, palladium and platinum), for the Solvent Extraction Unit. What aqua regia can't dissolve (rhodium, iridium, ruthenium) is left as insoluble residue.
            - [accent]Scrap[]: a little platinum directly, with acidic waste (tier II). Slow, but platinum anywhere.

            Precipitate the chloroplatinic acid with ammonium chloride in the Chemical Reactor, then heat the salt in the Blast Furnace: 2.5 platinum per ore. The Absorption Tower absorbs the nitrogen dioxide back into nitric acid.

            !warn Every output needs somewhere to go|A full output stops the refinery. Pipe the nitrogen dioxide (and the sulfuric acid) away, not only the chloroplatinic acid.
            """;
    }

    @Override
    public Block create(){
        return platinumRefinery = new RecipeCrafter("platinum-refinery"){{
            requirements(Category.crafting, with(polyethylene, 40, Items.titanium, 50, Items.silicon, 40, Items.metaglass, 30, pressureCasing, 15));
            size = 2;
            health = 320;
            itemCapacity = 20;
            liquidCapacity = 30f;
            wasChemicalReactor = true;
            //the 1.1 refinery's only recipe stays first: refineries in old saves keep making it
            recipe(2, 120f, with(Items.scrap, 4), with(platinum, 1)).liquidsIn(aquaRegia, 4f / 60f).liquidsOut(acidicWaste, 3f / 60f).named(Items.scrap);
            recipe(3, 120f, with(nativePlatinum, 2), ItemStack.empty).liquidsIn(aquaRegia, 4f / 60f)
                .liquidsOut(chloroplatinicAcid, 4f / 60f, nitrogenDioxide, 2f / 60f).sides(1, 3).named(nativePlatinum);
            recipe(3, 120f, with(isoferroplatinum, 2), with(ferricChloride, 1)).liquidsIn(aquaRegia, 5f / 60f)
                .liquidsOut(chloroplatinicAcid, 4f / 60f, nitrogenDioxide, 2f / 60f).sides(1, 3).named(isoferroplatinum);
            recipe(3, 120f, with(cooperite, 2), ItemStack.empty).liquidsIn(aquaRegia, 5f / 60f)
                .liquidsOut(chloroplatinicAcid, 4f / 60f, nitrogenDioxide, 2f / 60f, sulfuricAcid, 1f / 60f).sides(1, 3, 0).named(cooperite);
            recipe(3, 120f, with(goldBearingQuartz, 2), ItemStack.empty).liquidsIn(aquaRegia, 4f / 120f)
                .liquidsOut(chloroauricAcid, 6f / 120f, nitrogenDioxide, 2f / 120f).sides(1, 3).named(goldBearingQuartz);
            recipe(3, 120f, with(heavyConcentrate, 4), ItemStack.empty).liquidsIn(aquaRegia, 2f / 120f)
                .liquidsOut(chloroauricAcid, 3f / 120f, nitrogenDioxide, 1f / 120f).sides(1, 3);
            recipe(3, 120f, with(anodeSlime, 4), with(insolubleResidue, 1)).liquidsIn(aquaRegia, 6f / 120f)
                .liquidsOut(preciousMetalSolution, 12f / 120f, nitrogenDioxide, 3f / 120f).sides(1, 3).named(preciousMetalSolution);
            recipe(3, 120f, with(heavyConcentrate, 4), with(insolubleResidue, 1)).liquidsIn(aquaRegia, 6f / 120f)
                .liquidsOut(preciousMetalSolution, 12f / 120f, nitrogenDioxide, 3f / 120f).sides(1, 3).named(heavyConcentrate);
            recipe(3, 120f, with(spentPlatinum, 4), ItemStack.empty).liquidsIn(aquaRegia, 4f / 60f)
                .liquidsOut(chloroplatinicAcid, 4f / 60f, nitrogenDioxide, 2f / 60f).sides(1, 3).named(spentPlatinum);
            craftEffect = Fx.smeltsmoke;
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(aquaRegia, 3f),
                new DrawBubbles(Color.valueOf("ffe0b0")){{ amount = 10; radius = 1f; spread = 3.5f; timeScl = 30f; }}, new DrawDefault());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return PressureReactor.pressureReactor;
    }

    @Override
    public Content menuAfter(){
        return AluminaRefinery.aluminaRefinery;
    }
}
