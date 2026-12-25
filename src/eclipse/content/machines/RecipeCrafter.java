package eclipse.content.machines;

import arc.*;
import arc.func.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.scene.style.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import arc.util.io.*;
import eclipse.content.augments.*;
import eclipse.content.materials.airgases.*;
import eclipse.content.transport.*;
import eclipse.qol.common.*;
import eclipse.qol.production.*;
import eclipse.systems.*;
import eclipse.ui.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.logic.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.blocks.heat.*;
import mindustry.world.blocks.liquid.Conduit.*;
import mindustry.world.blocks.production.*;
import mindustry.world.blocks.storage.CoreBlock.*;
import mindustry.world.consumers.*;
import mindustry.world.meta.*;

import static mindustry.Vars.*;

/**
 * A universal machine: one block, many recipes. The player picks the recipe (tap the block, or
 * a logic processor's {@code control config} with the output item); schematics copy it.
 *
 * Power tiers: each recipe has a tier I-V that sets its power draw ({@link #tierPower}). The machine only runs while its
 * grid covers that draw in full ({@link #minSatisfaction}); below it the machine stops instead of slowing down.
 *
 * Overclocking: level 0-III, set next to the recipe. Each level doubles speed for a steeply rising power cost
 * ({@link #overclockSpeed}, {@link #overclockPower}). Every recipe can reach III; a tier V recipe at III wants about
 * 1.5 million power/s, which only a World Engine base can supply.
 *
 * Declare a machine as a list of recipes:
 * <pre>
 * gearPress = new RecipeCrafter("gear-press"){{
 *     requirements(...); size = 2;
 *     recipe(1, 30f, with(Items.copper, 2), with(copperGear, 1));
 *     recipe(2, 60f, with(Items.titanium, 3), with(titaniumGear, 2));
 * }};
 * </pre>
 * Each recipe's first output names it and must be unique within the machine; schematics store the recipe by that name, so
 * new recipes can go anywhere in the list. Liquids, per tick like vanilla consumeLiquid:
 * <pre>
 *     recipe(3, 60f, with(copperWire, 2, polyethylene, 1), with(circuitBoard, 1))
 *         .liquidsIn(hydrochloricAcid, 2f / 60f).liquidsOut(acidicWaste, 1f / 60f);
 * </pre>
 * A full liquid output stops the machine (waste must be removed), like the other ECLIPSE chemistry.
 * Heat: {@code .heat(8f)} on a recipe makes it need that much heat from adjacent heaters; below it the machine stops.
 * {@code .heatOut(4f)} makes a recipe give heat out of the machine's front while it runs, like a heater; unused heat is lost.
 * Liquid-only recipes pass {@code ItemStack.empty} and are named by their first liquid output. {@code .sides(1, 3, 0)} sends
 * each liquid output out of a fixed side (1 left, 3 right, 0 front, relative to the machine's rotation).
 * Catalysts: {@code .catalyst(platinum, 60)} needs one platinum in the machine, used up every 60 crafts;
 * {@code .catalyst(platinum, 60, spentPlatinum)} leaves the worn-out one as spent platinum.
 * Filters: {@code .filter(ironOxide, 30, 1.5f)} runs 1.5x as fast while iron oxide is in the machine, using one every 30
 * crafts; without it the recipe runs normally. {@code .vented(hydrogenSulfide)} vents just that output when nothing takes it.
 * Pressure: {@code .pressure(0.8f)} must pressurize (with power) to 80% before it runs; it loses pressure while idle.
 *
 * {@link #autoSelect}: with no recipe chosen, the machine runs whichever recipe its inputs complete, so a mixed belt never
 * jams it (e.g. the Vacuum Freezer cooling any hot metal that arrives).
 */
public class RecipeCrafter extends GenericCrafter implements Chemistry.Machine, MachineIO.Jobs{
    /** Power per tick while running, by tier (index = tier): 30, 120, 480, 1920 and 7680 per second. */
    public static final float[] tierPower = {0f, 0.5f, 2f, 8f, 32f, 128f};
    public static final int maxTier = 5;
    /** Speed and power multipliers per overclock level 0-III. */
    public static final float[] overclockSpeed = {1f, 2f, 4f, 8f}, overclockPower = {1f, 5f, 30f, 200f};
    /** Below this grid satisfaction a machine on a tier recipe stops. To tune in playtesting (e.g. 0.9). */
    public static float minSatisfaction = 0.999f;

    public final Seq<Recipe> recipes = new Seq<>();
    /** With no recipe chosen, accept every recipe's inputs and run whichever recipe they complete. */
    public boolean autoSelect = false;
    /** Some recipe needs heat (set in init). */
    public boolean usesHeat;
    /** Some recipe needs a catalyst / pressure (set in init). */
    public boolean usesCatalyst, usesPressure;
    /** Pressure gained per tick at full power / lost per tick while idle. */
    public float pressurizeSpeed = 1f / 300f, depressurizeSpeed = 1f / 600f;
    /** The block was a {@link ChemicalReactor} in ECLIPSE 1.1 and earlier: its saves (revision 1) load into the first recipe. */
    public boolean wasChemicalReactor;
    /** The block was a heat producer in ECLIPSE 1.1 and earlier: its saves (revision 0, with the heat after the crafter's data) load into the first recipe. */
    public boolean wasHeatProducer;
    /** Old names of recipes whose product changed, so saved and pasted configurations that use them still find the recipe. */
    public final ObjectMap<String, Recipe> aliases = new ObjectMap<>();
    /** Some recipe gives heat out of the front (set in init). */
    public boolean usesHeatOut;
    /**
     * A crucible: while this item is in the machine, its heated recipes need {@link #crucibleHeat} less heat; one wears
     * out every {@link #craftsPerCrucible} heated crafts. Null: none.
     */
    public @Nullable Item crucible;
    public float crucibleHeat;
    public int craftsPerCrucible = 100;
    /** Spent catalysts the recipes leave: kept in the machine for unloaders, never dumped with the products (set in init). */
    public final ObjectSet<Item> spentItems = new ObjectSet<>();
    /**
     * Adds recipes made from a registry when the block initializes, after every mod has loaded its content (the Stamp
     * Mill and Ore Crusher: one per declared mineral, see {@link eclipse.setup.Minerals}). Null for most machines.
     */
    public @Nullable Cons<RecipeCrafter> generate;
    /**
     * Takes the items its recipes use out of a core it touches (and its products go back in), so a game that starts
     * with an empty core can refine what its core unit mines by hand. Only the Stamp Mill does this.
     */
    public boolean feedsFromCore;
    /** False: a hand-sized machine that runs without power (its recipes are tier 0) and has no overclock. */
    public boolean powered = true;
    /** How fast the heat output follows the recipe, per tick, as a fraction of its full value. */
    public float heatOutWarmup = 0.02f;
    /**
     * Recipes that moved to another machine: product name to that machine's name. A saved or pasted configuration that
     * names one clears this machine's recipe, and its status says where the recipe went.
     */
    public final ObjectMap<String, String> movedRecipes = new ObjectMap<>();

    public RecipeCrafter(String name){
        super(name);
        configurable = true;
        //a new machine starts with no recipe; copying and schematics still carry it. saveConfig stays on
        //so a pick (middle-click) applies to placed copies; configuring a machine clears lastConfig (RecipeBuild.configure)
        saveConfig = true;
        logicConfigurable = true;

        consume(new ConsumeItemDynamic((RecipeBuild b) -> b.recipe == null ? ItemStack.empty : b.recipe.inputs));
        consumePowerDynamic((RecipeBuild b) -> b.powerUse());

        //logic: pick by output item, keep the overclock level
        config(Item.class, (RecipeBuild b, Item item) -> b.pick(recipeFor(item), b.level, item));
        config(Liquid.class, (RecipeBuild b, Liquid liquid) -> b.pick(recipeFor(liquid), b.level, liquid));
        //the recipe menu, schematics and copying: recipe and overclock together (see configOf)
        config(String.class, (RecipeBuild b, String v) -> b.pick(recipeOf(v), levelOf(v), v));
        //schematics saved by ECLIPSE 1.0.1 and earlier: recipe by list position, overclock in the bits above it
        config(Integer.class, (RecipeBuild b, Integer v) -> b.select(recipeOf(v), v >> 8));
        configClear((RecipeBuild b) -> b.select(null, 0));
    }

    /** Adds a recipe: tier 1-5, ticks per craft, inputs, outputs (the first output names the recipe). */
    public Recipe recipe(int tier, float time, ItemStack[] inputs, ItemStack[] outputs){
        Recipe r = new Recipe(tier, time, inputs, outputs);
        recipes.add(r);
        return r;
    }

    public @Nullable Recipe recipeFor(@Nullable UnlockableContent output){
        if(output == null) return null;
        Recipe r = recipes.find(rec -> rec.output() == output);
        return r != null ? r : aliases.get(output.name);
    }

    /** Lets configurations that name {@code oldProduct} (what the recipe made before) still find {@code recipe}. */
    public void alias(UnlockableContent oldProduct, Recipe recipe){
        aliases.put(oldProduct.name, recipe);
    }

    /**
     * Notes that the recipe named by {@code product} now lives in the machine named {@code machine} (its full name, e.g.
     * "eclipse-absorption-tower"; looked up when needed, so the definitions can load in any order).
     */
    public void moved(UnlockableContent product, String machine){
        movedRecipes.put(product.name, machine);
    }

    /** The machine a recipe of this one moved to, by the configuration or product that named it, or null. */
    public @Nullable Block movedTo(@Nullable Object config){
        String product = config instanceof String s ? s.substring(s.indexOf(':') + 1) : config instanceof UnlockableContent c ? c.name : null;
        String machine = product == null ? null : movedRecipes.get(product);
        return machine == null ? null : content.block(machine);
    }

    public boolean usesItem(Item item){
        return recipes.contains(r -> r.uses(item));
    }

    public boolean catalyzes(Item item){
        return recipes.contains(r -> r.catalyst == item || r.filter == item);
    }

    public boolean usesLiquid(Liquid liquid){
        return recipes.contains(r -> r.usesLiquid(liquid));
    }

    public boolean makesLiquid(Liquid liquid){
        return recipes.contains(r -> r.makesLiquid(liquid));
    }

    @Override
    public boolean usesPressure(){
        return usesPressure;
    }

    @Override
    public boolean usesCatalyst(){
        return usesCatalyst;
    }

    @Override
    public boolean makesWaste(){
        return recipes.contains(Recipe::makesWaste);
    }

    /**
     * The configuration for a recipe and overclock level, as schematics and copies keep it: "level:product", e.g.
     * "2:eclipse-titanium-gear" ("0:" for no recipe). Naming the recipe by its product, not its place in the list, keeps
     * existing schematics right when recipes are added or reordered.
     */
    public static String configOf(@Nullable Recipe r, int overclock){
        return overclock + ":" + (r == null ? "" : r.output().name);
    }

    @Override
    public Seq<MachineIO> jobs(){
        return recipes.map(this::job);
    }

    /** What the machine takes and makes with a recipe, as the production panel and the Codex read it. */
    MachineIO job(Recipe r){
        MachineIO j = new MachineIO();
        j.block = this;
        j.recipe = r;
        j.in.addAll(r.inputs);
        j.out.addAll(r.outputs);
        j.liqIn.addAll(r.liquidInputs);
        j.liqOut.addAll(r.liquidOutputs);
        j.sides = r.liquidSides;
        j.seconds = r.time / 60f;
        j.heat = r.heat;
        j.powerUse = r.power();
        j.tier = r.tier;
        j.catalyst = r.catalyst;
        j.catalystCrafts = r.craftsPerCatalyst;
        j.spentCatalyst = r.spentCatalyst;
        j.filter = r.filter;
        j.heatOut = r.heatOut;
        j.vented = r.vented;
        j.recovered = r.recovers();
        j.config = configOf(r, 0);
        return j;
    }

    @Override
    public boolean needsHeat(){
        return usesHeat;
    }

    @Override
    public @Nullable MachineIO placing(){
        return MachineIO.of(this, recipeOf(lastConfig));
    }

    /** The recipe a configuration names (see {@link #configOf}; a number is the older form, by list position), or null. */
    public @Nullable Recipe recipeOf(@Nullable Object config){
        if(config instanceof String s){
            String product = s.substring(s.indexOf(':') + 1);
            Recipe r = recipes.find(rec -> rec.output().name.equals(product));
            return r != null ? r : aliases.get(product);
        }
        if(config instanceof Integer v){
            int i = (v & 0xff) - 1;
            return i >= 0 && i < recipes.size ? recipes.get(i) : null;
        }
        return null;
    }

    static int levelOf(String config){
        int colon = config.indexOf(':');
        return colon < 0 ? 0 : Strings.parseInt(config.substring(0, colon), 0);
    }

    static final String[] romanNumerals = {"0", "I", "II", "III", "IV", "V"};

    /** A tier or overclock level as a roman numeral (0-V). */
    public static String roman(int n){
        return romanNumerals[n];
    }

    @Override
    public void init(){
        if(generate != null) generate.get(this);
        if(recipes.isEmpty()) throw new IllegalStateException(name + " has no recipes");
        //every product, so generic code (wiki, augmentation filters, animations) sees what this machine can make
        Seq<ItemStack> outs = new Seq<>();
        ObjectSet<String> names = new ObjectSet<>(); //by name: configurations name recipes that way
        for(Recipe r : recipes){
            //a recipe without outputs only burns or disposes of its input (the Flare Stack): it must be named
            if(r.outputs.length == 0 && r.liquidOutputs.length == 0 && r.name == null) throw new IllegalStateException(name + " has a recipe without outputs");
            if(!names.add(r.output().name)) throw new IllegalStateException(name + " has two recipes for " + r.output().name);
            if(r.heat > 0f && r.heatOut > 0f) throw new IllegalStateException(name + ": a recipe can't both need heat and give it out (" + r.output().name + ")");
            for(ItemStack s : r.outputs) if(!outs.contains(o -> o.item == s.item)) outs.add(s);
            for(ItemStack s : r.inputs) itemCapacity = Math.max(itemCapacity, s.amount * 2);
            for(ItemStack s : r.outputs) itemCapacity = Math.max(itemCapacity, s.amount * 2);
        }
        outputItems = outs.toArray(ItemStack.class);
        craftTime = recipes.first().time;
        if(powered && recipes.contains(r -> r.tier == 0)) throw new IllegalStateException(name + " has a tier 0 recipe: only machines with powered = false run without power");
        if(!powered){
            if(recipes.contains(r -> r.tier > 0)) throw new IllegalStateException(name + " runs without power: its recipes must be tier 0");
            consumeBuilder.remove(c -> c instanceof ConsumePower);
            consPower = null;
            hasPower = false;
        }
        usesHeat = recipes.contains(r -> r.heat > 0f);
        usesCatalyst = recipes.contains(r -> r.catalyst != null);
        usesPressure = recipes.contains(r -> r.pressure > 0f);
        usesHeatOut = recipes.contains(r -> r.heatOut > 0f);
        for(Recipe r : recipes) if(r.spentCatalyst != null) spentItems.add(r.spentCatalyst);
        //fixed liquid output sides and the heat outlet turn with the machine (the sprite stays put)
        if(recipes.contains(r -> r.liquidSides.length > 0) || usesHeatOut){
            rotate = true;
            rotateDraw = false;
        }
        //only heat givers are HeatBlocks: a heat exchanger treats any HeatBlock it touches as a possible loop and keeps its heat from it
        buildType = usesHeatOut ? HeatOutBuild::new : RecipeBuild::new;
        //liquid handling only for machines that have liquid recipes, so dry machines don't count as chemical plants
        if(recipes.contains(r -> r.liquidInputs.length > 0 || r.liquidOutputs.length > 0)){
            hasLiquids = true;
            consume(new ConsumeLiquidsDynamic((RecipeBuild b) -> b.liquidInputs));
        }
        super.init();
        //after super.init(), which sets it from outputLiquids; conduits only join a machine that has it
        outputsLiquid = recipes.contains(r -> r.liquidOutputs.length > 0);
    }

    @Override
    public boolean outputsItems(){
        return outputItems != null && outputItems.length > 0;
    }

    /** Belts join on any side, conduits only where the recipe's liquids leave. */
    @Override
    public boolean rotatedOutput(int fromX, int fromY, Tile destination){
        if(!(destination.build instanceof ConduitBuild) || !(world.build(fromX, fromY) instanceof RecipeBuild b)) return false;
        return !b.liquidLeaves(Mathf.mod(b.relativeTo(destination) - b.rotation, 4));
    }

    @Override
    public void setStats(){
        super.setStats();
        stats.remove(Stat.output);
        stats.remove(Stat.productionTime);
        stats.add(Stat.output, table -> {
            table.row();
            for(Recipe r : recipes){
                table.table(Styles.grayPanel, t -> {
                    t.table(in -> {
                        for(ItemStack s : r.inputs) in.add(StatValues.displayItem(s.item, s.amount, r.time, true)).pad(2f);
                        for(LiquidStack s : r.liquidInputs) in.add(StatValues.displayLiquid(s.liquid, s.amount * 60f, true)).pad(2f);
                    }).left();
                    t.add(" -> ").pad(4f);
                    t.table(out -> {
                        for(ItemStack s : r.outputs) out.add(StatValues.displayItem(s.item, s.amount, r.time, true)).pad(2f);
                        for(LiquidStack s : r.liquidOutputs) out.add(StatValues.displayLiquid(s.liquid, s.amount * 60f, true)).pad(2f);
                    }).left().growX();
                    t.add(r.summary()).right().pad(4f);
                }).growX().pad(4f).row();
            }
        });
    }

    /** One recipe as icons: inputs -> outputs, wrapped onto more lines on a narrow screen; tier, power and time under them. */
    public static Table recipeLine(Recipe r){
        Seq<Table> parts = new Seq<>();
        for(ItemStack s : r.inputs) parts.add(stack(s.item.uiIcon, s.amount + " " + s.item.localizedName));
        for(LiquidStack s : r.liquidInputs) parts.add(stack(s.liquid.uiIcon, Numbers.rate(s.amount * 60f) + " " + s.liquid.localizedName));
        Table arrow = new Table();
        arrow.add("->").padLeft(2f).padRight(8f);
        parts.add(arrow);
        for(ItemStack s : r.outputs) parts.add(stack(s.item.uiIcon, s.amount + " " + s.item.localizedName));
        for(LiquidStack s : r.liquidOutputs) parts.add(stack(s.liquid.uiIcon, Numbers.rate(s.amount * 60f) + " " + s.liquid.localizedName));

        Table t = new Table();
        //a phone held upright fits about three items on a line
        float room = Core.scene.getWidth() * 0.9f, used = room;
        Table line = null;
        for(Table part : parts){
            if(used + part.getPrefWidth() > room){
                line = new Table();
                t.add(line).left().row();
                used = 0f;
            }
            line.add(part);
            used += part.getPrefWidth();
        }
        t.add("[lightgray]" + r.summary() + ", " + Core.bundle.format("eclipse-recipe.time", Strings.autoFixed(r.time / 60f, 2))).left().padTop(2f);
        if(r.catalyst != null){
            t.row();
            t.table(c -> {
                c.add("[lightgray]" + Core.bundle.get("eclipse-recipe.catalyst") + " ");
                c.image(r.catalyst.uiIcon).size(20f);
                c.add(" [lightgray]" + Core.bundle.format("eclipse-recipe.catalyst-life", r.catalyst.localizedName, r.craftsPerCatalyst));
                if(r.spentCatalyst != null) c.add(" [lightgray]" + Core.bundle.format("eclipse-recipe.catalyst-spent", r.spentCatalyst.localizedName));
            }).left();
        }
        if(r.poisonedBy != null){
            t.row();
            t.add("[scarlet]" + Core.bundle.format("eclipse-recipe.poisoned", r.poisonedBy.localizedName)).left();
        }
        if(r.filter != null){
            t.row();
            t.table(c -> {
                c.add("[lightgray]" + Core.bundle.get("eclipse-recipe.filter") + " ");
                c.image(r.filter.uiIcon).size(20f);
                c.add(" [lightgray]" + Core.bundle.format("eclipse-recipe.filter-info", r.filter.localizedName, Strings.autoFixed(r.filterBoost, 2), r.craftsPerFilter));
            }).left();
        }
        return t;
    }

    static Table stack(TextureRegion icon, String text){
        Table t = new Table();
        t.image(icon).size(24f);
        t.add(text).padLeft(3f).padRight(8f);
        return t;
    }

    @Override
    public void setBars(){
        super.setBars();
        if(usesPressure) addBar("eclipse-pressure", Chemistry::pressureBar);
        if(usesCatalyst) addBar("eclipse-catalyst", Chemistry::catalystBar);
    }

    public class RecipeBuild extends GenericCrafterBuild implements HeatConsumer, Chemistry.Build, MachineIO.Working, MachineStatus.Explained{
        /** The recipe the player chose (null: none, or automatic on autoSelect machines). */
        public @Nullable Recipe fixed;
        /** The recipe running now: the chosen one, or the one picked automatically. */
        public @Nullable Recipe recipe;
        /** Overclock level the player chose (0-III), and the level in effect for the running recipe. */
        public int level, overclock;
        /** The recipe's liquid inputs scaled by the overclock speed (what the liquid consumer takes per tick). */
        public LiquidStack[] liquidInputs = {};
        /** Heat arriving from adjacent heaters, per side and in total. */
        public float[] sideHeat = new float[4];
        public float heat;
        /** Heat given out of the front now (recipes with {@code heatOut}). */
        public float heatOut;
        /** Current pressure (fraction of maximum), crafts done on the current catalyst and on the current filter. */
        public float pressure;
        public int catalystUses, filterUses, crucibleUses;
        /** The toxic gas a vented output is spilling right now (leak feedback), or null. */
        public @Nullable Liquid leaking;
        /** A Superconducting Busbar is coupled: recipes take no liquid nitrogen (see ConsumeCryogen). */
        public boolean cryoFree;
        /** The machine this one's saved recipe moved to, if it moved; cleared when a recipe is chosen. */
        public @Nullable Block movedTo;
        @Override
        public @Nullable MachineIO job(){
            return recipe == null ? null : MachineIO.of(block, recipe);
        }

        @Override
        public float boost(){
            return overclockSpeed[overclock];
        }

        /** A recipe must be chosen, and only its own outputs can block it. */
        @Override
        public boolean blocked(MachineStatus.Status s){
            if(recipe == null && movedTo != null){
                s.set(MachineStatus.Kind.moved, null, 0f).block = movedTo;
                return true;
            }
            if(recipe == null){
                s.set(auto() ? MachineStatus.Kind.autoWaiting : MachineStatus.Kind.noRecipe, null, 0f);
                return true;
            }
            if(unlearned()){
                s.set(MachineStatus.Kind.unlearned, recipe.output(), 0f);
                return true;
            }
            for(ItemStack out : recipe.outputs){
                if(items.get(out.item) + out.amount > block.itemCapacity){
                    s.set(MachineStatus.Kind.outputFull, out.item, 0f);
                    return true;
                }
            }
            for(LiquidStack out : recipe.liquidOutputs){
                if(!recipe.vents(out.liquid) && liquids.get(out.liquid) >= block.liquidCapacity - 0.001f){
                    s.set(MachineStatus.Kind.outputFull, out.liquid, 0f);
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean processShort(MachineStatus.Status s){
            if(Chemistry.processShort(this, s)) return true;
            //heat-scaled recipes slow down with too little heat instead of stopping, as vanilla heat crafters do
            if(recipe.heatScales && heat < heatNeeded()){
                if(heat <= 0.001f) s.set(MachineStatus.Kind.noHeat, null, heatNeeded());
                else s.set(MachineStatus.Kind.lowHeat, null, heat / heatNeeded());
                return true;
            }
            if(heatShort()){
                if(heat <= 0.001f){
                    s.set(MachineStatus.Kind.noHeat, null, heatNeeded());
                }else{
                    s.need = heatNeeded();
                    s.set(MachineStatus.Kind.heatShort, null, heat);
                }
                return true;
            }
            //tier recipes stop below full power instead of slowing down
            if(underpowered()){
                s.need = powerNeeded() * 60f;
                s.set(MachineStatus.Kind.underpowered, null, power.status);
                return true;
            }
            if(leaking != null){
                s.set(MachineStatus.Kind.venting, leaking, 0f);
                return true;
            }
            if(filtered()) s.filterLeft = Math.max(items.get(recipe.filter) * recipe.craftsPerFilter - filterUses, 0);
            s.poisonedBy = recipe.poisonedBy;
            return true;
        }

        /** The recipe menu: showing the grid of recipes (else the chosen one), and the recipe it shows in full. */
        boolean picking;
        @Nullable Recipe shownRecipe;

        /** The running recipe needs a catalyst that isn't in the machine. */
        @Override
        public boolean catalystMissing(){
            return recipe != null && recipe.catalyst != null && !items.has(recipe.catalyst);
        }

        @Override
        public float pressure(){
            return pressure;
        }

        @Override
        public float pressureNeeded(){
            return recipe == null ? 0f : recipe.pressure;
        }

        @Override
        public @Nullable Item catalyst(){
            return recipe == null ? null : recipe.catalyst;
        }

        @Override
        public int craftsPerCatalyst(){
            return recipe == null ? 1 : recipe.craftsPerCatalyst;
        }

        @Override
        public int catalystUses(){
            return catalystUses;
        }

        /** The running recipe needs more pressure than the machine has built up. */
        public boolean pressurizing(){
            return recipe != null && recipe.pressure > 0f && pressure < recipe.pressure;
        }

        /** One item at a time from a touching core of the same team: any input of its recipes it has room for (see feedsFromCore). */
        void takeFromCore(){
            for(Building b : proximity){
                if(!(b instanceof CoreBuild core) || b.team != team) continue;
                for(Recipe r : recipes){
                    for(ItemStack s : r.inputs){
                        if(core.items.has(s.item) && items.get(s.item) < s.amount * 2 && acceptItem(core, s.item)){
                            core.items.remove(s.item, 1);
                            handleItem(core, s.item);
                            return;
                        }
                    }
                }
            }
        }

        boolean wanted(Item item){
            if(item == crucible) return true;
            return auto() ? usesItem(item) || catalyzes(item) : recipe != null && (recipe.uses(item) || recipe.catalyst == item || recipe.filter == item);
        }

        /** Heat the running recipe needs here: its own, less the crucible's discount while one is in the machine. */
        public float heatNeeded(){
            if(recipe == null) return 0f;
            return Math.max(recipe.heat - (crucible != null && items.has(crucible) ? crucibleHeat : 0f), 0f);
        }

        /** The running recipe's filter is in the machine. */
        public boolean filtered(){
            return recipe != null && recipe.filter != null && items.has(recipe.filter);
        }

        @Override
        public float[] sideHeat(){
            return sideHeat;
        }

        @Override
        public float heatRequirement(){
            return heatNeeded();
        }

        /** The running recipe needs more heat than arrives: the machine stops. */
        public boolean heatShort(){
            return recipe != null && recipe.heat > 0f && !recipe.heatScales && heat < heatNeeded() - 0.001f && !cheating();
        }

        /** {@link #select}, noting where the recipe went when {@code named} names one that moved to another machine. */
        public void pick(@Nullable Recipe r, int lvl, Object named){
            select(r, lvl);
            if(r == null) movedTo = movedTo(named);
        }

        public void select(@Nullable Recipe r, int lvl){
            fixed = r;
            movedTo = null;
            level = powered ? Math.max(0, Math.min(lvl, overclockSpeed.length - 1)) : 0;
            activate(r);
            LineJoins.refresh(this);
        }

        /** Whether a liquid leaves through this side (0 front, 1 left, 2 back, 3 right), whichever recipe an automatic machine is on. */
        boolean liquidLeaves(int side){
            return auto() ? recipes.contains(r -> r.liquidLeaves(side)) : recipe != null && recipe.liquidLeaves(side);
        }

        /** Whether the machine picks its recipe from its inputs right now. */
        public boolean auto(){
            return autoSelect && fixed == null;
        }

        /** A {@link Recipe#learned()} recipe the team hasn't made by its separate line yet (sandbox and the editor never wait). */
        public boolean unlearned(){
            return recipe != null && recipe.learned && !state.rules.infiniteResources && !state.rules.editor && !Milestones.has(team, recipe.route());
        }

        void activate(@Nullable Recipe r){
            if(r != recipe) progress = 0f;
            recipe = r;
            overclock = r == null ? 0 : level;
            Seq<LiquidStack> inputs = new Seq<>(LiquidStack.class);
            if(r != null){
                for(LiquidStack s : r.liquidInputs){
                    if(cryoFree && s.liquid == AirGases.liquidNitrogen) continue;
                    inputs.add(new LiquidStack(s.liquid, s.amount * overclockSpeed[overclock]));
                }
            }
            liquidInputs = inputs.toArray();
        }

        boolean ready(Recipe r){
            if(!items.has(r.inputs)) return false;
            for(LiquidStack s : r.liquidInputs) if(liquids.get(s.liquid) <= 0.001f) return false;
            return true;
        }

        /** The next recipe after the running one that has its inputs (round robin, so no input waits forever). */
        @Nullable Recipe nextReady(){
            int start = recipe == null ? -1 : recipes.indexOf(recipe);
            for(int i = 1; i <= recipes.size; i++){
                Recipe r = recipes.get((start + i) % recipes.size);
                if(ready(r)) return r;
            }
            return null;
        }

        /** Power per tick wanted right now: the recipe's tier power times the overclock factor. */
        public float powerUse(){
            return shouldConsume() ? powerNeeded() : 0f;
        }

        /** Power per tick the current recipe needs to run (0 without a recipe). */
        public float powerNeeded(){
            return recipe == null ? 0f : recipe.power() * overclockPower[overclock];
        }

        /** Has power, but not enough of it: the machine stops instead of slowing down. */
        public boolean underpowered(){
            return recipe != null && power != null && !cheating() && power.status < minSatisfaction;
        }

        @Override
        public float efficiencyScale(){
            if(underpowered() || heatShort() || pressurizing()) return 0f;
            float heatSpeed = recipe != null && recipe.heatScales && !cheating() ? (heatNeeded() <= 0f ? recipe.maxHeatBoost : Math.min(heat / heatNeeded(), recipe.maxHeatBoost)) : 1f;
            return super.efficiencyScale() * heatSpeed * (filtered() ? recipe.filterBoost : 1f);
        }

        @Override
        public boolean shouldConsume(){
            if(recipe == null || !enabled || catalystMissing() || unlearned()) return false;
            for(ItemStack out : recipe.outputs) if(items.get(out.item) + out.amount > itemCapacity) return false;
            for(LiquidStack out : recipe.liquidOutputs) if(!recipe.vents(out.liquid) && liquids.get(out.liquid) >= liquidCapacity - 0.001f) return false;
            return true;
        }

        @Override
        public void updateTile(){
            if(feedsFromCore) takeFromCore();
            if(usesHeat) heat = calculateHeat(sideHeat);
            boolean cryo = Augmentation.effects(this).cryoFree;
            if(cryo != cryoFree){
                cryoFree = cryo;
                activate(recipe);
            }
            if(usesPressure) pressure = Chemistry.pressure(this, pressure, recipe != null && recipe.pressure > 0f && enabled && shouldConsume(),
                pressurizeSpeed, depressurizeSpeed);
            //automatic with one recipe: that recipe is always the running one, so its missing inputs are reported
            if(auto() && recipe == null && recipes.size == 1) activate(recipes.first());
            //automatic: keep the running recipe while it has its inputs, otherwise switch to one that does
            if(auto() && (recipe == null || !ready(recipe))){
                Recipe next = nextReady();
                if(next != null) activate(next);
            }
            super.updateTile();
            if(usesHeatOut){
                float target = recipe == null ? 0f : recipe.heatOut * Math.min(efficiency, 1f);
                heatOut = Mathf.approachDelta(heatOut, target, heatOutWarmup * Math.max(target, heatOut));
            }
            leaking = null;
            if(recipe == null) return;
            if(efficiency > 0f){
                float scale = edelta() * overclockSpeed[overclock];
                for(LiquidStack out : recipe.liquidOutputs){
                    float room = liquidCapacity - liquids.get(out.liquid);
                    if(room < out.amount * scale && recipe.vents(out.liquid)){
                        ZeroDischarge.discharge(team);
                        if(Chemistry.toxic(out.liquid)) leaking = out.liquid;
                    }
                    handleLiquid(this, out.liquid, Math.min(out.amount * scale, room));
                }
                if(leaking != null) Chemistry.leak(this, leaking);
            }
            for(int i = 0; i < recipe.liquidOutputs.length; i++) dumpLiquid(recipe.liquidOutputs[i].liquid, 2f, recipe.sideOf(i));
            //liquid left from a previous recipe leaves too
            if(hasLiquids){
                for(Liquid liquid : content.liquids()){
                    if(liquids.get(liquid) <= 0.001f || recipe.makesLiquid(liquid)) continue;
                    if(!(auto() ? usesLiquid(liquid) : recipe.usesLiquid(liquid))) dumpLiquid(liquid, 2f);
                }
            }
        }

        /** Waste Recovery modules: part of the waste this machine makes is turned back into the acid its recipe consumes. */
        @Override
        public void handleLiquid(Building source, Liquid liquid, float amount){
            if(source == this && recipe != null) amount = Chemistry.recoverWaste(this, liquid, amount, recipe.acid());
            super.handleLiquid(source, liquid, amount);
        }

        @Override
        public boolean acceptLiquid(Building source, Liquid liquid){
            boolean wanted = auto() ? usesLiquid(liquid) : recipe != null && recipe.usesLiquid(liquid);
            return wanted && liquids.get(liquid) < liquidCapacity;
        }

        @Override
        public float getProgressIncrease(float base){
            return recipe == null ? 0f : super.getProgressIncrease(recipe.time / overclockSpeed[overclock]);
        }

        @Override
        public boolean acceptItem(Building source, Item item){
            return wanted(item) && items.get(item) < itemCapacity;
        }

        @Override
        public void craft(){
            if(recipe == null) return;
            consume();
            if(recipe.milestone != null && !state.rules.infiniteResources && !state.rules.editor){
                if(Milestones.reach(team, recipe.milestone) && player != null && player.team() == team) Milestones.announce(recipe.milestone);
                Milestones.reach(team, recipe.route());
            }
            if(recipe.discharge) ZeroDischarge.discharge(team);
            else if(recipe.usesAcid()) ZeroDischarge.acidCraft(team);
            if(recipe.catalyst != null && items.has(recipe.catalyst)) catalystUses = Chemistry.useCatalyst(this, recipe.catalyst, recipe.spentCatalyst, catalystUses, recipe.craftsPerCatalyst);
            if(recipe.heat > 0f && crucible != null && items.has(crucible) && ++crucibleUses >= craftsPerCrucible){
                items.remove(crucible, 1);
                crucibleUses = 0;
            }
            if(filtered() && ++filterUses >= recipe.craftsPerFilter){
                items.remove(recipe.filter, 1);
                filterUses = 0;
            }
            for(ItemStack out : recipe.outputs) for(int i = 0; i < out.amount; i++) offload(out.item);
            if(wasVisible) craftEffect.at(x, y);
            progress %= 1f;
            //automatic: take turns, so one busy input can't starve the others
            if(auto()){
                Recipe next = nextReady();
                if(next != null) activate(next);
            }
        }

        /** Products leave; so do leftovers from a previous recipe, so a recipe change never jams the machine. */
        @Override
        public void dumpOutputs(){
            dump();
        }

        @Override
        public boolean canDump(Building to, Item item){
            return !wanted(item) && !spentItems.contains(item);
        }

        @Override
        public void buildConfiguration(Table table){
            picking = fixed == null;
            Table body = new Table();
            recipeMenu(body);
            table.add(body).growX();
            table.row();
            table.table(t -> {
                t.left().margin(4f, 8f, 4f, 8f);
                if(autoSelect){
                    t.add("[lightgray]" + Core.bundle.get("eclipse-recipe.auto")).colspan(overclockSpeed.length + 1).left().wrap().width(330f).row();
                }
                if(!powered) return;
                t.add(Core.bundle.get("eclipse-recipe.overclock")).padRight(6f);
                for(int i = 0; i < overclockSpeed.length; i++){
                    int lvl = i;
                    t.button(roman(lvl), Styles.flatTogglet, () -> configure(configOf(fixed, lvl))).size(40f)
                        .disabled(b -> fixed == null && !autoSelect).checked(b -> level == lvl);
                }
                t.row();
                t.label(() -> recipe == null ? "" : Core.bundle.format("eclipse-recipe.overclock-info", Strings.autoFixed(overclockSpeed[overclock], 1),
                    Strings.autoFixed(powerNeeded() * 60f, 1))).colspan(overclockSpeed.length + 1).left();
            }).growX();
            table.row();
            //the wiki: this machine's recipes, or the chosen recipe's build example
            table.button(Core.bundle.get("eclipse-recipe.wiki"), Icon.book, Styles.flatt,
                () -> EclipseWiki.openAt(RecipeCrafter.this, fixed != null ? "build" : "recipes", fixed)).growX().height(40f).with(QolWidgets::iconText);
        }

        /**
         * The top of the menu. No recipe yet: the grid of recipes (one button per product; hover for the whole recipe).
         * A recipe chosen: that recipe in full, with "Pick another recipe" (back to the grid) and "Clear recipe" buttons.
         */
        void recipeMenu(Table body){
            body.clear();
            if(picking){
                Table grid = new Table().left();
                int n = 0;
                for(Recipe r : recipes.select(Recipe::available)){
                    ImageButton button = grid.button(Tex.whiteui, Styles.clearNoneTogglei, 32f, () -> {
                        configure(configOf(r, level));
                        picking = false;
                        recipeMenu(body);
                    }).size(46f).get();
                    button.getStyle().imageUp = new TextureRegionDrawable(r.output().uiIcon);
                    button.update(() -> button.setChecked(fixed == r));
                    button.addListener(new Tooltip(t -> t.background(Styles.black8).margin(8f).add(recipeLine(r))));
                    if(++n % 7 == 0) grid.row();
                }
                if(n == 0) grid.add("[lightgray]" + Core.bundle.get("eclipse-recipe.none")).wrap().width(260f).pad(8f);
                body.pane(Styles.smallPane, grid).maxHeight(46f * 5f).left().with(QolWidgets::releaseScroll).row();
                if(fixed != null){
                    body.button(Core.bundle.get("eclipse-recipe.cancel"), Icon.cancel, Styles.flatt, () -> {
                        picking = false;
                        recipeMenu(body);
                    }).growX().height(40f).with(QolWidgets::iconText).row();
                }
            }else{
                //the chosen recipe in full (touch screens have no hover); a recipe changed from elsewhere shows too
                Table chosen = new Table();
                showChosen(chosen);
                chosen.update(() -> {
                    if(shownRecipe != fixed){
                        showChosen(chosen);
                        resize(body);
                    }
                });
                body.add(chosen).left().pad(6f, 8f, 6f, 8f).row();
                body.table(t -> {
                    t.button(Core.bundle.get("eclipse-recipe.change"), Icon.refresh, Styles.flatt, () -> {
                        picking = true;
                        recipeMenu(body);
                    }).growX().height(40f).with(QolWidgets::iconText);
                    t.button(Core.bundle.get("eclipse-recipe.clear"), Icon.cancel, Styles.flatt, () -> {
                        configure(configOf(null, level));
                        picking = true;
                        recipeMenu(body);
                    }).growX().height(40f).with(QolWidgets::iconText);
                }).growX().row();
            }
            resize(body);
        }

        /** The game sizes a block's menu only when it opens: size it again when its contents change, or they spill out of it. */
        void resize(Table body){
            if(body.parent instanceof Table menu) menu.pack();
        }

        void showChosen(Table chosen){
            shownRecipe = fixed;
            chosen.clear();
            if(fixed != null) chosen.add(recipeLine(fixed)).left();
        }

        @Override
        public void updateTableAlign(Table table){
            BlockMenu.place(this, table);
        }

        @Override
        public void onConfigureClosed(){
            super.onConfigureClosed();
            BlockMenu.restore();
        }

        /** Tapping the machine again closes its menu and keeps the recipe (on a phone that is how menus get closed); Clear recipe clears it. */
        @Override
        public boolean onConfigureBuildTapped(Building other){
            if(this == other){
                deselect();
                return false;
            }
            return true;
        }

        @Override
        public Object config(){
            return fixed == null && level == 0 ? null : configOf(fixed, level);
        }

        //logic: @config reads the chosen recipe's product (not the packed number), @heat the heat arriving
        @Override
        public Object senseObject(LAccess sensor){
            if(sensor == LAccess.config) return fixed == null ? null : fixed.output();
            return super.senseObject(sensor);
        }

        @Override
        public double sense(LAccess sensor){
            if(sensor == LAccess.heat) return usesHeatOut && heatOut > 0f ? heatOut : heat;
            return super.sense(sensor);
        }

        @Override
        public void configure(Object value){
            super.configure(value);
            lastConfig = null; //only a pick sets what new machines get; picking a recipe here doesn't
        }

        @Override
        public void draw(){
            super.draw();
            if(EclipseSettings.productIcon.on()) drawProduct();
        }

        /** The game calls this for the block under the mouse, or the one tapped last on a touch screen. */
        @Override
        public void drawSelect(){
            super.drawSelect();
            if(!EclipseSettings.productIcon.on()) drawProduct();
        }

        void drawProduct(){
            if(recipe != null) Draw.rect(recipe.output().fullIcon, x, y, 4f + size * 2f, 4f + size * 2f);
        }

        @Override
        public byte version(){
            return 5;
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.s(fixed == null ? -1 : fixed.output().id);
            write.b(fixed != null && fixed.output() instanceof Liquid ? 1 : 0);
            write.b(level);
            write.f(pressure);
            write.i(catalystUses);
            write.i(filterUses);
            write.i(crucibleUses);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            if(wasChemicalReactor && revision == 1){
                float saved = progress;
                select(recipes.first(), 0);
                progress = saved;
                pressure = read.f();
                catalystUses = read.i();
            }else if(revision >= 1){
                short id = read.s();
                boolean liquid = revision >= 2 && read.b() == 1;
                int lvl = read.b();
                float saved = progress; //selecting resets progress; a loaded machine keeps it
                UnlockableContent product = id < 0 ? null : liquid ? content.liquid(id) : content.item(id);
                select(recipeFor(product), lvl);
                if(fixed == null) movedTo = movedTo(product);
                progress = saved;
                if(revision >= 3){
                    pressure = read.f();
                    catalystUses = read.i();
                }
                if(revision >= 4) filterUses = read.i();
                if(revision >= 5) crucibleUses = read.i();
            }else{
                //saved as a GenericCrafter (gear press, ore crusher before 1.0) or a heat producer: keep making the old product
                float saved = progress;
                select(recipes.first(), 0);
                progress = saved;
                if(wasHeatProducer) heatOut = read.f();
            }
        }
    }

    /** The build of machines with {@code heatOut} recipes: gives heat out of its front like a heater. */
    public class HeatOutBuild extends RecipeBuild implements HeatBlock{
        @Override
        public float heat(){
            return heatOut;
        }

        @Override
        public float heatFrac(){
            return recipe == null || recipe.heatOut <= 0f ? 0f : heatOut / recipe.heatOut;
        }
    }
}
