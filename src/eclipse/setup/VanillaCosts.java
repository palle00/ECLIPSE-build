package eclipse.setup;

import arc.struct.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.consumers.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

/**
 * Components in the build costs of a few late vanilla buildings. The Laser Drill has none: it brings the titanium the
 * component machines are built from. Research costs stay vanilla, so the campaign can't
 * soft-lock. Each component's producer only needs earlier components to build (checked by the test).
 * Also the power price of vanilla Erekir's Electric Heater, so heat made from power is never worth more than it costs.
 * A game with the "Vanilla building costs" setting has none of this ({@link #useVanilla}, see
 * {@link eclipse.systems.VanillaRules}).
 */
public class VanillaCosts{
    /** 3 heat for 225/s, as ECLIPSE's heater (75/s per heat): a boiler and steam turbine give back about 73/s per heat. */
    static final float heaterPower = 225f / 60f;
    static float vanillaHeaterPower;
    static final Seq<Cost> changed = new Seq<>();

    record Cost(Block block, ItemStack[] vanilla, ItemStack[] ours){}

    public static void load(){
        vanillaHeaterPower = Blocks.electricHeater.<ConsumePower>findConsumer(c -> c instanceof ConsumePower).usage;
        Blocks.electricHeater.consumePower(heaterPower);
        addCost(Blocks.blastDrill, industrialBearing, 20, titaniumGear, 20);
        addCost(Blocks.thoriumReactor, pressureCasing, 20, superalloyFrame, 10);
        addCost(Blocks.impactReactor, superalloyFrame, 20, experimentalCore, 10, alnicoMagnet, 20);
        addCost(Blocks.largeSolarPanel, precisionComponent, 5);
    }

    static void addCost(Block block, Object... extra){
        Seq<ItemStack> cost = new Seq<>(block.requirements);
        cost.addAll(with(extra));
        Cost change = new Cost(block, block.requirements, cost.toArray(ItemStack.class));
        changed.add(change);
        block.requirements = change.ours;
    }

    /** Puts the game's own costs in place (true) or ECLIPSE's. What a map's own data patch has changed stays as it is. */
    public static void useVanilla(boolean vanilla){
        for(Cost c : changed){
            if(c.block.requirements != (vanilla ? c.ours : c.vanilla)) continue;
            c.block.requirements = vanilla ? c.vanilla : c.ours;
            //as the game works it out from the cost when the block is initialized
            float time = 0f;
            for(ItemStack stack : c.block.requirements) time += stack.amount * stack.item.cost;
            c.block.buildTime = time * c.block.buildCostMultiplier;
        }
        ConsumePower heater = Blocks.electricHeater.consPower;
        if(heater.usage == (vanilla ? heaterPower : vanillaHeaterPower)) heater.usage = vanilla ? vanillaHeaterPower : heaterPower;
    }
}
