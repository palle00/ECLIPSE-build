package eclipse.content.materials.gold;

import arc.graphics.*;
import eclipse.content.materials.*;
import eclipse.content.materials.platinum.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

/** Gold: its ore, the any-map heavy concentrate, the aqua regia route through chloroauric acid, and the metal. */
public class Gold extends MaterialFamily{
    public static Item goldBearingQuartz, heavyConcentrate, gold;
    public static Liquid chloroauricAcid;
    public static Block oreGold;

    public Gold(){
        text("gold-bearing-quartz", "Gold-Bearing Quartz",
            "Quartz veined with gold. Crushed for its coarse gold, or dissolved in aqua regia for all of it.", """
            What the gold veins drop: white quartz with gold in it, one gold's worth per ore. The Ore Crusher frees only the coarse gold (1 gold per 2 ore). The Platinum Refinery dissolves all of it in aqua regia into chloroauric acid, and the Chemical Reactor reduces that with sulfur dioxide: 2 gold per 2 ore, at the cost of the acid, the sulfur dioxide and two machines.
            """);
        text("heavy-concentrate", "Heavy Concentrate",
            "The heavy metals the Ore Washer separates out of crushed scrap: gold and the platinum metals, on any map.", """
            The heaviest fraction of washed crushed ore, sorted out by the Ore Washer: a little gold, palladium and platinum in every unit. The quick way, the Platinum Refinery leaches just the gold out (into chloroauric acid); the full way, it dissolves everything into a precious-metal solution, which the Solvent Extraction Unit parts into gold, palladium and platinum.
            """);
        text("gold", "Gold",
            "A soft, perfectly conductive metal that never corrodes. Bond wire in microchips and contacts in military electronics.", """
            From gold-bearing quartz, from heavy concentrate washed out of scrap, and from anode slime. Microchips made with gold bond wire come out two at a time in the Chip Fabricator, and the Jammer, the Military Augmentation Interface and the Rapid Fire Controller III use gold contacts.
            """);
        text("chloroauric-acid", "Chloroauric Acid",
            "Gold dissolved in aqua regia. Reduced to gold with sulfur dioxide. [scarlet]Corrodes ordinary liquid blocks; use polymer conduits and tanks.[]", """
            The Platinum Refinery's product from gold-bearing quartz or heavy concentrate. The Chemical Reactor reduces it with sulfur dioxide into gold; the acids left over leave as acidic waste.
            [scarlet]Corrosive.[]
            """);
        text("ore-gold", "Gold Ore",
            "", """
            Gold-bearing quartz: veins at middle distance from the starting core.
            """);
    }

    @Override
    public void create(){
        gold = new Item("gold", Color.valueOf("f2c037")){{ cost = 1.5f; }};
        goldBearingQuartz = new Item("gold-bearing-quartz", Color.valueOf("e8e4dc")){{ hardness = 3; cost = 0.9f; }};
        heavyConcentrate = new Item("heavy-concentrate", Color.valueOf("4a4650")){{ cost = 1f; }};
        chloroauricAcid = new CorrosiveLiquid("chloroauric-acid", Color.valueOf("e8b020")){{
            viscosity = 0.6f;
            effect = StatusEffects.corroded;
            coolant = false;
        }};
        oreGold = new OreBlock("ore-gold", goldBearingQuartz);
        mineral(goldBearingQuartz, gold, 1); //crushing frees only the coarse gold
        vein(oreGold, 18f, 0.88f, 0.84f, 0.25f);
    }

    @Override
    public void research(Research r){
        r.after(Platinum.platinum, gold);
    }

    @Override
    public void menu(Menu m){
        m.after(Platinum.cooperite, goldBearingQuartz, heavyConcentrate);
        m.after(Platinum.platinum, gold);
        m.after(Platinum.chloroplatinicAcid, chloroauricAcid);
        m.after(Platinum.oreCooperite, oreGold);
    }
}
