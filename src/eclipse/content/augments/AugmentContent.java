package eclipse.content.augments;

import arc.func.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.*;
import eclipse.content.materials.acids.*;
import eclipse.systems.*;
import java.util.*;
import mindustry.*;
import mindustry.type.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.blocks.heat.*;
import mindustry.world.blocks.production.*;
import mindustry.world.consumers.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

/** Augmentation system: couplers, module assemblers and modules. */
public class AugmentContent{
    

    /** Hot machines whose waste heat can be recovered: heat producers, heat-driven machines and smelters. */
    public static final Fit hotMachines = new Fit("hot", b -> b instanceof HeatProducer || MachineIO.needsHeat(b)
        || Polish.smelters.contains(b)); //smelters, recorded by their original smelting smoke before Polish changes effects

    public static final Fit drills = new Fit("drills", b -> b instanceof Drill);

    public static final Fit turrets = new Fit("turrets", b -> b instanceof Turret);

    /** Chemical machines: crafters that consume or produce liquids (vanilla and ECLIPSE). */
    public static final Fit chemicalMachines = new Fit("chemical", b -> b instanceof GenericCrafter && b.hasLiquids);

    /** Heat-driven machines. */
    public static final Fit heatConsumers = new Fit("heat", MachineIO::needsHeat);

    public static final Fit pressurized = new Fit("pressurized", b -> b instanceof Chemistry.Machine c && c.usesPressure());

    public static final Fit catalytic = new Fit("catalytic", b -> b instanceof Chemistry.Machine c && c.usesCatalyst());

    /** Crafters with a product liquid (waste is not a product). */
    public static final Fit liquidProducers = new Fit("liquid-producers", b -> b instanceof RecipeCrafter rc ? rc.recipes.contains(r -> AugmentationCoupler.primaryLiquid(r.liquidOutputs) != null)
        : b instanceof GenericCrafter g && AugmentationCoupler.primaryLiquid(g.outputLiquids) != null);

    /** Machines that turn an acid into acidic waste (Chemistry recovers it inside the machine, as the waste is made). */
    public static final Fit wasteProducers = new Fit("waste-producers", b -> b instanceof Chemistry.Machine c && c.makesWaste());

    /** Machines with item output per cycle: item crafters (vanilla and ECLIPSE) and drills. */
    public static final Fit itemProducers = new Fit("item-producers", b ->
        (b instanceof GenericCrafter g && g.outputItems != null) || b instanceof Drill);

    /** Crafters that consume items each cycle. */
    public static final Fit itemConsumers = new Fit("item-consumers", b ->
        b instanceof RecipeCrafter || (b instanceof GenericCrafter && b.findConsumer(c -> c instanceof ConsumeItems) != null));

    /** Machines that make things: crafters (vanilla and ECLIPSE), separators, drills and solid pumps. */
    public static final Fit producers = new Fit("production", b ->
        b instanceof GenericCrafter || b instanceof Separator || b instanceof Drill || b instanceof SolidPump);

    /** Machines with a normal (non-battery) power draw. */
    public static final Fit powered = new Fit("powered", b ->
        b.consPower != null && !b.consPower.buffered && !(b instanceof AugmentationCoupler));

    /** Runs once the module families exist: acidic waste for Waste Recovery, and a component in every module's recipe. */
    public static void load(){
        AugmentationCoupler.wasteLiquids.addAll(Acids.acidicWaste, Acids.spentSulfuricAcid, Acids.spentPickleLiquor);

        //mechanical components by tier: gears (I), titanium gears (II), precision components (III), experimental cores (IV)
        for(Item item : Vars.content.items()){
            if(!(item instanceof AugmentModule m)) continue;
            Item part = m.tier <= 1 ? copperGear : m.tier == 2 ? titaniumGear : m.tier == 3 ? precisionComponent : experimentalCore;
            int amount = m.tier <= 1 ? 4 : m.tier == 2 ? 3 : m.tier == 3 ? 2 : 1;
            ItemStack[] r = Arrays.copyOf(m.recipe, m.recipe.length + 1);
            r[r.length - 1] = new ItemStack(part, amount);
            m.recipe = r;
        }
    }

    //parameters must not share names with AugmentModule fields, or the initializer blocks below assign fields to themselves

    /** A chemical module; `setup` sets its effect and compatibility. */
    public static AugmentModule chemical(String family, int t, float flatCost, float time, ItemStack[] inputs, Cons<AugmentModule> setup){
        return module(family + "-" + t, ModuleCategory.chemical, t, flatCost, time, inputs, setup);
    }

    /** Any module; `setup` sets its effect and compatibility. (Parameter names deliberately differ from AugmentModule fields.) */
    public static AugmentModule module(String id, ModuleCategory cat, int t, float flatCost, float time, ItemStack[] inputs, Cons<AugmentModule> setup){
        AugmentModule m = new AugmentModule(id, cat){{
            tier = t;
            flatPowerCost = flatCost;
            craftTime = time;
            recipe = inputs;
            cost = 1f + t;
        }};
        setup.get(m);
        return m;
    }

}
