package eclipse.content.machines.flotationcell;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.orecrusher.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.chromium.Chromium.*;
import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.molybdenum.Molybdenum.*;
import static eclipse.content.materials.nickel.Nickel.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static eclipse.content.materials.beryllium.Beryllium.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.nuclear.Nuclear.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class FlotationCell extends Machine{
    public static Block flotationCell;

    public FlotationCell(){
        name = "Flotation Cell";
        description = "Grinds ore minerals in water and floats the valuable mineral off with the froth: 1.5 metal per ore, plus the byproducts real deposits carry. Tier II.";
        kind = Kind.grind;
        wiki = """
            Froth flotation, the way most real metal ore is concentrated: ore minerals ground in water, the valuable mineral floated off with the froth. 4 ore give 6 metal (1.5 per ore) and a byproduct: cobalt from pentlandite, nickel from cobaltite and cooperite (the platinum sulfide), molybdenum from wolframite, sulfur from molybdenite. Tier II power; needs water. Between the Ore Crusher (1 per ore) and leaching in the Electrolyzer (2 per ore).
            """;
    }

    @Override
    public Block create(){
        return flotationCell = new RecipeCrafter("flotation-cell"){{
            requirements(Category.crafting, with(Items.lead, 60, Items.titanium, 50, Items.metaglass, 30, pumpUnit, 2, rotor, 2));
            size = 2;
            health = 320;
            itemCapacity = 20;
            liquidCapacity = 30f;
            recipe(2, 90f, with(pentlandite, 4), with(nickel, 6, cobalt, 1)).liquidsIn(Liquids.water, 6f / 60f);
            recipe(2, 90f, with(chromite, 4), with(chromium, 6)).liquidsIn(Liquids.water, 6f / 60f);
            recipe(2, 90f, with(cobaltite, 4), with(cobalt, 6, nickel, 1)).liquidsIn(Liquids.water, 6f / 60f);
            recipe(2, 90f, with(wolframite, 4), with(tungsten, 6, molybdenum, 1)).liquidsIn(Liquids.water, 6f / 60f);
            recipe(2, 90f, with(molybdenite, 4), with(molybdenum, 6, sulfur, 1)).liquidsIn(Liquids.water, 6f / 60f);
            recipe(2, 90f, with(cooperite, 4), with(platinum, 6, nickel, 1)).liquidsIn(Liquids.water, 6f / 60f);
            //basic recovery of the vanilla metals' minerals: 1.25 metal per ore
            recipe(1, 120f, with(chalcocite, 4), with(Items.copper, 5)).liquidsIn(Liquids.water, 12f / 120f).liquidsOut(wastewater, 12f / 120f);
            recipe(1, 120f, with(galena, 4), with(Items.lead, 5)).liquidsIn(Liquids.water, 12f / 120f).liquidsOut(wastewater, 12f / 120f);
            recipe(1, 120f, with(ilmenite, 4), with(Items.titanium, 5)).liquidsIn(Liquids.water, 12f / 120f).liquidsOut(wastewater, 12f / 120f);
            recipe(1, 120f, with(monazite, 4), with(Items.thorium, 5)).liquidsIn(Liquids.water, 12f / 120f).liquidsOut(wastewater, 12f / 120f);
            recipe(1, 120f, with(beryl, 4), with(Items.beryllium, 5)).liquidsIn(Liquids.water, 12f / 120f).liquidsOut(wastewater, 12f / 120f);
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(Liquids.water, 3f),
                new DrawBubbles(Color.white){{ amount = 22; radius = 1.1f; spread = 3f; timeScl = 30f; }}, new DrawDefault());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return OreCrusher.oreCrusher;
    }

    @Override
    public Content menuAfter(){
        return OreCrusher.oreCrusher;
    }
}
