package eclipse.content.machines.mineralseparator;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.fluorine.Fluorine.*;
import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.chromium.Chromium.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.vanadium.Vanadium.*;
import static mindustry.type.ItemStack.*;

public class MineralSeparator extends Machine{
    public static Block mineralSeparator;

    public MineralSeparator(){
        name = "Mineral Separator";
        description = "Leaches molten slag with sulfuric acid and separates the vanadium, chromium and fluorite it carries, as real steel slag does. Works on any map with slag.";
        kind = Kind.chemical;
        chemistry = true;
        wiki = """
            Leaches molten slag with sulfuric acid and separates the vanadium and chromium steel slag really carries. Feed it slag from a vanilla melter or separator. Nickel, cobalt, molybdenum and tungsten come from ores, or from crushed and washed scrap.

            It also recovers [accent]fluorite[], the flux steel slag carries: fluorine chemistry on maps without fluorite veins.
            """;
    }

    @Override
    public Block create(){
        return mineralSeparator = new Separator("mineral-separator"){{
            requirements(Category.crafting, with(Items.copper, 60, Items.titanium, 50, Items.silicon, 40, Items.metaglass, 30, titaniumGear, 10, pressureCasing, 5));
            size = 2;
            health = 320;
            craftTime = 40f;
            itemCapacity = 20;
            liquidCapacity = 30f;
            results = with(vanadium, 3, chromium, 2, fluorite, 1);
            consumeLiquids(LiquidStack.with(Liquids.slag, 4f / 60f, sulfuricAcid, 2f / 60f));
            consumePower(1.1f);
            //two turns of the table: 60 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 60; interval = 3f; sine = false; }},
                new DrawGlowRegion(){{ color = Color.valueOf("ff9a4a"); }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.separator;
    }

    @Override
    public Content menuAfter(){
        return Blocks.separator;
    }
}
