package eclipse.content.materials.acids;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.materials.*;
import eclipse.content.materials.nitrogenchemistry.*;
import eclipse.content.materials.nuclear.*;
import eclipse.content.materials.water.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** The chlor-alkali process and acids: chlorine, sodium hydroxide, hydrochloric, sulfuric and nitric-hydrochloric acid, sulfur dioxide and acidic waste. */
public class Acids extends MaterialFamily{
    public static Liquid chlorine, sodiumHydroxide, hydrochloricAcid, sulfuricAcid, sulfurDioxide, aquaRegia, acidicWaste, spentSulfuricAcid, spentPickleLiquor;

    public Acids(){
        text("chlorine", "Chlorine",
            "A toxic, corrosive gas produced from brine. Combined with hydrogen to make hydrochloric acid. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            A toxic gas from the Electrolyzer. It becomes hydrochloric acid, the polymer catalyst, epoxy and titanium from sand.
            [scarlet]Corrosive:[] polymer conduits only.
            """);
        text("sodium-hydroxide", "Sodium Hydroxide",
            "A strong alkali from the chlor-alkali process. Neutralizes acidic waste. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            A strong alkali from the Electrolyzer. It neutralizes acidic waste, refines alumina, scrubs flue gas and makes soda ash for glass without lead.
            [scarlet]Corrosive.[]
            """);
        text("hydrochloric-acid", "Hydrochloric Acid",
            "A strong acid. Dissolves metals out of scrap. Corrosive to units. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            A strong acid made by burning hydrogen in chlorine. It dissolves metals out of scrap, purifies silicon and etches circuit boards.
            [scarlet]Corrosive:[] carry it only in polymer or ECLIPSE metal conduits.
            """);
        text("sulfuric-acid", "Sulfuric Acid",
            "The workhorse of heavy chemistry. Used as battery electrolyte. Corrosive to units. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            Sulfur burned in oxygen and absorbed in water. Batteries, metal leaching, fertilizer, the Mineral Separator and electrowinning use it. Its plant gives off waste heat you can recover.
            [scarlet]Corrosive.[]
            """);
        text("sulfur-dioxide", "Sulfur Dioxide",
            "A choking gas from burning sulfur. Absorbed with oxygen and water into sulfuric acid; also reduces gold.", """
            Burned from sulfur in the Sulfuric Acid Plant, recovered from flue gas in the Absorption Tower, and given off by the Claus process and by flared hydrogen sulfide. The Absorption Tower turns it into sulfuric acid; the Chemical Reactor uses it to reduce gold.
            [scarlet]Toxic:[] vented sulfur dioxide shows as a leak.
            """);
        text("aqua-regia", "Aqua Regia",
            "A mixture of hydrochloric and nitric acid, the only acid that dissolves platinum. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            Hydrochloric and nitric acid mixed; the only acid that dissolves platinum. The Platinum Refinery dissolves platinum ore and scrap in it.
            [scarlet]Corrosive.[]
            """);
        text("spent-sulfuric-acid", "Spent Sulfuric Acid",
            "Sulfuric acid that has done its job in leaching and electrowinning. Regenerated into sulfur dioxide, then fresh acid. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            What the Electrolyzer's leaching and electrowinning leave: about half the acid, the rest bound into the metal. The Sulfuric Acid Plant cracks it with a methane flame into sulfur dioxide, and the Absorption Tower turns that back into fresh acid. The Crystallizer turns it into fertilizer with ammonia, and the Acid Mortar fires it.
            [scarlet]Corrosive.[]
            """);
        text("spent-pickle-liquor", "Spent Pickle Liquor",
            "Iron chloride in water, from dissolving scrap in hydrochloric acid. Roasted back into hydrochloric acid and iron oxide. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            Scrap is mostly iron, and the Acid Leaching Vat's hydrochloric acid dissolves it: the iron chloride solution that leaves is spent pickle liquor, as steelworks call it. The Blast Furnace spray-roasts it into hydrochloric acid (most of it comes back) and iron oxide. The Crystallizer can make iron(III) chloride from it with chlorine, and the Acid Mortar fires it.
            [scarlet]Corrosive.[]
            """);
        text("acidic-waste", "Acidic Waste",
            "Spent acid from metal leaching. Must be neutralized or it will back up and stall production. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            Mixed spent acid from circuit etching, fuel reprocessing, gold refining and dissolving scrap in aqua regia. If it has nowhere to go, the machine that makes it stops. The Chemical Reactor neutralizes it into brine; Waste Recovery modules turn part of it back into acid. Sulfuric and hydrochloric acid leave as their own spent liquids, which can be recovered.
            [scarlet]Corrosive.[]
            """);
    }

    @Override
    public void create(){
        chlorine = new CorrosiveLiquid("chlorine", Color.valueOf("b6dc4c")){{
            gas = true;
            effect = StatusEffects.corroded;
            coolant = false;
        }};

        sodiumHydroxide = new CorrosiveLiquid("sodium-hydroxide", Color.valueOf("d8dff0")){{
            viscosity = 0.55f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};

        hydrochloricAcid = new CorrosiveLiquid("hydrochloric-acid", Color.valueOf("dfe882")){{
            viscosity = 0.5f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};

        sulfuricAcid = new CorrosiveLiquid("sulfuric-acid", Color.valueOf("e8b84a")){{
            viscosity = 0.7f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};

        aquaRegia = new CorrosiveLiquid("aqua-regia", Color.valueOf("e8873a")){{
            viscosity = 0.6f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};

        acidicWaste = new CorrosiveLiquid("acidic-waste", Color.valueOf("8f8a3a")){{
            viscosity = 0.75f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};

        sulfurDioxide = new Liquid("sulfur-dioxide", Color.valueOf("d8d07a")){{
            gas = true;
            effect = StatusEffects.corroded;
            coolant = false;
        }};

        spentSulfuricAcid = new CorrosiveLiquid("spent-sulfuric-acid", Color.valueOf("a8904a")){{
            viscosity = 0.7f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};

        spentPickleLiquor = new CorrosiveLiquid("spent-pickle-liquor", Color.valueOf("7a8a52")){{
            viscosity = 0.6f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};

        Chemistry.markToxic(chlorine, sulfurDioxide);
        Chemistry.markWaste(spentSulfuricAcid, spentPickleLiquor, acidicWaste);
    }

    @Override
    public void research(Research r){
        r.after(Water.brine, chlorine);
        r.after(Water.brine, sodiumHydroxide);
        r.after(chlorine, hydrochloricAcid);
        r.after(Water.purifiedWater, sulfuricAcid);
        r.after(NitrogenChemistry.nitricAcid, aquaRegia);
        r.after(Water.purifiedWater, acidicWaste);
    }

    @Override
    public void menu(Menu m){
        m.after(Nuclear.liquidSodium, chlorine);
        m.after(Water.brine, sodiumHydroxide);
        m.after(chlorine, hydrochloricAcid);
        m.after(hydrochloricAcid, sulfuricAcid);
        m.after(NitrogenChemistry.nitricAcid, aquaRegia);
        m.after(sulfuricAcid, sulfurDioxide, acidicWaste, spentSulfuricAcid, spentPickleLiquor);
    }
}
