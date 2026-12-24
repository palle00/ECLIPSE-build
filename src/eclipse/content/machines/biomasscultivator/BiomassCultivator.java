package eclipse.content.machines.biomasscultivator;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.pressurereactor.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;
import mindustry.world.meta.*;

import static eclipse.content.materials.biology.Biology.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class BiomassCultivator extends Machine{
    public static Block biomassCultivator;

    public BiomassCultivator(){
        name = "Biomass Cultivator";
        description = "Grows biomass under artificial light from purified water and fertilizer. Works on any ground.";
        kind = Kind.bio;
        wiki = """
            Grows biomass from purified water and fertilizer under artificial light. Works anywhere, faster on moss and spore moss.
            """;
    }

    @Override
    public Block create(){
        return biomassCultivator = new AttributeCrafter("biomass-cultivator"){{
            attribute = Attribute.spores;
            baseEfficiency = 1f;
            boostScale = 0.25f;
            maxBoost = 0.5f;
            requirements(Category.production, with(Items.copper, 40, Items.lead, 40, Items.silicon, 20, Items.metaglass, 30, copperGear, 10));
            size = 2;
            health = 260;
            liquidCapacity = 30f;
            itemCapacity = 10;
            craftTime = 120f;
            consumeItem(fertilizer, 1);
            consumeLiquid(purifiedWater, 6f / 60f);
            consumePower(0.6f);
            outputItem = new ItemStack(biomass, 3);
            //one round of the arm: 80 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 80; interval = 3f; sine = false; }},
                new DrawGlowRegion("-lights"){{ color = Color.valueOf("f0c8ff"); alpha = 0.9f; glowScale = 12f; glowIntensity = 0.3f; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return PressureReactor.pressureReactor;
    }

    @Override
    public Content menuAfter(){
        return Blocks.cultivator;
    }
}
