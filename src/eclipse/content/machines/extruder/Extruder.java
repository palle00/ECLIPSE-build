package eclipse.content.machines.extruder;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.gearpress.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static mindustry.type.ItemStack.*;

public class Extruder extends Machine{
    public static Block extruder;

    public Extruder(){
        name = "Extruder";
        description = "Pushes metal through a die into rods and wire. Select what to make: copper wire (tier I power), titanium rods (tier II, graphite as lubricant), tungsten rods, aluminium wire or epoxy-enamelled magnet wire (tier III).";
        kind = Kind.press;
        wiki = """
            Pushes metal through a die into rods and wire: copper wire (tier I, 30 power/s), titanium rods with graphite lubricant (tier II, 120/s), tungsten rods with graphite, aluminium wire, and magnet wire (copper wire enamelled with epoxy, for motor windings) (tier III, 480/s). Tap it to pick what to make.
            """;
    }

    @Override
    public Block create(){
        //Its cost must not need copper wire, rods or later components (no circular costs).
        return extruder = new RecipeCrafter("extruder"){{
            requirements(Category.crafting, with(Items.copper, 60, Items.lead, 40, Items.graphite, 20, copperGear, 10));
            size = 2;
            //one billet pressed into wire: 60 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new Animations.DrawWork(60, 3f),
                new DrawFrames(){{ frames = 60; interval = 3f; sine = false; }});
            health = 260;
            itemCapacity = 10;
            recipe(1, 30f, with(Items.copper, 1), with(copperWire, 2));
            recipe(2, 60f, with(Items.titanium, 2, Items.graphite, 1), with(titaniumRod, 2));
            recipe(3, 60f, with(tungsten, 2, Items.graphite, 1), with(tungstenRod, 2));
            recipe(3, 30f, with(aluminium, 1), with(aluminiumWire, 2));
            recipe(3, 40f, with(copperWire, 2, epoxyResin, 1), with(magnetWire, 2));
            recipe(3, 40f, with(copperWire, 2, Items.oxide, 1), with(insulatedCable, 2)).erekir();
            craftEffect = Fx.pulverizeSmall;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return GearPress.gearPress;
    }

    @Override
    public Content menuAfter(){
        return GearPress.gearPress;
    }
}
