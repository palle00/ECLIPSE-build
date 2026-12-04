package eclipse.content.materials.beryllium;

import arc.graphics.*;
import eclipse.content.materials.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Beryllium's mineral (beryl) and its refining intermediates; the metal is vanilla's. */
public class Beryllium extends MaterialFamily{
    public static Item beryl, berylliumHydroxide;
    public static Liquid berylliumSulfateSolution;

    public Beryllium(){
        text("beryl", "Beryl",
            "Beryllium aluminium silicate, what beryllium ore is mined as. Refined into beryllium in the Ore Crusher, and with more beryllium per ore in the refining line.", """
            Beryllium aluminium silicate: every drill on beryllium ore or walls mines this, not beryllium. Refine it for metal:
            - [accent]Ore Crusher[]: 1 beryllium per ore, anywhere.
            - [accent]Flotation Cell[] (tier I): 1.25 per ore, with water.
            - [accent]Electric Furnace[] (tier II): 1.5 per ore, with graphite; the silica leaves as sand.
            - [accent]Acid Leaching Vat[] (sulfuric acid), [accent]Crystallizer[] (ammonia) and [accent]Blast Furnace[] (magnesium): 2.5 per ore, with fertilizer on the side.
            """);
        wiki(Items.beryllium, """
            Never mined as it is: its ore gives beryl, which you refine into beryllium. The Ore Crusher does it one for one on power.

            !tip More beryllium from the same drills|Refining further gets more metal per ore: up to 2.5 per ore through sulfuric acid and ammonia. See the Ores and Metals guide.
            """);
        text("beryllium-sulfate-solution", "Beryllium Sulfate Solution",
            "Beryl dissolved in sulfuric acid. Ammonia precipitates beryllium hydroxide out of it.", """
            Beryl leached with sulfuric acid in the Acid Leaching Vat; the silica stays behind as sand. Ammonia in the Crystallizer precipitates beryllium hydroxide, and the sulfate leaves as ammonium sulfate fertilizer.
            """);
        text("beryllium-hydroxide", "Beryllium Hydroxide",
            "White beryllium hydroxide. Reduced to beryllium with magnesium.", """
            Precipitated from beryllium sulfate solution with ammonia. The Blast Furnace reduces it with magnesium, a simplified version of the real fluoride route (fluorine isn't in the game).
            """);
    }

    @Override
    public void create(){
        beryl = new Item("beryl", Color.valueOf("86c4aa")){{ hardness = Items.beryllium.hardness; cost = Items.beryllium.cost * 0.6f; }};
        mineral(beryl, Items.beryllium);
        berylliumHydroxide = new Item("beryllium-hydroxide", Color.valueOf("e4eef0")){{ cost = 1f; }};
        berylliumSulfateSolution = new CorrosiveLiquid("beryllium-sulfate-solution", Color.valueOf("a9d6cc")){{
            effect = StatusEffects.corroded;
            coolant = false;
        }};
    }
}
