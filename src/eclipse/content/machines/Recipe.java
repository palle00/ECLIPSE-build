package eclipse.content.machines;

import arc.*;
import arc.util.*;
import eclipse.content.augments.*;
import eclipse.content.materials.*;
import eclipse.content.materials.acids.*;
import eclipse.content.materials.nitrogenchemistry.*;
import eclipse.qol.production.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;

import static mindustry.Vars.*;

/**
 * One recipe of a universal machine ({@link RecipeCrafter}): its power tier, time, inputs and outputs, and the optional
 * liquids, heat, heat output, catalyst, filter, pressure and output sides, set with the builder methods.
 */
public class Recipe{
    /** The recipe a universal machine's job was read from ({@link RecipeCrafter#jobs}), or null for a fixed crafter's job. */
    public static @Nullable Recipe of(MachineIO job){
        return job.recipe instanceof Recipe r ? r : null;
    }

    public final int tier;
    /** Ticks per craft at overclock 0. */
    public final float time;
    public final ItemStack[] inputs, outputs;
    /** Liquids per tick at overclock 0. */
    public LiquidStack[] liquidInputs = {}, liquidOutputs = {};
    /** Heat needed from adjacent heaters (0: none). Below it the machine stops. */
    public float heat;
    /**
     * Heat scales the speed instead of being a threshold (set by {@link #heat(float, float)}, as a vanilla heat crafter):
     * below {@link #heat} the recipe runs slower in proportion, above it faster, up to {@link #maxHeatBoost} times.
     */
    public boolean heatScales;
    public float maxHeatBoost = 1f;
    /** Side each liquid output leaves from (0 front, 1 left, 2 back, 3 right; -1 any), by output index. */
    public int[] liquidSides = {};
    /** Heat sent out of the machine's front while the recipe runs (0: none). Unused heat is lost. */
    public float heatOut;
    /** An item that must be in the machine and is used up once every {@link #craftsPerCatalyst} crafts. */
    public @Nullable Item catalyst;
    public int craftsPerCatalyst = 10;
    /** What a worn-out catalyst leaves the machine as (null: nothing). */
    public @Nullable Item spentCatalyst;
    /** What poisons this recipe's catalyst (it lasts half as long), shown before the recipe is picked and while it runs; null: nothing. */
    public @Nullable UnlockableContent poisonedBy;
    /** An optional item that makes the recipe {@link #filterBoost} times faster while it is in the machine, used up once every {@link #craftsPerFilter} crafts. */
    public @Nullable Item filter;
    public int craftsPerFilter = 10;
    public float filterBoost = 1f;
    /** Operating pressure (fraction of maximum) to reach with power before the recipe runs; 0: none. */
    public float pressure;
    /** Liquid outputs are vented when nothing takes them (exhaust gases), instead of stopping the machine. */
    public boolean vented, discharge;
    /** A milestone the team reaches with its first craft of this recipe (see {@link eclipse.systems.Milestones}), or null. */
    public @Nullable String milestone;
    /** Runs only once the team has crafted a milestone recipe of the same name elsewhere (see {@link #learned()}). */
    public boolean learned;
    /** Made from Erekir's own materials: offered only on Erekir (see {@link #erekir()}). */
    public boolean erekir;
    /** Single liquid outputs vented that way (see {@link #vented(Liquid...)}); the others still stop the machine when full. */
    public Liquid[] ventedLiquids = {};
    /** Names the recipe instead of its first output (see {@link #named}). */
    public @Nullable UnlockableContent name;

    public Recipe(int tier, float time, ItemStack[] inputs, ItemStack[] outputs){
        //tier 0 is for machines that run without power (RecipeCrafter.powered)
        if(tier < 0 || tier > RecipeCrafter.maxTier) throw new IllegalArgumentException("recipe tier must be 0-" + RecipeCrafter.maxTier + ", got " + tier);
        this.tier = tier;
        this.time = time;
        this.inputs = inputs;
        this.outputs = outputs;
    }

    /** "Tier, power, heat, pressure": what the recipe needs besides its inputs, in one line. */
    public String summary(){
        return Core.bundle.format("eclipse-recipe.tier", RecipeCrafter.roman(tier), Strings.autoFixed(power() * 60f, 1))
            + (heat > 0f ? ", " + Core.bundle.format("eclipse-recipe.heat", Strings.autoFixed(heat, 1)) : "")
            + (pressure > 0f ? ", " + Core.bundle.format("eclipse-recipe.pressure", (int)(pressure * 100)) : "")
            + (heatOut > 0f ? ", " + Core.bundle.format("eclipse-recipe.heat-out", Strings.autoFixed(heatOut, 1)) : "");
    }

    /** Needs one {@code item} in the machine, used up once every {@code crafts} crafts. */
    public Recipe catalyst(Item item, int crafts){
        catalyst = item;
        craftsPerCatalyst = crafts;
        return this;
    }

    /** As {@link #catalyst(Item, int)}; the worn-out catalyst leaves as {@code spent}, to be regenerated or recycled. */
    public Recipe catalyst(Item item, int crafts, Item spent){
        spentCatalyst = spent;
        return catalyst(item, crafts);
    }

    /** The catalyst is poisoned by {@code cause} (the recipe's {@code crafts} should already be halved): said in the picker and the status. */
    public Recipe poisoned(UnlockableContent cause){
        poisonedBy = cause;
        return this;
    }

    /** Runs {@code boost} times faster while {@code item} is in the machine, using one up every {@code crafts} crafts; runs normally without it. */
    public Recipe filter(Item item, int crafts, float boost){
        filter = item;
        craftsPerFilter = crafts;
        filterBoost = boost;
        return this;
    }

    /** Sends this much heat out of the machine's front while it runs, as a heater does. */
    public Recipe heatOut(float amount){
        heatOut = amount;
        return this;
    }

    /** The first craft reaches this milestone (bundle key eclipse-milestone.&lt;id&gt;). */
    public Recipe milestone(String id){
        milestone = id;
        return this;
    }

    /**
     * Runs only after the team has crafted a milestone recipe named the same (by {@link #named}) in another machine: the
     * Ore Processing Complex refines a mineral once the team has refined it by its top route.
     */
    public Recipe learned(){
        learned = true;
        return this;
    }

    /**
     * Made from Erekir's own materials (beryllium, oxide, ozone): offered only on Erekir and on maps open to every planet.
     * Elsewhere the product must come from another recipe, and a machine already set to it keeps running it.
     */
    public Recipe erekir(){
        erekir = true;
        return this;
    }

    /** Offered on the loaded map: an {@link #erekir()} recipe only on Erekir (always outside a game). */
    public boolean onThisPlanet(){
        Planet p = state.rules.planet;
        return !erekir || !state.isGame() || p == null || p == Planets.erekir || p == Planets.sun;
    }

    /** The per-team record a milestone recipe leaves, which {@link #learned()} recipes of the same name wait for. */
    public String route(){
        return "route-" + output().name;
    }

    /** Every craft throws something away (flared gas, neutralized waste): it counts as discharge for the zero-discharge milestone. */
    public Recipe discharge(){
        discharge = true;
        return this;
    }

    /** The liquid outputs are exhaust: vented when nothing takes them, so they never stop the machine. */
    public Recipe vented(){
        vented = true;
        return this;
    }

    /** Only these liquid outputs are vented when nothing takes them (a toxic byproduct beside a product that must be collected). */
    public Recipe vented(Liquid... liquids){
        ventedLiquids = liquids;
        return this;
    }

    /** It takes a waste or a spent catalyst and isn't disposal: what it makes counts as recovered in the production panel. */
    public boolean recovers(){
        return !discharge && (Structs.contains(inputs, s -> Chemistry.waste(s.item)) || Structs.contains(liquidInputs, s -> Chemistry.waste(s.liquid)));
    }

    /** Whether this output is vented when full instead of stopping the machine. */
    public boolean vents(Liquid liquid){
        return vented || Structs.contains(ventedLiquids, liquid);
    }

    /** Names the recipe by this content (usually its input) when two recipes of the machine share a first output. */
    public Recipe named(UnlockableContent content){
        name = content;
        return this;
    }

    /** Must reach this pressure (fraction of maximum, built up with power) before it runs. */
    public Recipe pressure(float level){
        pressure = level;
        return this;
    }

    /** Fixed sides for the liquid outputs, in output order (0 front, 1 left, 2 back, 3 right). */
    public Recipe sides(int... dirs){
        liquidSides = dirs;
        return this;
    }

    public int sideOf(int liquidOutput){
        return liquidOutput < liquidSides.length ? liquidSides[liquidOutput] : -1;
    }

    /** Whether a liquid output leaves through this side (0 front, 1 left, 2 back, 3 right). */
    public boolean liquidLeaves(int side){
        for(int i = 0; i < liquidOutputs.length; i++) if(sideOf(i) == -1 || sideOf(i) == side) return true;
        return false;
    }

    /** Needs this much heat from adjacent heaters; the machine stops below it. */
    public Recipe heat(float amount){
        heat = amount;
        return this;
    }

    /** Runs at {@code heat / amount} speed, as a vanilla heat crafter: slower with less heat, faster with more, up to {@code maxBoost} times. */
    public Recipe heat(float amount, float maxBoost){
        heatScales = true;
        maxHeatBoost = maxBoost;
        return heat(amount);
    }

    /** Liquid inputs as liquid/amount-per-tick pairs. */
    public Recipe liquidsIn(Object... stacks){
        liquidInputs = LiquidStack.with(stacks);
        return this;
    }

    /** Liquid outputs as liquid/amount-per-tick pairs. */
    public Recipe liquidsOut(Object... stacks){
        liquidOutputs = LiquidStack.with(stacks);
        return this;
    }

    /** It consumes an acid (hydrochloric, sulfuric, nitric or aqua regia). */
    public boolean usesAcid(){
        return Structs.contains(liquidInputs, s -> s.liquid == Acids.hydrochloricAcid || s.liquid == Acids.sulfuricAcid
            || s.liquid == Acids.aquaRegia || s.liquid == NitrogenChemistry.nitricAcid);
    }

    public boolean usesLiquid(Liquid liquid){
        return Structs.contains(liquidInputs, s -> s.liquid == liquid);
    }

    public boolean makesLiquid(Liquid liquid){
        return Structs.contains(liquidOutputs, s -> s.liquid == liquid);
    }

    /** The acid this recipe consumes (a corrosive liquid input that isn't waste), or null. */
    public @Nullable Liquid acid(){
        for(LiquidStack s : liquidInputs) if(s.liquid instanceof CorrosiveLiquid && !AugmentationCoupler.wasteLiquids.contains(s.liquid)) return s.liquid;
        return null;
    }

    /** Makes waste a Waste Recovery module can turn back into its acid. */
    public boolean makesWaste(){
        return acid() != null && Structs.contains(liquidOutputs, s -> AugmentationCoupler.wasteLiquids.contains(s.liquid));
    }

    /** What names this recipe: its {@link #name}, else its first item output, or its first liquid output for liquid-only recipes. */
    public UnlockableContent output(){
        if(name != null) return name;
        return outputs.length > 0 ? outputs[0].item : liquidOutputs[0].liquid;
    }

    /** Power per tick at overclock 0. */
    public float power(){
        return RecipeCrafter.tierPower[tier];
    }

    /** Whether this recipe makes the item or liquid (a spent catalyst counts). */
    public boolean makes(UnlockableContent c){
        return spentCatalyst == c || Structs.contains(outputs, s -> s.item == c) || Structs.contains(liquidOutputs, s -> s.liquid == c);
    }

    /** Whether this recipe takes the item or liquid: as an input, its catalyst or its filter. */
    public boolean needs(UnlockableContent c){
        return catalyst == c || filter == c || Structs.contains(inputs, s -> s.item == c) || Structs.contains(liquidInputs, s -> s.liquid == c);
    }

    public boolean uses(Item item){
        return Structs.contains(inputs, s -> s.item == item);
    }

    /** Shown in the recipe menu on its planet, once every ingredient is unlocked (always, outside the campaign). */
    public boolean available(){
        return onThisPlanet() && !Structs.contains(inputs, s -> !s.item.unlockedNow());
    }
}
