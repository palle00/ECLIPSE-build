package eclipse.content.materials.glass;

import arc.graphics.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;

/** Hot glass from the furnaces, reinforced glass and the soda ash flux. */
public class Glass extends MaterialFamily{
    public static Item hotMetaglass, hotReinforcedGlass, reinforcedGlass, sodaAsh;

    public Glass(){
        text("hot-metaglass", "Hot Metaglass",
            "Soda-lime glass fresh from the blast furnace. Cool it in a vacuum freezer before use.", """
            Metaglass from the Blast Furnace, too hot to use. A Vacuum Freezer cools it (tier II power).
            """);
        text("hot-reinforced-glass", "Hot Reinforced Glass",
            "Reinforced glass fresh from the glass kiln. Cool it in a vacuum freezer before use.", """
            Reinforced glass from the Blast Furnace, too hot to use. A Vacuum Freezer cools it (tier II power).
            """);
        text("reinforced-glass", "Reinforced Glass",
            "Metaglass fused with a titanium mesh. Withstands high pressure and extreme cold.", """
            Metaglass fused around a titanium mesh in the Blast Furnace, which needs heat. It withstands pressure and deep cold, so cryogenic and high-pressure equipment is built with it.
            """);
        text("soda-ash", "Soda Ash",
            "Sodium carbonate: sodium hydroxide carbonated with captured carbon dioxide. The flux of soda-lime glass, and the precipitant for lithium.", """
            Sodium carbonate, made in the Absorption Tower from sodium hydroxide and carbon dioxide (2 NaOH + CO2). Real glassmaking melts sand with soda ash, and real brine lithium is precipitated as lithium carbonate with it: the Blast Furnace and the Lithium Extractor use it. A good home for the CO2 from the gas separator, the fermenter and the arc furnace.
            """);
    }

    @Override
    public void create(){
        hotMetaglass = new Item("hot-metaglass", Color.valueOf("ffc89a")){{
            cost = 1.5f;
        }};

        hotReinforcedGlass = new Item("hot-reinforced-glass", Color.valueOf("f0aa7a")){{
            cost = 1.2f;
        }};

        reinforcedGlass = new Item("reinforced-glass", Color.valueOf("9fc7d6")){{
            cost = 1.2f;
        }};

        sodaAsh = new Item("soda-ash", Color.valueOf("f2f0ea")){{ cost = 0.6f; }};
    }

    @Override
    public void research(Research r){
        r.after(Items.metaglass, reinforcedGlass);
    }

    @Override
    public void menu(Menu m){
        m.after(Items.metaglass, hotMetaglass);
        m.after(hotMetaglass, hotReinforcedGlass);
        m.after(hotReinforcedGlass, reinforcedGlass);
        m.after(Items.sand, sodaAsh);
    }
}
