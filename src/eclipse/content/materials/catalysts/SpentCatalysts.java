package eclipse.content.materials.catalysts;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.materials.aluminium.*;
import eclipse.content.materials.molybdenum.*;
import eclipse.content.materials.platinum.*;
import eclipse.content.materials.polymers.*;
import eclipse.defs.*;
import mindustry.type.*;

/** Worn-out catalysts: collected in the machine that wore them out, then regenerated or recycled. */
public class SpentCatalysts extends MaterialFamily{
    public static Item spentPlatinum, spentMolybdenumCatalyst, spentPolymerCatalyst, spentAlumina;

    public SpentCatalysts(){
        text("spent-platinum", "Spent Platinum",
            "Worn platinum gauze from the Pressure Reactor and the Chemical Synthesis Complex. Regenerated, or recycled for its platinum.", """
            What a platinum catalyst becomes after its crafts: it collects in the machine (take it out with an unloader). The Blast Furnace burns it clean with oxygen (3 spent give 2 platinum back), or the Platinum Refinery dissolves it for its metal (4 spent give 2.5 platinum through the refining chain).
            """);
        text("spent-molybdenum-catalyst", "Spent Molybdenum Catalyst",
            "Worn molybdenum catalyst from acrylonitrile and hydrotreating. Regenerated, or leached for its molybdenum.", """
            Collects in the Pressure Reactor as its molybdenum catalyst wears out. The Blast Furnace burns it clean with oxygen (3 spent give 2 back), or the Electrolyzer leaches the molybdenum out of it (4 spent give 2).
            """);
        text("spent-polymer-catalyst", "Spent Polymer Catalyst",
            "Worn titanium chloride catalyst from polymerization. Re-chlorinated, or reduced back to titanium.", """
            Collects in the Pressure Reactor as the polymer catalyst wears out. The Chemical Reactor renews it with chlorine (3 spent give 2 back); the Blast Furnace's Kroll route reduces it with magnesium back to titanium.
            """);
        text("spent-alumina", "Spent Alumina",
            "Alumina catalyst fouled with sulfur in the Claus process. Burned clean again.", """
            Collects in the Chemical Reactor running the Claus catalytic stage. The Blast Furnace burns off the sulfur and carbon with oxygen: 3 spent give 2 alumina back.
            """);
    }

    @Override
    public void create(){
        spentPlatinum = new Item("spent-platinum", Color.valueOf("9a9ca0")){{ cost = 1.2f; }};
        spentMolybdenumCatalyst = new Item("spent-molybdenum-catalyst", Color.valueOf("5c6474")){{ cost = 0.8f; }};
        spentPolymerCatalyst = new Item("spent-polymer-catalyst", Color.valueOf("7a5a92")){{ cost = 0.8f; }};
        spentAlumina = new Item("spent-alumina", Color.valueOf("b4ab92")){{ cost = 0.4f; }};
        Chemistry.markWaste(spentPlatinum, spentMolybdenumCatalyst, spentPolymerCatalyst, spentAlumina);
    }

    @Override
    public void menu(Menu m){
        m.after(Platinum.platinum, spentPlatinum);
        m.after(Molybdenum.molybdenum, spentMolybdenumCatalyst);
        m.after(Polymers.polymerCatalyst, spentPolymerCatalyst);
        m.after(Aluminium.alumina, spentAlumina);
    }
}
