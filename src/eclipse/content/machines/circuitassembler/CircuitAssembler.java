package eclipse.content.machines.circuitassembler;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.chipfabricator.*;
import eclipse.content.machines.extruder.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static mindustry.type.ItemStack.*;

public class CircuitAssembler extends Machine{
    public static Block circuitAssembler;

    public CircuitAssembler(){
        name = "Circuit Assembler";
        description = "Builds every circuit and its parts. Select what to make: resistors (tier II), capacitors, transistors, insulated cable and circuit boards (tier III; boards are etched in hydrochloric acid or with iron(III) chloride, and the spent etchant leaves as acidic waste), or control units (tier IV).";
        kind = Kind.electronics;
        wiki = """
            Builds circuits from the bottom up: resistors (graphite and copper wire, tier II), capacitors (aluminium foil and polyethylene), transistors (high-purity silicon, copper wire, polyethylene) and insulated cable (copper wire in synthetic rubber), all tier III. A circuit board is copper foil on polyethylene with resistors, a capacitor and a transistor, etched in hydrochloric acid (or with iron(III) chloride, as real circuit board shops etch, using no acid); its acidic waste must go to a neutralizer or the machine stops. A control unit is a microchip on circuit boards driving an electric motor (tier IV).
            """;
    }

    @Override
    public Block create(){
        //Its cost must not include circuit boards or later components (no circular costs).
        return circuitAssembler = new RecipeCrafter("circuit-assembler"){{
            requirements(Category.crafting, with(Items.lead, 80, Items.silicon, 60, Items.metaglass, 30, titaniumGear, 8, pressureCasing, 5));
            size = 3;
            health = 500;
            itemCapacity = 20;
            liquidCapacity = 20f;
            recipe(2, 30f, with(Items.graphite, 1, copperWire, 1), with(resistor, 2));
            recipe(3, 30f, with(aluminiumFoil, 2, polyethylene, 1), with(capacitor, 2));
            recipe(3, 60f, with(tungstenRod, 1, Items.beryllium, 1), with(heatingCoil, 1)); //Erekir-native
            recipe(3, 40f, with(highPuritySilicon, 1, copperWire, 1, polyethylene, 1), with(transistor, 2));
            recipe(3, 30f, with(copperWire, 2, syntheticRubber, 1), with(insulatedCable, 2));
            recipe(3, 30f, with(copperWire, 2, pvc, 1), with(insulatedCable, 2)).named(pvc);
            recipe(3, 60f, with(copperFoil, 2, polyethylene, 1, resistor, 2, capacitor, 1, transistor, 1, ferricChloride, 1), with(circuitBoard, 1))
                .liquidsOut(acidicWaste, 1f / 60f).named(ferricChloride);
            recipe(3, 60f, with(copperFoil, 2, polyethylene, 1, resistor, 2, capacitor, 1, transistor, 1), with(circuitBoard, 1))
                .liquidsIn(hydrochloricAcid, 2f / 60f).liquidsOut(acidicWaste, 1f / 60f);
            recipe(4, 90f, with(microchip, 1, circuitBoard, 2, electricMotor, 1, titaniumScrew, 2), with(controlUnit, 1));
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(hydrochloricAcid, 3f),
                new DrawBubbles(Color.valueOf("e8f0d0")){{ amount = 10; radius = 1.3f; spread = 6f; timeScl = 35f; }},
                //each craft the head crosses the board once and the parts appear on their pads as it passes them
                new DrawDefault(), new Animations.DrawStages("-part", 5), new Animations.DrawMove("-head"){{ slideX = 5f; byCraft = true; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Extruder.extruder;
    }

    @Override
    public Content menuAfter(){
        return ChipFabricator.chipFabricator;
    }
}
