package eclipse.content.machines.solventextractionunit;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.reprocessingplant.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.rareearths.RareEarths.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.gold.Gold.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.preciousmetals.PreciousMetals.*;
import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.nuclear.Nuclear.*;
import static mindustry.type.ItemStack.*;

public class SolventExtractionUnit extends Machine{
    public static Block solventExtractionUnit;

    public SolventExtractionUnit(){
        name = "Solvent Extraction Unit";
        description = "Pulls one metal at a time out of a precious-metal solution with a solvent carried in diesel: gold first, then palladium. What is left leaves out of the left side, for the next unit.";
        kind = Kind.chemical;
        chemistry = true;
        wiki = """
            A mixer and a settler: the solvent takes up one metal, settles out, gives the metal up and goes round again. Each unit pulls [accent]one[] metal; build them in a row and each one's leftover solution (the raffinate, out of the left side) feeds the next.
            - [accent]Gold[]: from the precious-metal solution; the PGM solution leaves out of the left (tier III).
            - [accent]Palladium[]: from the PGM solution; chloroplatinic acid leaves out of the left, for the platinum chain (tier IV).
            - [accent]Rhodium[]: from the residue solution (the Electric Furnace's, from insoluble residue); the iridium-ruthenium solution leaves out of the left (tier IV).
            - [accent]Iridium and ruthenium[]: both from the iridium-ruthenium solution, the end of the cascade (tier IV).
            - [accent]Neodymium oxide[]: from the rare-earth solution of the monazite leach; the other rare earths leave as acidic waste (tier III).

            The solvent is diesel. It slowly breaks down under the acid: each craft uses a little (a twentieth of the solvent in the unit). For the gold step reformate works too, and breaks down half as fast.

            !tip Two units, three metals|12 units of precious-metal solution give 1 gold in the first unit, 1 palladium in the second, and 8 chloroplatinic acid (5 platinum) after them.
            """;
    }

    @Override
    public Block create(){
        return solventExtractionUnit = new RecipeCrafter("solvent-extraction-unit"){{
            requirements(Category.crafting, with(Items.titanium, 120, Items.metaglass, 80, polyethylene, 60, pressureCasing, 20, pumpUnit, 4, controlUnit, 4));
            size = 3;
            health = 700;
            liquidCapacity = 60f;
            recipe(3, 90f, ItemStack.empty, with(gold, 1)).liquidsIn(preciousMetalSolution, 12f / 90f, diesel, 0.3f / 90f)
                .liquidsOut(pgmSolution, 10f / 90f).sides(1);
            recipe(3, 90f, ItemStack.empty, with(gold, 1)).liquidsIn(preciousMetalSolution, 12f / 90f, reformate, 0.15f / 90f)
                .liquidsOut(pgmSolution, 10f / 90f).sides(1).named(reformate);
            recipe(4, 120f, ItemStack.empty, with(palladium, 1)).liquidsIn(pgmSolution, 10f / 120f, diesel, 0.3f / 120f)
                .liquidsOut(chloroplatinicAcid, 8f / 120f).sides(1);
            recipe(4, 120f, ItemStack.empty, with(rhodium, 1)).liquidsIn(residueSolution, 6f / 120f, diesel, 0.3f / 120f)
                .liquidsOut(iridiumRutheniumSolution, 4f / 120f).sides(1);
            recipe(4, 120f, ItemStack.empty, with(iridium, 1, ruthenium, 1)).liquidsIn(iridiumRutheniumSolution, 4f / 120f, diesel, 0.3f / 120f);
            //neodymium out of monazite's rare earths; lanthanum, cerium and the rest stay in the raffinate
            recipe(3, 120f, ItemStack.empty, with(neodymiumOxide, 2)).liquidsIn(rareEarthSolution, 12f / 120f, diesel, 0.3f / 120f).liquidsOut(acidicWaste, 6f / 120f);
            recipe(3, 120f, ItemStack.empty, with(thoriumNitrate, 2)).liquidsIn(thoriumNitrateSolution, 6f / 120f, diesel, 0.3f / 120f).liquidsOut(acidicWaste, 3f / 120f);
            //the beads of metal go once from tank to tank: 72 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new Animations.DrawWork(72, 3f),
                new DrawFrames(){{ frames = 72; interval = 3f; sine = false; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return ReprocessingPlant.reprocessingPlant;
    }

    @Override
    public Content menuAfter(){
        return ReprocessingPlant.reprocessingPlant;
    }
}
