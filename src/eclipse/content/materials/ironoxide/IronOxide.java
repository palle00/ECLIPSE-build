package eclipse.content.materials.ironoxide;

import arc.graphics.*;
import eclipse.content.materials.aluminium.*;
import eclipse.defs.*;
import mindustry.type.*;

/** Iron oxide (what acid regeneration and red mud leave behind) and thermite made from it. */
public class IronOxide extends MaterialFamily{
    public static Item ironOxide, thermite;

    public IronOxide(){
        text("thermite", "Thermite",
            "Iron oxide and aluminium powder: burns white-hot. Incendiary shells for Hail and Ripple, and welding stock for repairs.", """
            Mixed in the Chemical Reactor from iron oxide and aluminium. Hail and Ripple fire it as incendiary shells that set what they hit burning and melting (melting softens armour). The Emergency Repair Dispatch Bay welds with it: twice the repair of a titanium rod per item, used before the rods.
            """);
        text("iron-oxide", "Iron Oxide",
            "Rust-red iron oxide left over from regenerating hydrochloric acid and from red mud. Ammonia catalyst and magnet iron.", """
            What is left when spent pickle liquor or iron(III) chloride is roasted back into hydrochloric acid in the Blast Furnace, and what the Ore Crusher sorts out of red mud.

            It is the real catalyst of ammonia synthesis: in the Pressure Reactor it runs the ammonia recipe 1.5x as fast, one used every 30 crafts. In the Electric Furnace it goes into AlNiCo magnets in place of part of the nickel and cobalt, as real alnico is about half iron.
            """);
    }

    @Override
    public void create(){
        ironOxide = new Item("iron-oxide", Color.valueOf("9a4a32")){{ cost = 0.4f; }};
        thermite = new Item("thermite", Color.valueOf("c0786a")){{ cost = 0.9f; flammability = 0.4f; explosiveness = 0.2f; }};
    }

    @Override
    public void menu(Menu m){
        m.after(Aluminium.redMud, ironOxide, thermite);
    }
}
