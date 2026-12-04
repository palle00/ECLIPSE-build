package eclipse.content.materials.platinum;

import arc.graphics.*;
import eclipse.content.materials.*;
import eclipse.content.materials.acids.*;
import eclipse.content.materials.machineparts.*;
import eclipse.content.materials.molybdenum.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.content.materials.platinum.Platinum.*;

/** Platinum: its three ores, the refining chain through chloroplatinic acid, and the metal. */
public class Platinum extends MaterialFamily{
    public static Item nativePlatinum, isoferroplatinum, cooperite, ammoniumHexachloroplatinate, ferricChloride, platinum;
    public static Liquid chloroplatinicAcid;
    public static Block orePlatinum, oreIsoferroplatinum, oreCooperite;

    public Platinum(){
        text("native-platinum", "Native Platinum",
            "Platinum grains as they occur in nature, nearly pure. Processed into platinum.", """
            Platinum grains as nature leaves them, what the native platinum veins drop. Crush it in the Ore Crusher (1 platinum per ore), or refine it: dissolve it in aqua regia in the Platinum Refinery (2.5 per ore through the full chain, see Platinum).
            """);
        text("isoferroplatinum", "Isoferroplatinum",
            "A platinum-iron alloy mineral (Pt3Fe). Processed into platinum.", """
            Platinum alloyed with iron, what the isoferroplatinum veins drop. Leach it in sulfuric acid in the Electrolyzer (2 platinum per ore), or dissolve it in aqua regia in the Platinum Refinery (2.5 per ore through the full chain); the iron leaves as iron(III) chloride.
            """);
        text("cooperite", "Cooperite",
            "Platinum sulfide (PtS), found with nickel deposits. Processed into platinum.", """
            Platinum sulfide, what the cooperite veins drop. Float it in the Flotation Cell with water (1.5 platinum per ore, with nickel), or dissolve it in aqua regia in the Platinum Refinery (2.5 per ore through the full chain); the sulfur leaves as sulfuric acid.
            """);
        text("chloroplatinic-acid", "Chloroplatinic Acid",
            "Platinum dissolved in aqua regia. Precipitated with ammonium chloride. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            What the Platinum Refinery makes from platinum ore and aqua regia. The Chemical Reactor precipitates it with ammonium chloride into ammonium hexachloroplatinate.
            [scarlet]Corrosive.[]
            """);
        text("ammonium-hexachloroplatinate", "Ammonium Hexachloroplatinate",
            "A yellow platinum salt. Heated, it breaks down into pure platinum sponge.", """
            Precipitated in the Chemical Reactor from chloroplatinic acid and ammonium chloride. The Blast Furnace heats it into platinum sponge (5 platinum from 2), giving back some ammonium chloride, and hydrochloric acid and nitrogen you can collect or let vent.
            """);
        text("ferric-chloride", "Iron(III) Chloride",
            "The iron left over when isoferroplatinum is dissolved. Roasted back into hydrochloric acid.", """
            A byproduct of dissolving isoferroplatinum in the Platinum Refinery. The Blast Furnace roasts it with water back into hydrochloric acid, as steelworks regenerate their pickling acid.
            """);
        text("platinum", "Platinum",
            "A rare, inert precious metal. An outstanding catalyst.", """
            The rarest metal. Three ores carry it, all far from the core: native platinum, isoferroplatinum and cooperite. Each has a quick route (Ore Crusher, Electrolyzer or Flotation Cell), and all three can be refined the long way for the best yield:

            1. The [accent]Platinum Refinery[] dissolves the ore in aqua regia into chloroplatinic acid. Nitrogen dioxide comes off, and iron(III) chloride or sulfuric acid, depending on the ore.
            2. The [accent]Chemical Reactor[] precipitates the acid with ammonium chloride into ammonium hexachloroplatinate.
            3. The [accent]Blast Furnace[] heats the salt into platinum sponge: 2.5 platinum per ore.

            The refinery also dissolves trace platinum out of scrap, and the Ore Washer finds a little.

            Platinum is a catalyst (it doubles the Pressure Reactor's speed and drives the Chemical Synthesis Complex) and goes into experimental cores and legendary modules.
            """);
        text("ore-platinum", "Native Platinum Ore",
            "", """
            Native platinum: small veins very far from the starting core.
            """);
        text("ore-isoferroplatinum", "Isoferroplatinum Ore",
            "", """
            Isoferroplatinum: small veins very far from the starting core.
            """);
        text("ore-cooperite", "Cooperite Ore",
            "", """
            Cooperite: small veins far from the starting core, a little more common than the other platinum ores.
            """);
    }

    @Override
    public void create(){
        platinum = new Item("platinum", Color.valueOf("e4e6ea")){{
            hardness = 4;
            cost = 1.8f;
        }};

        nativePlatinum = new Item("native-platinum", Color.valueOf("d6d9de")){{ hardness = platinum.hardness; cost = platinum.cost * 0.6f; }};
        isoferroplatinum = new Item("isoferroplatinum", Color.valueOf("a8a49c")){{ hardness = platinum.hardness; cost = platinum.cost * 0.6f; }};
        cooperite = new Item("cooperite", Color.valueOf("8c8e86")){{ hardness = platinum.hardness; cost = platinum.cost * 0.6f; }};
        ammoniumHexachloroplatinate = new Item("ammonium-hexachloroplatinate", Color.valueOf("f0d24a")){{ cost = platinum.cost; }};
        ferricChloride = new Item("ferric-chloride", Color.valueOf("8a5a2e")){{ cost = 0.5f; }};

        chloroplatinicAcid = new CorrosiveLiquid("chloroplatinic-acid", Color.valueOf("c43c2c")){{
            viscosity = 0.6f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};

        //the 1.1 platinum ore keeps its name, so existing maps keep their veins
        orePlatinum = new OreBlock("ore-platinum", nativePlatinum);
        oreIsoferroplatinum = new OreBlock("ore-isoferroplatinum", isoferroplatinum);
        oreCooperite = new OreBlock("ore-cooperite", cooperite);
        mineral(nativePlatinum, platinum);
        //iron alloy and sulfide: only aqua regia gets their platinum out
        chemistryOnly(isoferroplatinum, platinum);
        chemistryOnly(cooperite, platinum);
        vein(orePlatinum, 16f, 0.89f, 0.84f, 0.45f);
        vein(oreIsoferroplatinum, 16f, 0.89f, 0.84f, 0.45f);
        vein(oreCooperite, 18f, 0.88f, 0.84f, 0.40f);
    }

    @Override
    public void research(Research r){
        r.after(Items.tungsten, platinum);
    }

    @Override
    public void menu(Menu m){
        m.after(Molybdenum.molybdenite, nativePlatinum, isoferroplatinum, cooperite);
        m.after(MachineParts.heatingCoil, platinum, ammoniumHexachloroplatinate, ferricChloride);
        m.after(Acids.aquaRegia, chloroplatinicAcid);
        m.after(Molybdenum.oreMolybdenum, orePlatinum, oreIsoferroplatinum, oreCooperite);
    }
}
