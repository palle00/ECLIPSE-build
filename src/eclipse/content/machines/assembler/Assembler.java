package eclipse.content.machines.assembler;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.extruder.*;
import eclipse.content.machines.lathe.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.silicones.Silicones.*;
import static eclipse.content.materials.fluorine.Fluorine.*;
import static eclipse.content.materials.rareearths.RareEarths.*;
import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.molybdenum.Molybdenum.*;
import static eclipse.content.materials.nuclear.Nuclear.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static mindustry.type.ItemStack.*;

public class Assembler extends Machine{
    public static Block assembler;

    public Assembler(){
        name = "Assembler";
        description = "Puts machine parts and components together. Select what to make: motors, pump units, pistons, rotors, heating coils, sensors and emitters, or pressure casings, industrial bearings, precision components, lead-acid cells and fuel rods.";
        kind = Kind.assembler;
        wiki = """
            The heart of mechanical manufacturing: it builds the parts every advanced machine is made of, and the components built from them. Parts: electric motor (copper wire windings, rod, plate, bolts; tier II), permanent-magnet motor (magnet wire and an AlNiCo magnet; tier III), superconducting motor (superconductor cooled with liquid nitrogen; tier V), rotor, pump unit and piston (tier II), heating coil (tungsten and molybdenum; tier III), sensor (tier III) and emitter (tier IV). Components: pressure casings and industrial bearings (tier II), precision components, lead-acid cells (sulfuric acid in) and fuel rods (tier III). Tap it to pick; hover a choice to see its recipe.

            [accent]Pressure casings with PTFE seals[] (tier III): two casings from titanium plates, bolts and one PTFE, without metaglass or graphite.

            [accent]Sensors with a fluorite lens[] (tier III): fluorite instead of reinforced glass.

            [accent]Sealed bearings[] (tier III): three industrial bearings from two titanium rings and copper, lubricated with silicone oil instead of graphite.
            """;
    }

    @Override
    public Block create(){
        //Its cost must not need pressure casings or later components (no circular costs).
        return assembler = new RecipeCrafter("assembler"){{
            requirements(Category.crafting, with(Items.titanium, 80, Items.lead, 60, Items.silicon, 40, Items.graphite, 40, titaniumGear, 10, titaniumRod, 10));
            size = 3;
            //each arm swings between its bin (+swing) and the fixture (-swing) about its turret, carrying a part in
            drawer = new DrawMulti(new DrawDefault(),
                new Animations.DrawMove("-arm-l"){{ pivotX = -6.25f; pivotY = -5.25f; swing = 22.5f; period = 80f; }},
                new Animations.DrawMove("-arm-l-part"){{ pivotX = -6.25f; pivotY = -5.25f; swing = 22.5f; period = 80f; oneWay = true; }},
                new Animations.DrawMove("-arm-r"){{ pivotX = 6.25f; pivotY = -5.25f; swing = -22.5f; period = 80f; }},
                new Animations.DrawMove("-arm-r-part"){{ pivotX = 6.25f; pivotY = -5.25f; swing = -22.5f; period = 80f; oneWay = true; }},
                new DrawParticles(){{ color = Color.valueOf("ffd9a0"); particles = 6; particleRad = 2.5f; particleSize = 0.7f; particleLife = 20f; }});
            health = 600;
            itemCapacity = 20;
            liquidCapacity = 20f;
            recipe(2, 60f, with(copperWire, 4, titaniumRod, 1, titaniumPlate, 1, titaniumBolt, 2), with(electricMotor, 1));
            recipe(3, 90f, with(magnetWire, 2, alnicoMagnet, 1, titaniumRod, 1, titaniumBolt, 2), with(permanentMagnetMotor, 1));
            recipe(3, 150f, with(magnetWire, 4, neodymiumMagnet, 1, titaniumRod, 2, titaniumBolt, 4), with(permanentMagnetMotor, 2)).named(neodymiumMagnet);
            recipe(5, 120f, with(superconductor, 2, superalloyPlate, 2, titaniumRod, 1), with(superconductingMotor, 1))
                .liquidsIn(liquidNitrogen, 2f / 60f);
            recipe(2, 40f, with(titaniumPlate, 2, titaniumRing, 1, titaniumScrew, 2), with(rotor, 1));
            recipe(2, 60f, with(electricMotor, 1, rotor, 1, titaniumRing, 2, titaniumPlate, 1), with(pumpUnit, 1));
            recipe(2, 60f, with(electricMotor, 1, titaniumPlate, 1, titaniumRod, 1, titaniumSpring, 2), with(piston, 1));
            recipe(3, 60f, with(tungstenRod, 2, molybdenum, 1), with(heatingCoil, 1));
            recipe(3, 60f, with(transistor, 1, resistor, 2, highPuritySilicon, 1, reinforcedGlass, 1), with(sensor, 1));
            //a fluorite lens: calcium fluoride passes infrared that glass blocks
            recipe(3, 60f, with(transistor, 1, resistor, 2, highPuritySilicon, 1, fluorite, 1), with(sensor, 1)).named(fluorite);
            recipe(4, 90f, with(sensor, 1, transistor, 2, platinum, 1, reinforcedGlass, 1), with(emitter, 1));
            recipe(2, 90f, with(titaniumPlate, 2, titaniumBolt, 2, Items.metaglass, 2, Items.graphite, 1), with(pressureCasing, 1));
            recipe(3, 120f, with(titaniumPlate, 3, titaniumBolt, 3, ptfe, 1), with(pressureCasing, 2)).named(ptfe);
            recipe(2, 60f, with(titaniumRing, 2, Items.copper, 2, Items.graphite, 1), with(industrialBearing, 2));
            recipe(3, 60f, with(titaniumRing, 2, Items.copper, 2), with(industrialBearing, 3)).liquidsIn(siliconeOil, 2f / 60f).named(siliconeOil);
            recipe(3, 90f, with(titaniumGear, 1, titaniumScrew, 2, sensor, 1), with(precisionComponent, 1));
            recipe(3, 90f, with(leadPlate, 2, polyethylene, 1), with(leadAcidCell, 1)).liquidsIn(sulfuricAcid, 3f / 60f);
            recipe(3, 120f, with(Items.thorium, 4, superalloy, 1), with(thoriumFuelRod, 1));
            craftEffect = Fx.pulverizeMedium;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Extruder.extruder;
    }

    @Override
    public Content menuAfter(){
        return Lathe.lathe;
    }
}
