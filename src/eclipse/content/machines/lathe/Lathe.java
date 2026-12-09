package eclipse.content.machines.lathe;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.extruder.*;
import eclipse.content.machines.metalpress.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class Lathe extends Machine{
    public static Block lathe;

    public Lathe(){
        name = "Lathe";
        description = "Turns titanium rods into small parts: bolts, screws (threaded bolts), rings and springs. Tier II power.";
        kind = Kind.grind;
        wiki = """
            Turns titanium rods into the small parts machines are bolted together from: bolts and screws (pressure casings, frames, precision components, control units), rings (bearing races, turbine flanges) and springs (smart logistics). Tier II power (120/s).
            """;
    }

    @Override
    public Block create(){
        return lathe = new RecipeCrafter("lathe"){{
            requirements(Category.crafting, with(Items.titanium, 40, Items.lead, 30, Items.graphite, 20, copperGear, 10));
            size = 2;
            //the chuck, rod and lead screw turn; the carriage slides along the bed under the rod
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 4; interval = 3f; sine = false; }},
                new Animations.DrawMove("-carriage"){{ slideX = 1f; period = 120f; }});
            health = 260;
            itemCapacity = 10;
            recipe(2, 30f, with(titaniumRod, 1), with(titaniumBolt, 2));
            recipe(2, 20f, with(titaniumBolt, 1), with(titaniumScrew, 1));
            recipe(2, 40f, with(titaniumRod, 1), with(titaniumRing, 1));
            recipe(2, 40f, with(titaniumRod, 1), with(titaniumSpring, 2));
            recipe(2, 60f, with(Items.beryllium, 1, Items.copper, 2), with(industrialBearing, 2)); //Erekir-native
            craftEffect = Fx.pulverizeSmall;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Extruder.extruder;
    }

    @Override
    public Content menuAfter(){
        return MetalPress.metalPress;
    }
}
