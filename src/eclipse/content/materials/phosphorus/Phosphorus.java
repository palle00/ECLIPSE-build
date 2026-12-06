package eclipse.content.materials.phosphorus;

import arc.graphics.*;
import eclipse.content.materials.*;
import eclipse.content.materials.acids.*;
import eclipse.content.materials.fluorine.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

/** Phosphorus: phosphate rock, phosphoric acid (also from biomass ash, on any map) and red phosphorus. */
public class Phosphorus extends MaterialFamily{
    public static Item phosphateRock, phosphorus;
    public static Liquid phosphoricAcid;
    public static Block orePhosphate;

    public Phosphorus(){
        text("phosphate-rock", "Phosphate Rock",
            "Apatite, mined from phosphate veins. Leached into phosphoric acid, or made straight into fertilizer.", """
            What phosphate veins drop, mined as it is: calcium phosphate with a little fluoride, no metal. The Acid Leaching Vat dissolves it in sulfuric acid into phosphoric acid; the gypsum stays behind and the fluoride leaves as hydrogen fluoride. The Chemical Reactor makes triple superphosphate of it with phosphoric acid: twice the fertilizer of the ammonia route.
            """);
        text("phosphorus", "Red Phosphorus",
            "Phosphorus reduced from phosphoric acid with coke. Incendiary rounds and pyratite.", """
            The Electric Furnace reduces phosphoric acid with petroleum coke into red phosphorus, the stable form. The Rivet fires it as incendiary rounds that set targets burning, and the Chemical Reactor makes pyratite from it with coal.
            """);
        text("phosphoric-acid", "Phosphoric Acid",
            "A mild acid from phosphate rock or biomass ash. Fertilizer and phosphorus. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            From phosphate rock leached in the Acid Leaching Vat, or, on any map, from biomass ash leached with sulfuric acid in the Chemical Reactor. It makes triple superphosphate fertilizer with phosphate rock, and red phosphorus in the Electric Furnace.
            [scarlet]Corrosive.[]
            """);
        text("ore-phosphate", "Phosphate Ore",
            "", """
            Phosphate rock: veins near to middle distance from the starting core.
            """);
    }

    @Override
    public void create(){
        phosphateRock = new Item("phosphate-rock", Color.valueOf("b8a888")){{ hardness = 2; cost = 0.6f; }};
        phosphorus = new Item("phosphorus", Color.valueOf("c0443a")){{ cost = 1.1f; flammability = 1.2f; }};
        phosphoricAcid = new CorrosiveLiquid("phosphoric-acid", Color.valueOf("e8e0b0")){{
            effect = StatusEffects.corroded;
            coolant = false;
        }};
        orePhosphate = new OreBlock("ore-phosphate", phosphateRock);
        minedAsIs(phosphateRock);
        vein(orePhosphate, 24f, 0.85f, 0.80f, 0.08f);
    }

    @Override
    public void menu(Menu m){
        m.after(Fluorine.fluorite, phosphateRock);
        m.after(Fluorine.gypsum, phosphorus);
        m.after(Acids.sulfuricAcid, phosphoricAcid);
        m.after(Fluorine.oreFluorite, orePhosphate);
    }
}
