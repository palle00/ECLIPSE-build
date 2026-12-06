package eclipse.content.transport.polymerliquidblocks;

import arc.util.*;
import mindustry.world.blocks.liquid.*;

/** A conduit that never spills at an open end and seals its own damage, healing {@link #healPerSecond} of its health each second. */
public class SelfSealingConduit extends Conduit{
    public float healPerSecond = 0.01f;

    public SelfSealingConduit(String name){
        super(name);
        leaks = false;
    }

    public class SealingBuild extends ConduitBuild{
        @Override
        public void updateTile(){
            super.updateTile();
            if(damaged()) heal(maxHealth * healPerSecond / 60f * Time.delta);
        }
    }
}
