package eclipse.content.materials.molybdenum;

import arc.graphics.*;
import eclipse.content.materials.*;
import eclipse.content.materials.cobalt.*;
import eclipse.content.materials.nickel.*;
import eclipse.content.materials.tungsten.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.content.materials.molybdenum.Molybdenum.*;

/** Molybdenum: its ore (molybdenite), the metal and the sodium molybdate and molybdenum trioxide its refining goes through. */
public class Molybdenum extends MaterialFamily{
    public static Item molybdenite, molybdenumTrioxide, molybdenum;
    public static Liquid sodiumMolybdateSolution;
    public static Block oreMolybdenum;

    public Molybdenum(){
        text("molybdenite", "Molybdenite",
            "Molybdenum disulfide, what molybdenum ore is mined as. Refined into molybdenum.", """
            Molybdenum disulfide: every drill on molybdenum ore mines this, not molybdenum. Refine it for molybdenum:
            - [accent]Stamp Mill[] or [accent]Ore Crusher[]: 1 molybdenum per ore.
            - [accent]Flotation Cell[] (tier I): 1.25 per ore, with water. The wastewater goes to the Wastewater Treatment Plant.
            - [accent]Blast Furnace[] (tier II, heat 2): 1.5 per ore. Its two sulfurs leave as twice the usual sulfur dioxide: vent it, or turn it into sulfuric acid in the Absorption Tower.
            - [accent]Acid Leaching Vat[] (sodium hydroxide and oxygen), [accent]Crystallizer[] (hydrochloric acid) and [accent]Electric Furnace[] (hydrogen) (tier III): 2 per ore, with sulfur on the side. The Crystallizer's brine goes back into the Electrolyzer for sodium hydroxide and chlorine.
            - [accent]Pressure Reactor[] (tier IV), then the same steps: 3 per ore.
            """);
        text("sodium-molybdate-solution", "Sodium Molybdate Solution",
            "Molybdenite dissolved in sodium hydroxide with oxygen. Hydrochloric acid precipitates the molybdenum out of it.", """
            Molybdenite leached with sodium hydroxide and oxygen, in the Acid Leaching Vat (2 molybdenum per ore) or under pressure in the Pressure Reactor (3 per ore); the sulfur comes out as sulfur. Hydrochloric acid in the Crystallizer precipitates molybdenum trioxide out of it, and the sodium leaves as brine.
            """);
        text("molybdenum-trioxide", "Molybdenum Trioxide",
            "Pale molybdenum oxide powder. Reduced to molybdenum with hydrogen.", """
            Precipitated out of sodium molybdate solution with hydrochloric acid in the Crystallizer. The Electric Furnace reduces it with hydrogen, the way molybdenum powder is really made; the water leaves as steam.
            """);
        text("molybdenum", "Molybdenum",
            "A refractory metal with a very high melting point. Its silicide makes excellent electric heating elements.", """
            A refractory metal. Its ore is fairly common; the Ore Washer also separates it from crushed scrap.

            Molybdenum makes electric heating elements and is the catalyst of the Pressure Reactor.
            """);
        text("ore-molybdenum", "Molybdenum Ore",
            "", """
            A fairly common ore, found a short way from the starting core.
            """);
    }

    @Override
    public void create(){
        molybdenum = new Item("molybdenum", Color.valueOf("8c9bb0")){{
            hardness = 3;
            cost = 1.1f;
        }};

        molybdenite = new Item("molybdenite", Color.valueOf("6f7686")){{ hardness = molybdenum.hardness; cost = molybdenum.cost * 0.6f; }};

        oreMolybdenum = new OreBlock("ore-molybdenum", molybdenite);
        mineral(molybdenite, molybdenum);
        vein(oreMolybdenum, 22f, 0.86f, 0.81f, 0.15f);
        sodiumMolybdateSolution = new CorrosiveLiquid("sodium-molybdate-solution", Color.valueOf("c3cfdc")){{
            effect = StatusEffects.corroded;
            coolant = false;
        }};
        molybdenumTrioxide = new Item("molybdenum-trioxide", Color.valueOf("d6dccb")){{ cost = 1f; }};
    }

    @Override
    public void research(Research r){
        r.after(Nickel.nickel, molybdenum);
    }

    @Override
    public void menu(Menu m){
        m.after(Tungsten.wolframite, molybdenite);
        m.after(Cobalt.cobalt, molybdenum);
        m.after(Tungsten.oreTungsten, oreMolybdenum);
    }
}
