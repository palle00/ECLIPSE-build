package eclipse.content.materials.fluorine;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.materials.*;
import eclipse.content.materials.acids.*;
import eclipse.content.materials.aluminium.*;
import eclipse.content.materials.polymers.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

/** Fluorine: fluorite, hydrogen fluoride and fluorine, cryolite for aluminium, PTFE, and gypsum, the kiln's byproduct. */
public class Fluorine extends MaterialFamily{
    public static Item fluorite, gypsum, cryolite, ptfe;
    public static Liquid hydrogenFluoride, fluorine;
    public static Block oreFluorite;

    public Fluorine(){
        text("fluorite", "Fluorite",
            "Calcium fluoride, mined from fluorite veins. The source of all fluorine chemistry.", """
            What fluorite veins drop, mined as it is: there is no metal in it. The Electric Furnace roasts it with sulfuric acid into hydrogen fluoride and gypsum. The Assembler also makes sensors with a fluorite lens instead of reinforced glass. On maps without fluorite, the Mineral Separator finds it in slag, where steelworks use it as a flux.
            """);
        text("gypsum", "Gypsum",
            "Calcium sulfate, the solid left when fluorite is roasted with sulfuric acid.", """
            The Electric Furnace's byproduct from fluorite. The Chemical Reactor turns it into fertilizer with ammonia and carbon dioxide (the Merseburg process), so it needn't be thrown away.
            """);
        text("cryolite", "Cryolite",
            "Sodium aluminium fluoride, the flux of aluminium smelting.", """
            Made in the Chemical Reactor from alumina, hydrogen fluoride and sodium hydroxide. In the Electrolyzer's aluminium recipe it dissolves the alumina at a lower temperature: with cryolite in the Electrolyzer, aluminium comes 1.5x as fast, one cryolite every 20 crafts.
            """);
        text("ptfe", "PTFE",
            "Polytetrafluoroethylene: the most chemically resistant plastic. Seals, linings and the PTFE conduit.", """
            Ethylene fluorinated in the Pressure Reactor; the hydrogen leaves as hydrogen fluoride, which the Electrolyzer splits back into fluorine. It builds the PTFE Conduit and makes pressure casings in the Assembler with less metal.
            """);
        text("hydrogen-fluoride", "Hydrogen Fluoride",
            "A highly toxic, corrosive gas. Split into fluorine, or made into cryolite. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            The Electric Furnace's product from fluorite and sulfuric acid, and what fluorinating ethylene gives back. The Electrolyzer splits it into fluorine and hydrogen; the Chemical Reactor makes cryolite of it.
            [scarlet]Corrosive and toxic:[] a machine venting it leaks.
            """);
        text("fluorine", "Fluorine",
            "The most reactive element. Fluorinates ethylene into PTFE. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            Electrolysed from hydrogen fluoride, with hydrogen out of the other side. The Pressure Reactor fluorinates ethylene with it into PTFE.
            [scarlet]Corrosive and toxic.[]
            """);
        text("ore-fluorite", "Fluorite Ore",
            "", """
            Fluorite: veins at middle distance from the starting core.
            """);
    }

    @Override
    public void create(){
        fluorite = new Item("fluorite", Color.valueOf("8a6fc8")){{ hardness = 2; cost = 0.7f; }};
        gypsum = new Item("gypsum", Color.valueOf("e6e1d6")){{ cost = 0.3f; }};
        cryolite = new Item("cryolite", Color.valueOf("d8e6ea")){{ cost = 1.1f; }};
        ptfe = new Item("ptfe", Color.valueOf("f2f0ea")){{ cost = 1.6f; }};
        hydrogenFluoride = new CorrosiveLiquid("hydrogen-fluoride", Color.valueOf("cfe8c4")){{
            gas = true;
            effect = StatusEffects.corroded;
            coolant = false;
        }};
        fluorine = new CorrosiveLiquid("fluorine", Color.valueOf("e8e48a")){{
            gas = true;
            effect = StatusEffects.corroded;
            coolant = false;
        }};
        Chemistry.markToxic(hydrogenFluoride, fluorine);
        Chemistry.markWaste(gypsum);
        oreFluorite = new OreBlock("ore-fluorite", fluorite);
        minedAsIs(fluorite);
        vein(oreFluorite, 22f, 0.86f, 0.81f, 0.15f);
    }

    @Override
    public void research(Research r){
        r.after(Polymers.polyethylene, ptfe);
    }

    @Override
    public void menu(Menu m){
        m.after(Aluminium.bauxite, fluorite);
        m.after(Aluminium.alumina, cryolite);
        m.after(Polymers.pvc, ptfe);
        m.after(fluorite, gypsum);
        m.after(Acids.hydrochloricAcid, hydrogenFluoride, fluorine);
        m.after(Aluminium.oreBauxite, oreFluorite);
    }
}
