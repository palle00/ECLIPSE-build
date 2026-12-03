package eclipse.content.materials.titanium;

import arc.graphics.*;
import eclipse.content.materials.platinum.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Titanium from the Kroll process and the parts machined from it. */
public class Titanium extends MaterialFamily{
    public static Item hotTitanium, titaniumRod, titaniumGear, titaniumPlate, titaniumBolt, titaniumScrew, titaniumRing, titaniumSpring;

    public Titanium(){
        text("hot-titanium", "Hot Titanium",
            "Titanium sponge fresh from the chloride titanium plant. Cool it in a vacuum freezer before use.", """
            Titanium from the Blast Furnace, too hot to use. A Vacuum Freezer cools it (tier II power). Titanium from ore is never hot.
            """);
        text("titanium-rod", "Titanium Rod",
            "Extruded titanium. Turned into bolts, screws, rings and springs; structural frames.", """
            Titanium extruded in the Extruder, with graphite as lubricant. Rods are the start of the titanium parts: the Lathe turns them into bolts, screws, rings and springs, and they go into frames and many buildings.
            """);
        text("titanium-gear", "Titanium Gear",
            "Hard-wearing gears for industrial machinery, reactors, fast belts and tier II modules.", """
            Hard-wearing gears from the Gear Press. Industrial machinery, reactors, fast belts, precision components and tier II modules need them.
            """);
        text("titanium-plate", "Titanium Plate",
            "Rolled titanium sheet. The shell of pressure casings and reactors.", """
            Titanium rolled flat in the Metal Press (tier II). Pressure casings are titanium plates bolted round metaglass, and the Pressure Reactor uses them.
            """);
        text("titanium-bolt", "Titanium Bolt",
            "A machined titanium bolt. Machines are bolted together with them.", """
            Turned from titanium rod in the Lathe (tier II). Pressure casings and superalloy frames are bolted with them, and threaded they become screws.
            """);
        text("titanium-screw", "Titanium Screw",
            "A fine threaded fastener for precision assemblies.", """
            A titanium bolt threaded in the Lathe (tier II). Precision components and control units are screwed together.
            """);
        text("titanium-ring", "Titanium Ring",
            "A machined ring: bearing races and flanges.", """
            Turned from titanium rod in the Lathe (tier II). The races of industrial bearings and the flanges of steam turbines.
            """);
        text("titanium-spring", "Titanium Spring",
            "A coil spring for gates, flaps and return mechanisms.", """
            Coiled from titanium rod in the Lathe (tier II). Smart logistics like the Batch Gate and Smart Unloader use them.
            """);
    }

    @Override
    public void create(){
        //tier II: only the ECLIPSE routes make these hot; vanilla titanium, silicon and metaglass stay as they are
        hotTitanium = new Item("hot-titanium", Color.valueOf("e8906a")){{
            cost = 1f;
        }};

        titaniumRod = new Item("titanium-rod", Color.valueOf("8da1e3")){{ cost = 1f; }};

        titaniumGear = new Item("titanium-gear", Color.valueOf("8da1e3")){{ cost = 1.2f; }};

        titaniumPlate = new Item("titanium-plate", Color.valueOf("8da1e3")){{ cost = 1.1f; }};

        titaniumBolt = new Item("titanium-bolt", Color.valueOf("8da1e3")){{ cost = 1f; }};

        titaniumScrew = new Item("titanium-screw", Color.valueOf("a0b2ec")){{ cost = 1f; }};

        titaniumRing = new Item("titanium-ring", Color.valueOf("8da1e3")){{ cost = 1f; }};

        titaniumSpring = new Item("titanium-spring", Color.valueOf("9aaee8")){{ cost = 1f; }};
    }

    @Override
    public void research(Research r){
        r.after(Items.titanium, titaniumRod);
        r.after(titaniumRod, titaniumGear);
    }

    @Override
    public void menu(Menu m){
        m.after(Platinum.cooperite, hotTitanium);
        m.after(hotTitanium, titaniumRod);
        m.after(titaniumRod, titaniumGear);
        m.after(titaniumGear, titaniumPlate);
        m.after(titaniumPlate, titaniumBolt);
        m.after(titaniumBolt, titaniumScrew);
        m.after(titaniumScrew, titaniumRing);
        m.after(titaniumRing, titaniumSpring);
    }
}
