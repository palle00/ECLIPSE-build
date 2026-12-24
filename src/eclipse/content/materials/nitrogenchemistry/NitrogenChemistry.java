package eclipse.content.materials.nitrogenchemistry;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.materials.*;
import eclipse.content.materials.petrochemicals.*;
import eclipse.content.materials.water.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Nitrogen chemistry: ammonia, nitric acid, nitrogen dioxide, ammonium nitrate, ANFO and ammonium chloride. */
public class NitrogenChemistry extends MaterialFamily{
    public static Liquid ammonia, nitricAcid, nitrogenDioxide;
    public static Item ammoniumNitrate, anfo, ammoniumChloride, urea;

    public NitrogenChemistry(){
        text("ammonia", "Ammonia",
            "A pungent gas synthesized from nitrogen and hydrogen under high pressure. The foundation of nitrogen chemistry.", """
            Synthesized from nitrogen and hydrogen in the pressurized Pressure Reactor. The base of nitric acid, fertilizer, ammonium nitrate and acrylonitrile.
            """);
        text("nitric-acid", "Nitric Acid",
            "A strong oxidizing acid made from ammonia. Used to produce nitrates. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            Made in two steps: the Pressure Reactor burns ammonia over platinum into nitrogen dioxide (Ostwald), and the Absorption Tower absorbs it with oxygen in water. The Platinum Refinery's nitrogen dioxide goes the same way. Used for nitrates, aqua regia, fuel reprocessing and superconductors.
            [scarlet]Corrosive.[]
            """);
        text("ammonium-nitrate", "Ammonium Nitrate",
            "A powerful oxidizer. Mixed with diesel into ANFO. Highly explosive.", """
            A powerful oxidizer made from nitric acid and ammonia. The Chemical Reactor mixes it with diesel into ANFO, and the Minelayer can fire it directly as mines.
            """);
        text("anfo", "ANFO",
            "Ammonium nitrate soaked in diesel. The bulk charge for digging tunnels; it needs Blast Compound to set it off.", """
            Mixed from ammonium nitrate and diesel in the Chemical Reactor (tier III). Cheap in bulk and hard to set off: a pair of [accent]Boring Machines[] uses 1 ANFO per tile of rock and a Blast Compound for every fourth. The Minelayer fires it as mines, stronger than plain ammonium nitrate.
            """);
        text("urea", "Urea",
            "Ammonia and carbon dioxide combined under pressure. A rich fertilizer, and it scrubs nitrogen dioxide into plain nitrogen.", """
            Made in the Pressure Reactor from ammonia and captured carbon dioxide (70% pressure): a second big use for carbon dioxide. The Chemical Reactor granulates it into fertilizer (3 per urea), and the Absorption Tower uses it to turn nitrogen dioxide into nitrogen, the alternative to making nitric acid from it.
            """);
        text("nitrogen-dioxide", "Nitrogen Dioxide",
            "A toxic brown gas: ammonia burned over platinum, or the fumes of aqua regia. Absorbed in water, it becomes nitric acid.", """
            Made by the Pressure Reactor's Ostwald recipe and given off by the Platinum Refinery. The Absorption Tower absorbs it with oxygen in water into nitric acid, so part of the nitric acid in aqua regia comes back.
            """);
        text("ammonium-chloride", "Ammonium Chloride",
            "A white salt from ammonia and hydrochloric acid. Precipitates platinum out of solution.", """
            Made in the Chemical Reactor from ammonia and hydrochloric acid. It precipitates chloroplatinic acid into ammonium hexachloroplatinate; heating that salt in the Blast Furnace gives half of it back.
            """);
    }

    @Override
    public void create(){
        ammonia = new Liquid("ammonia", Color.valueOf("c9e6f2")){{
            gas = true;
            flammability = 0.2f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};

        nitricAcid = new CorrosiveLiquid("nitric-acid", Color.valueOf("f0d98c")){{
            viscosity = 0.6f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};

        ammoniumNitrate = new Item("ammonium-nitrate", Color.valueOf("f2efe4")){{
            flammability = 0.2f;
            explosiveness = 0.8f;
            cost = 1f;
        }};

        nitrogenDioxide = new Liquid("nitrogen-dioxide", Color.valueOf("a8502a")){{
            gas = true;
            effect = StatusEffects.corroded;
            coolant = false;
        }};

        anfo = new Item("anfo", Color.valueOf("f0c9e2")){{
            flammability = 0.3f;
            explosiveness = 1.2f;
            cost = 1.2f;
        }};

        ammoniumChloride = new Item("ammonium-chloride", Color.valueOf("eceee8")){{
            cost = 0.8f;
        }};

        urea = new Item("urea", Color.valueOf("f4f4ee")){{
            cost = 0.9f;
        }};

        Chemistry.markToxic(nitrogenDioxide);
    }

    @Override
    public void research(Research r){
        r.after(Water.purifiedWater, ammonia);
        r.after(ammonia, nitricAcid);
        r.after(Petrochemicals.sulfur, ammoniumNitrate);
        r.after(ammoniumNitrate, anfo);
    }

    @Override
    public void menu(Menu m){
        m.after(Water.wastewater, ammonia);
        m.after(ammonia, nitricAcid);
        m.after(nitricAcid, nitrogenDioxide);
        m.after(Items.blastCompound, ammoniumNitrate, anfo, ammoniumChloride, urea);
    }
}
