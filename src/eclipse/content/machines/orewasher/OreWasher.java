package eclipse.content.machines.orewasher;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.flotationcell.*;
import eclipse.content.machines.orecrusher.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.rareearths.RareEarths.*;
import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.chromium.Chromium.*;
import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.gold.Gold.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.molybdenum.Molybdenum.*;
import static eclipse.content.materials.nickel.Nickel.*;
import static eclipse.content.materials.oreprocessing.OreProcessing.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.vanadium.Vanadium.*;
import static mindustry.type.ItemStack.*;

public class OreWasher extends Machine{
    public static Block oreWasher;

    public OreWasher(){
        name = "Ore Washer";
        description = "Washes crushed ore with water and separates the metals by density: nickel, chromium, cobalt, molybdenum, vanadium, tungsten, a little platinum, heavy concentrate (gold and the platinum metals) and, rarely, aetherite.";
        kind = Kind.grind;
        wiki = """
            Washes crushed ore with water and separates nickel, chromium, cobalt, molybdenum, vanadium, tungsten, some platinum, heavy concentrate (gold, palladium and platinum, for the Platinum Refinery: precious metals on any map) and rarely aetherite. Sort its mixed output with a Three-Way Sorter or Advanced Item Filter.
            """;
    }

    @Override
    public Block create(){
        return oreWasher = new Separator("ore-washer"){{
            requirements(Category.crafting, with(Items.lead, 60, Items.titanium, 40, Items.metaglass, 30, pressureCasing, 5, titaniumGear, 5));
            size = 2;
            health = 320;
            craftTime = 30f;
            itemCapacity = 20;
            liquidCapacity = 30f;
            results = with(nickel, 8, chromium, 6, cobalt, 6, molybdenum, 4, vanadium, 4, heavyConcentrate, 4, tungsten, 4, platinum, 2, neodymiumOxide, 2, aetherite, 1);
            consumeItem(crushedOre, 1);
            consumeLiquid(Liquids.water, 6f / 60f);
            consumePower(0.6f);
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(Liquids.water, 3f),
                new DrawBubbles(Color.white){{ amount = 10; radius = 0.9f; spread = 4f; timeScl = 30f; }}, new DrawDefault(),
                Animations.spin("-wheel", 3f, 0f, 2f));
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return OreCrusher.oreCrusher;
    }

    @Override
    public Content menuAfter(){
        return FlotationCell.flotationCell;
    }
}
