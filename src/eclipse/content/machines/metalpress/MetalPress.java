package eclipse.content.machines.metalpress;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.extruder.*;
import eclipse.content.machines.gearpress.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static mindustry.type.ItemStack.*;

public class MetalPress extends Machine{
    public static Block metalPress;

    public MetalPress(){
        name = "Metal Press";
        description = "A rolling mill: rolls metal into plates and plates into foil. Copper and lead plates and copper foil need tier I power, titanium plates tier II, aluminium, superalloy and tungsten plates and aluminium foil tier III.";
        kind = Kind.press;
        wiki = """
            A rolling mill for plates and foil. Copper and lead plates (tier I) go into early machines and lead-acid cells; titanium plates (tier II) into pressure casings; aluminium, superalloy and tungsten plates (tier III) into heat exchangers, frames, reactors and armour. Plates roll on into copper and aluminium foil for circuit boards, batteries and capacitors.
            """;
    }

    @Override
    public Block create(){
        return metalPress = new RecipeCrafter("metal-press"){{
            requirements(Category.crafting, with(Items.copper, 60, Items.lead, 40, Items.graphite, 20, copperGear, 10));
            size = 2;
            health = 260;
            itemCapacity = 10;
            //the rollers turn (ridges stepping along the sheet's way out) and their drive gears spin, the top pair
            //against the bottom pair; gear offsets in world units from the centre
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 4; interval = 3f; sine = false; }},
                Animations.spin("-gear", 4f, -5.5f, 2.125f), Animations.spin("-gear", 4f, 5.5f, 2.125f),
                Animations.spin("-gear", -4f, -5.5f, -2.125f), Animations.spin("-gear", -4f, 5.5f, -2.125f));
            recipe(1, 40f, with(Items.copper, 2), with(copperPlate, 1));
            recipe(1, 40f, with(Items.lead, 2), with(leadPlate, 1));
            recipe(2, 50f, with(Items.titanium, 2), with(titaniumPlate, 1));
            recipe(3, 40f, with(aluminium, 2), with(aluminiumPlate, 1));
            recipe(3, 60f, with(superalloy, 2), with(superalloyPlate, 1));
            recipe(3, 60f, with(tungsten, 2), with(tungstenPlate, 1));
            recipe(1, 30f, with(copperPlate, 1), with(copperFoil, 2));
            recipe(3, 30f, with(aluminiumPlate, 1), with(aluminiumFoil, 2));
            recipe(2, 40f, with(Items.beryllium, 1, Items.copper, 2), with(titaniumSpring, 2)); //Erekir-native
            craftEffect = Fx.pulverizeSmall;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return GearPress.gearPress;
    }

    @Override
    public Content menuAfter(){
        return Extruder.extruder;
    }
}
