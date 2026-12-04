package eclipse.content.machines;

import arc.math.*;
import mindustry.world.blocks.heat.*;
import mindustry.world.blocks.power.*;

/**
 * Oxygen-enriched combustion: burners that take oxygen as an optional input, {@code consumeLiquid(oxygen, amount).boost()},
 * give {@link #boost} times the power or heat on the same fuel while it lasts.
 */
public class OxygenBoost{
    public static final float boost = 1.25f;

    /** Output multiplier for how much of its oxygen a burner has (0-1). */
    static float scale(float oxygen){
        return 1f + (boost - 1f) * oxygen;
    }

    public static class Generator extends ConsumeGenerator{
        public Generator(String name){
            super(name);
        }

        public class OxygenGeneratorBuild extends ConsumeGeneratorBuild{
            @Override
            public void updateTile(){
                super.updateTile();
                productionEfficiency *= scale(optionalEfficiency);
            }
        }
    }

    public static class Heater extends HeatProducer{
        public Heater(String name){
            super(name);
        }

        public class OxygenHeaterBuild extends HeatProducerBuild{
            @Override
            public void updateTile(){
                float before = heat;
                super.updateTile();
                heat = Mathf.approachDelta(before, heatOutput * efficiency * scale(optionalEfficiency), warmupRate * delta());
            }
        }
    }
}
