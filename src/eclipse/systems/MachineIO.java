package eclipse.systems;

import arc.func.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.machines.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.heat.*;
import mindustry.world.blocks.power.*;
import mindustry.world.blocks.production.*;
import mindustry.world.consumers.*;

/**
 * What one machine takes and makes with one recipe, read from a universal machine's recipe or a fixed crafter's
 * consumers and outputs. The production numbers ({@link Rates}), the recipe chains ({@link RecipeTree}) and the wiki's
 * recipe cards and build examples all read it from here. Content doesn't change once loaded, so each is read once.
 */
public class MachineIO{
    static final ObjectMap<Object, MachineIO> cache = new ObjectMap<>();
    static final ObjectMap<Block, Seq<MachineIO>> jobsCache = new ObjectMap<>();

    public Block block;
    public @Nullable Recipe recipe;
    public final Seq<ItemStack> in = new Seq<>(), out = new Seq<>();
    /** Liquids per tick. */
    public final Seq<LiquidStack> liqIn = new Seq<>(), liqOut = new Seq<>();
    /** Fixed sides of the liquid outputs, in output order (see {@link Recipe#sides}); empty: any side. */
    public int[] sides;
    /** Seconds per craft at base speed, heat needed, and power per tick. */
    public float seconds, heat, powerUse;
    public @Nullable Item catalyst;
    public int catalystCrafts = 10;
    /** What the worn-out catalyst leaves as, the optional filter, and the heat sent out while working. */
    public @Nullable Item spentCatalyst, filter;
    public float heatOut;
    public boolean vented;
    /** Burns any fuel of a kind (a filter consumer): its inputs are not a fixed list. */
    public boolean anyFuel;
    /** Makes one of its outputs per craft, picked at random by weight (a separator), so it has no fixed rate per output. */
    public boolean randomOutput;
    /** That fuel: which items (one per craft), and which liquids with how much per tick; null when it takes no such fuel. */
    public @Nullable Boolf<Item> itemFuel;
    public @Nullable Boolf<Liquid> liquidFuel;
    public float liquidFuelAmount;
    /** The configuration that sets a universal machine to this recipe. */
    public @Nullable Object config;

    /** What a block does with a recipe (null: a fixed crafter's own), or null if it isn't a crafter or a generator. */
    public static @Nullable MachineIO of(Block b, @Nullable Recipe r){
        Object key = r != null ? r : b;
        if(!cache.containsKey(key)) cache.put(key, read(b, r));
        return cache.get(key);
    }

    /**
     * Everything a block can make: one job per recipe of a universal machine, the fixed one of any other crafter or
     * generator, none for other blocks. Code that asks what a machine takes or makes reads it from here, so a new kind of
     * crafter only needs teaching to {@link #read}.
     */
    public static Seq<MachineIO> jobs(Block b){
        Seq<MachineIO> jobs = jobsCache.get(b);
        if(jobs == null){
            jobs = new Seq<>();
            if(b instanceof RecipeCrafter rc){
                for(Recipe r : rc.recipes) jobs.add(of(b, r));
            }else{
                MachineIO io = of(b, null);
                if(io != null) jobs.add(io);
            }
            jobsCache.put(b, jobs);
        }
        return jobs;
    }

    /** Whether a block's work needs heat from adjacent heaters: a heat crafter, or a universal machine with a heated recipe. */
    public static boolean needsHeat(Block b){
        return b instanceof HeatCrafter || (b instanceof RecipeCrafter rc && rc.usesHeat);
    }

    public @Nullable UnlockableContent product(){
        if(out.any()) return out.first().item;
        if(liqOut.any()) return liqOut.first().liquid;
        return null;
    }

    /** Whether this job makes the item or liquid. */
    public boolean makes(UnlockableContent c){
        return spentCatalyst == c || out.contains(s -> s.item == c) || liqOut.contains(s -> s.liquid == c);
    }

    /** Whether this job takes the item or liquid: as an input, its catalyst, its filter or its fuel. */
    public boolean needs(UnlockableContent c){
        return catalyst == c || filter == c || in.contains(s -> s.item == c) || liqIn.contains(s -> s.liquid == c)
            || (itemFuel != null && c instanceof Item i && itemFuel.get(i)) || (liquidFuel != null && c instanceof Liquid l && liquidFuel.get(l));
    }

    /** Per second of the main product at full speed (a separator makes one random result per craft, by weight). */
    public float productRate(){
        if(block instanceof Separator s){
            int sum = 0;
            for(ItemStack st : s.results) sum += st.amount;
            return sum <= 0 ? 0f : s.results[0].amount / (float)sum / seconds;
        }
        if(out.any()) return out.first().amount / seconds;
        if(liqOut.any()) return liqOut.first().amount * 60f;
        return 0f;
    }

    public int itemsPerCraft(){
        int n = 0;
        for(ItemStack s : in) n += s.amount;
        return n;
    }

    /** The recipe's power tier (0: a fixed crafter, outside the tier system). */
    public int tier(){
        return recipe == null ? 0 : recipe.tier;
    }

    static @Nullable MachineIO read(Block b, @Nullable Recipe r){
        MachineIO j = new MachineIO();
        j.block = b;
        j.recipe = r;
        if(r != null){
            j.readRecipe(r);
            return j;
        }
        //a universal machine has no fixed job, only its recipes (see jobs)
        if(b instanceof RecipeCrafter || !(b instanceof GenericCrafter) && !(b instanceof Separator) && !(b instanceof PowerGenerator)) return null;
        j.readConsumers(b);
        j.readOutputs(b);
        if(!(b instanceof PowerGenerator) && j.in.isEmpty() && j.liqIn.isEmpty() && j.out.isEmpty() && j.liqOut.isEmpty()) return null;
        if(j.seconds <= 0f) j.seconds = 1f;
        return j;
    }

    /** A universal machine's recipe: everything is written on it. */
    void readRecipe(Recipe r){
        in.addAll(r.inputs);
        out.addAll(r.outputs);
        liqIn.addAll(r.liquidInputs);
        liqOut.addAll(r.liquidOutputs);
        sides = r.liquidSides;
        seconds = r.time / 60f;
        heat = r.heat;
        powerUse = r.power();
        catalyst = r.catalyst;
        catalystCrafts = r.craftsPerCatalyst;
        spentCatalyst = r.spentCatalyst;
        filter = r.filter;
        heatOut = r.heatOut;
        vented = r.vented;
        config = RecipeCrafter.configOf(r, 0);
    }

    /** A fixed block's inputs and power, from its consumers (optional ones, such as boosters, left out). */
    void readConsumers(Block b){
        for(Consume c : b.consumers){
            //the explosion when an explosive item burns is a side effect, not a second fuel
            if(c.optional || c instanceof ConsumeItemExplode) continue;
            if(c instanceof ConsumeItems ci){
                in.addAll(ci.items);
            }else if(c instanceof ConsumeLiquid cl){
                liqIn.add(new LiquidStack(cl.liquid, cl.amount));
            }else if(c instanceof ConsumeLiquids cls){
                liqIn.addAll(cls.liquids);
            }else if(c instanceof ConsumeItemFilter f){
                anyFuel = true;
                itemFuel = f.filter;
            }else if(c instanceof ConsumeLiquidFilter f){
                anyFuel = true;
                liquidFuel = f.filter;
                liquidFuelAmount = f.amount;
            }else if(c instanceof ConsumeItemDynamic){
                anyFuel = true;
            }
        }
        if(b.consPower != null) powerUse = b.consPower.usage;
    }

    /** A fixed block's outputs and time per craft (a generator's: per item burnt), its heat and its catalyst. */
    void readOutputs(Block b){
        sides = new int[0];
        if(b instanceof GenericCrafter g){
            if(g.outputItems != null) out.addAll(g.outputItems);
            if(g.outputLiquids != null) liqOut.addAll(g.outputLiquids);
            if(g.liquidOutputDirections != null && g.liquidOutputDirections.length > 0 && g.liquidOutputDirections[0] >= 0) sides = g.liquidOutputDirections;
            seconds = g.craftTime / 60f;
        }else if(b instanceof Separator s){
            for(ItemStack st : s.results) out.add(new ItemStack(st.item, 1));
            seconds = s.craftTime / 60f;
            randomOutput = true;
        }else{
            seconds = (b instanceof ConsumeGenerator cg ? cg.itemDuration : b instanceof NuclearReactor nr ? nr.itemDuration
                : b instanceof ImpactReactor ir ? ir.itemDuration : 60f) / 60f;
        }
        if(b instanceof HeatCrafter hc) heat = hc.heatRequirement;
        if(b instanceof ChemicalReactor cr && cr.catalyst != null){
            catalyst = cr.catalyst;
            catalystCrafts = cr.craftsPerCatalyst;
            spentCatalyst = cr.spentCatalyst;
        }
        if(b instanceof HeatProducer hp) heatOut = hp.heatOutput;
    }
}
