package eclipse.content.machines;

import eclipse.content.augments.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.consumers.*;

/**
 * A cryogenic coolant input (liquid nitrogen for superconductors). While a Superconducting Busbar is coupled to the
 * machine it counts as satisfied and takes nothing: the busbar's superconductor doesn't need cooling.
 */
public class ConsumeCryogen extends ConsumeLiquid{
    public ConsumeCryogen(Liquid liquid, float amount){
        super(liquid, amount);
    }

    static boolean free(Building b){
        return Augmentation.effects(b).cryoFree;
    }

    @Override
    public void update(Building build){
        if(!free(build)) super.update(build);
    }

    @Override
    public float efficiency(Building build){
        return free(build) ? 1f : super.efficiency(build);
    }
}
