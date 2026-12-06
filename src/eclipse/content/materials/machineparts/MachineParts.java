package eclipse.content.materials.machineparts;

import arc.graphics.*;
import eclipse.content.materials.cobalt.*;
import eclipse.content.materials.copper.*;
import eclipse.content.materials.electronics.*;
import eclipse.content.materials.surgesuperalloy.*;
import eclipse.content.materials.titanium.*;
import eclipse.defs.*;
import mindustry.type.*;

/** Mechanical components: motors, pumps, pistons, casings, bearings and the precision and experimental cores. */
public class MachineParts extends MaterialFamily{
    public static Item rotor, electricMotor, permanentMagnetMotor, pumpUnit, piston, heatingCoil, pressureCasing, industrialBearing, precisionComponent, experimentalCore;

    public MachineParts(){
        text("rotor", "Rotor",
            "A bladed rotor for fans, pumps and turbines.", """
            Titanium plates screwed to a titanium ring hub in the Assembler (tier II). Pump units, the Cooling Tower fan and the Methane Turbine use them.
            """);
        text("electric-motor", "Electric Motor",
            "A wound electric motor. Drives pumps, pistons and control units.", """
            Copper wire windings round a titanium rod shaft, in a titanium plate housing bolted shut, built in the Assembler (tier II). Pump units, pistons and control units are built round one.
            """);
        text("permanent-magnet-motor", "Permanent-Magnet Motor",
            "A compact, strong motor with an AlNiCo magnet rotor.", """
            Magnet wire round an AlNiCo magnet rotor, built in the Assembler (tier III). Smaller and stronger than a wound motor: steam turbines and the Carbide Drill use it. With a neodymium magnet instead, one magnet makes two motors.
            """);
        text("pump-unit", "Pump Unit",
            "An electric motor driving a rotor in a sealed casing.", """
            An electric motor, a rotor, two titanium rings and a titanium plate, built in the Assembler (tier II). Industrial boilers and the Air Separation Unit pump with them.
            """);
        text("piston", "Piston",
            "A motor-driven piston with a return spring.", """
            An electric motor driving a titanium rod in a titanium plate cylinder, with springs, built in the Assembler (tier II). The Piledriver and the Tremor hit with them.
            """);
        text("heating-coil", "Heating Coil",
            "A tungsten and molybdenum heating element.", """
            Tungsten rods and molybdenum (its silicide makes good elements), built in the Assembler (tier III). The Electric Heater and the Electric Furnace heat with them.
            """);
        text("pressure-casing", "Pressure Casing",
            "A sealed titanium and metaglass vessel shell. Needed by chemical reactors, columns and boilers.", """
            A sealed vessel shell from the Assembler. Every chemical reactor, column and boiler needs some to be built. Stock a few dozen before expanding your chemistry.
            """);
        text("industrial-bearing", "Industrial Bearing",
            "Precision bearings for turbines, drills, compressors and other fast machinery.", """
            Precision bearings from the Assembler. Anything that spins fast needs them: turbines, drills, compressors, heavy machinery.
            """);
        text("precision-component", "Precision Component",
            "Fine mechanical and electronic assemblies for smart logistics, electronics and tier III modules.", """
            Fine assemblies from the Assembler. They gate smart logistics, electronics and tier III modules.
            """);
        text("experimental-core", "Experimental Core",
            "Surge superalloy, platinum and phase fabric around precision parts. The heart of endgame machinery and tier IV modules.", """
            The top component: precision parts around surge superalloy, platinum and phase fabric. Only endgame machinery and tier IV modules need it.
            """);
    }

    @Override
    public void create(){
        rotor = new Item("rotor", Color.valueOf("8da1e3")){{ cost = 1.4f; }};

        electricMotor = new Item("electric-motor", Color.valueOf("7a8a9c")){{ cost = 1.6f; }};

        permanentMagnetMotor = new Item("permanent-magnet-motor", Color.valueOf("b05454")){{ cost = 2.2f; }};

        pumpUnit = new Item("pump-unit", Color.valueOf("5f8fb0")){{ cost = 1.8f; }};

        piston = new Item("piston", Color.valueOf("9aa3ad")){{ cost = 1.6f; }};

        heatingCoil = new Item("heating-coil", Color.valueOf("ff8a4a")){{ cost = 1.8f; }};

        pressureCasing = new Item("pressure-casing", Color.valueOf("9ab0b8")){{ cost = 1.5f; }};

        industrialBearing = new Item("industrial-bearing", Color.valueOf("b8bcc4")){{ cost = 1.4f; }};

        precisionComponent = new Item("precision-component", Color.valueOf("6dd0a0")){{ cost = 2f; }};

        experimentalCore = new Item("experimental-core", Color.valueOf("c88fff")){{ cost = 3f; }};
    }

    @Override
    public void research(Research r){
        r.after(Titanium.titaniumRod, pressureCasing);
        r.after(Titanium.titaniumRod, industrialBearing);
        r.after(Copper.copperGear, precisionComponent);
        r.after(SurgeSuperalloy.surgeSuperalloy, experimentalCore);
    }

    @Override
    public void menu(Menu m){
        m.after(Titanium.titaniumSpring, rotor);
        m.after(rotor, electricMotor);
        m.after(Cobalt.alnicoMagnet, permanentMagnetMotor);
        m.after(electricMotor, pumpUnit);
        m.after(pumpUnit, piston);
        m.after(permanentMagnetMotor, heatingCoil);
        m.after(piston, pressureCasing);
        m.after(pressureCasing, industrialBearing);
        m.after(Electronics.circuitBoard, precisionComponent);
        m.after(SurgeSuperalloy.surgeSuperalloy, experimentalCore);
    }
}
