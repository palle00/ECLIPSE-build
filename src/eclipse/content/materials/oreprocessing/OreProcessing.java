package eclipse.content.materials.oreprocessing;

import arc.graphics.*;
import eclipse.content.materials.acids.*;
import eclipse.content.materials.beryllium.*;
import eclipse.content.materials.chromium.*;
import eclipse.content.materials.cobalt.*;
import eclipse.content.materials.copper.*;
import eclipse.content.materials.lead.*;
import eclipse.content.materials.molybdenum.*;
import eclipse.content.materials.nickel.*;
import eclipse.content.materials.nuclear.*;
import eclipse.content.materials.titanium.*;
import eclipse.content.materials.tungsten.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** The by-products of ore processing: crushed ore and industrial sludge. */
public class OreProcessing extends MaterialFamily{
    public static Item crushedOre, industrialSludge;

    public OreProcessing(){
        text("crushed-ore", "Crushed Ore",
            "Crushed scrap and rock. Washed into metals in the ore washer.", """
            Scrap and rock crushed in the Ore Crusher. Wash it in the Ore Washer to separate metals. This is the way to get ECLIPSE metals on any map.
            """);
        text("industrial-sludge", "Industrial Sludge",
            "Solids filtered out of wastewater. Burned down in a thermal waste processor to recover scrap and sand.", """
            Solids filtered out of wastewater. Burn it in the Thermal Waste Processor for scrap and sand, or let bacteria digest it into methane and fertilizer.
            """);
    }

    @Override
    public void create(){
        crushedOre = new Item("crushed-ore", Color.valueOf("8a7f72")){{ cost = 0.5f; }};

        industrialSludge = new Item("industrial-sludge", Color.valueOf("5c5140")){{
            cost = 0.5f;
        }};
    }

    @Override
    public void research(Research r){
        r.after(Items.scrap, crushedOre);
        r.after(Items.scrap, industrialSludge);
    }

    @Override
    public void menu(Menu m){
        m.after(Items.scrap, crushedOre);
        m.after(crushedOre, industrialSludge);
        //the minerals metals are mined as, and what refining makes of them on the way
        m.after(industrialSludge, Copper.chalcocite);
        m.after(Copper.chalcocite, Lead.galena);
        m.after(Lead.galena, Titanium.ilmenite);
        m.after(Titanium.ilmenite, Nuclear.monazite);
        m.after(Nuclear.monazite, Beryllium.beryl);
        m.after(Beryllium.beryl, Lead.leadChloride);
        m.after(Lead.leadChloride, Titanium.titaniumDioxide);
        m.after(Titanium.titaniumDioxide, Nuclear.thoriumNitrate);
        m.after(Nuclear.thoriumNitrate, Beryllium.berylliumHydroxide);
        m.after(Beryllium.berylliumHydroxide, Tungsten.tungstenTrioxide);
        m.after(Tungsten.tungstenTrioxide, Molybdenum.molybdenumTrioxide);
        m.after(Acids.acidicWaste, Copper.copperSulfateSolution);
        m.after(Copper.copperSulfateSolution, Lead.leadChlorideSolution);
        m.after(Lead.leadChlorideSolution, Titanium.titanylSulfateSolution);
        m.after(Titanium.titanylSulfateSolution, Nuclear.thoriumNitrateSolution);
        m.after(Nuclear.thoriumNitrateSolution, Beryllium.berylliumSulfateSolution);
        m.after(Beryllium.berylliumSulfateSolution, Nickel.nickelSulfateSolution);
        m.after(Nickel.nickelSulfateSolution, Cobalt.cobaltSulfateSolution);
        m.after(Cobalt.cobaltSulfateSolution, Chromium.chromiumSulfateSolution);
        m.after(Chromium.chromiumSulfateSolution, Tungsten.sodiumTungstateSolution);
        m.after(Tungsten.sodiumTungstateSolution, Molybdenum.sodiumMolybdateSolution);
    }
}
