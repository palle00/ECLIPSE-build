package eclipse.content.machines.gearpress;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.methanepyrolysisreactor.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class GearPress extends Machine{
    public static Block gearPress;

    public GearPress(){
        name = "Gear Press";
        description = "Presses metal into gears. Select the gear to make: copper gears (tier I power), titanium gears (tier II) or superalloy gears (tier III).";
        kind = Kind.press;
        wiki = """
            Presses every gear: tap it and pick the gear to make. Copper gears need tier I power (30/s), titanium gears tier II (120/s), superalloy gears tier III (480/s). One of the first ECLIPSE machines to build.
            """;
    }

    @Override
    public Block create(){
        return gearPress = new RecipeCrafter("gear-press"){{
            requirements(Category.crafting, with(Items.copper, 40, Items.lead, 25));
            size = 2;
            //the dies close on the blank and roll its teeth: 48 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new Animations.DrawWork(48, 3f),
                new DrawFrames(){{ frames = 48; interval = 3f; sine = false; }});
            health = 220;
            itemCapacity = 10;
            recipe(1, 30f, with(Items.copper, 2), with(copperGear, 1));
            recipe(2, 60f, with(Items.titanium, 3), with(titaniumGear, 2));
            recipe(3, 60f, with(superalloy, 3), with(superalloyGear, 2));
            craftEffect = Fx.pulverizeSmall;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.graphitePress;
    }

    @Override
    public Content menuAfter(){
        return MethanePyrolysisReactor.methanePyrolysisReactor;
    }
}
