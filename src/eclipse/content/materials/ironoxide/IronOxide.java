package eclipse.content.materials.ironoxide;

import arc.graphics.*;
import eclipse.content.materials.aluminium.*;
import eclipse.defs.*;
import mindustry.type.*;

/** Iron oxide: what acid regeneration and red mud leave behind. */
public class IronOxide extends MaterialFamily{
    public static Item ironOxide;

    public IronOxide(){
        text("iron-oxide", "Iron Oxide",
            "Rust-red iron oxide left over from regenerating hydrochloric acid and from red mud. Ammonia catalyst and magnet iron.", """
            What is left when spent pickle liquor or iron(III) chloride is roasted back into hydrochloric acid in the Blast Furnace, and what the Ore Crusher sorts out of red mud.

            It is the real catalyst of ammonia synthesis: in the Pressure Reactor it runs the ammonia recipe 1.5x as fast, one used every 30 crafts. In the Electric Furnace it goes into AlNiCo magnets in place of part of the nickel and cobalt, as real alnico is about half iron.
            """);
    }

    @Override
    public void create(){
        ironOxide = new Item("iron-oxide", Color.valueOf("9a4a32")){{ cost = 0.4f; }};
    }

    @Override
    public void menu(Menu m){
        m.after(Aluminium.redMud, ironOxide);
    }
}
