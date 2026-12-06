package eclipse.logic;

import arc.func.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.augments.*;
import eclipse.content.augments.AugmentationCoupler.*;
import eclipse.content.logistics.liquidanalyzer.*;
import eclipse.content.logistics.liquidanalyzer.LiquidAnalyzer.*;
import eclipse.content.machines.*;
import eclipse.content.machines.RecipeCrafter.*;
import eclipse.content.machines.combinedcycleturbine.*;
import eclipse.content.support.waveintelligencescanner.*;
import eclipse.content.support.waveintelligencescanner.WaveScanner.*;
import eclipse.content.support.worldengine.*;
import eclipse.content.support.worldengine.WorldEngine.*;
import eclipse.content.turrets.orbitalweaponsplatform.*;
import eclipse.content.turrets.orbitalweaponsplatform.OrbitalPlatform.*;
import eclipse.systems.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.logic.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.blocks.heat.*;
import mindustry.world.blocks.production.*;
import mindustry.world.blocks.production.HeatCrafter.*;

import static mindustry.Vars.*;

/**
 * ECLIPSE's logic instructions. Vanilla sensors (@heat, @progress, @config...) cover what fits them; these cover the rest:
 * <ul>
 * <li>{@code esensor result block field}: reads an ECLIPSE value ({@link Field}) from a block.</li>
 * <li>{@code econtrol block field value [value2]}: sets a machine's overclock or recipe, or aims the Orbital Platform.
 * Like vanilla control, the block must be linked to the processor.</li>
 * <li>{@code recipe result item field index}: what the ECLIPSE machine making an item needs (machine, time, power...).</li>
 * </ul>
 * {@link #fields(Block)} lists what a block answers; the wiki shows it on every block page.
 */
public class EclipseLogic{
    /** What esensor reads, and which blocks answer it. Blocks that don't have a value return null (and 0 when used as a number). */
    public enum Field{
        /** Why a crafter is stopped, as a number: 0 working (see the wiki for the rest). */
        status(b -> b instanceof GenericCrafter),
        /** 1 if the crafter is stopped by a problem (not just warming up), else 0. */
        stalled(b -> b instanceof GenericCrafter),
        /** The item or liquid a stopped crafter waits for or can't get rid of. */
        missing(b -> b instanceof GenericCrafter),
        /** The product of the chosen recipe (universal machines). */
        recipe(b -> b instanceof RecipeCrafter),
        /** Overclock level 0-3 (universal machines). */
        overclock(b -> b instanceof RecipeCrafter),
        /** Heat the block has or receives. */
        heat(b -> b instanceof HeatProducer || MachineIO.needsHeat(b) || b instanceof HeatConductor || b instanceof AugmentationCoupler
            || b instanceof CombinedCycleTurbine || b instanceof RecipeCrafter rc && rc.usesHeatOut),
        /** Pressure built up, 0-1. */
        pressure(b -> b instanceof Chemistry.Machine c && c.usesPressure()),
        /** Crafts left before the catalyst in the machine runs out. */
        catalyst(b -> b instanceof Chemistry.Machine c && c.usesCatalyst()),
        /** Charge of the Orbital Platform, or World Engine build progress, 0-1. */
        charge(b -> b instanceof OrbitalPlatform || b instanceof WorldEngine),
        /** World Engine: energy in its store. */
        stored(b -> b instanceof WorldEngine),
        /** World Engine: construction stage (6 when complete). */
        stage(b -> b instanceof WorldEngine),
        /** Orbital Platform: target tile, or -1. */
        targetX(b -> b instanceof OrbitalPlatform), targetY(b -> b instanceof OrbitalPlatform),
        /** Wave Scanner (powered): next wave's ground units, aircraft, bosses and seconds until it comes. */
        waveGround(b -> b instanceof WaveScanner), waveAir(b -> b instanceof WaveScanner), waveBoss(b -> b instanceof WaveScanner),
        waveTime(b -> b instanceof WaveScanner),
        /** Augmentation couplers: working modules. */
        modules(b -> b instanceof AugmentationCoupler),
        /** Crafts left on the filter in the machine (0 without one). */
        filter(b -> b instanceof RecipeCrafter rc && rc.recipes.contains(r -> r.filter != null)),
        /** Spent catalyst waiting in the machine to be taken out. */
        spent(b -> b instanceof RecipeCrafter rc && rc.spentItems.size > 0),
        /** The toxic gas the machine is venting right now, or null. */
        leaking(b -> b instanceof RecipeCrafter rc && rc.recipes.contains(r -> Structs.contains(r.liquidOutputs, s -> r.vents(s.liquid) && Chemistry.toxic(s.liquid)))),
        /** Liquid Analyzer: the liquid that passed last, or null. */
        liquid(b -> b instanceof LiquidAnalyzer);

        public static final Field[] all = values();
        public final Boolf<Block> answeredBy;

        Field(Boolf<Block> answeredBy){
            this.answeredBy = answeredBy;
        }
    }

    /** What econtrol sets, and which blocks take it. */
    public enum Setting{
        /** Overclock level 0-3 (universal machines). */
        overclock(b -> b instanceof RecipeCrafter),
        /** Recipe by its product item or liquid (universal machines); null clears it. */
        recipe(b -> b instanceof RecipeCrafter),
        /** Orbital Platform target tile (x, y); a negative x clears it. */
        target(b -> b instanceof OrbitalPlatform);

        public static final Setting[] all = values();
        public final Boolf<Block> takenBy;

        Setting(Boolf<Block> takenBy){
            this.takenBy = takenBy;
        }
    }

    /** What the recipe instruction reports. */
    public enum RecipeField{
        /** The ECLIPSE machine that makes it. */
        machine,
        /** Seconds per craft, at base speed. */
        time,
        /** Amount made per craft. */
        amount,
        /** Power per second while running. */
        power,
        /** Power tier 1-5 (0 for machines outside the tier system). */
        tier,
        /** Number of item and liquid inputs. */
        inputs,
        /** The index-th input (items first, then liquids). */
        input,
        /** Amount of the index-th input per craft. */
        inputAmount
    }

    public static void register(){
        LAssembler.customParsers.put("esensor", t -> {
            ESensorStatement s = new ESensorStatement();
            if(t.length > 1) s.result = t[1];
            if(t.length > 2) s.target = t[2];
            if(t.length > 3) s.field = parse(Field.class, t[3], Field.status);
            s.afterRead();
            return s;
        });
        LAssembler.customParsers.put("econtrol", t -> {
            EControlStatement s = new EControlStatement();
            if(t.length > 1) s.setting = parse(Setting.class, t[1], Setting.overclock);
            if(t.length > 2) s.target = t[2];
            if(t.length > 3) s.p1 = t[3];
            if(t.length > 4) s.p2 = t[4];
            s.afterRead();
            return s;
        });
        LAssembler.customParsers.put("recipe", t -> {
            RecipeStatement s = new RecipeStatement();
            if(t.length > 1) s.result = t[1];
            if(t.length > 2) s.item = t[2];
            if(t.length > 3) s.field = parse(RecipeField.class, t[3], RecipeField.machine);
            if(t.length > 4) s.index = t[4];
            s.afterRead();
            return s;
        });
        LogicIO.allStatements.add(ESensorStatement::new);
        LogicIO.allStatements.add(EControlStatement::new);
        LogicIO.allStatements.add(RecipeStatement::new);
    }

    static <T extends Enum<T>> T parse(Class<T> type, String name, T def){
        for(T t : type.getEnumConstants()) if(t.name().equals(name)) return t;
        return def;
    }

    /** The esensor fields a block answers, for the wiki. */
    public static Seq<Field> fields(Block b){
        return Seq.with(Field.all).select(f -> f.answeredBy.get(b));
    }

    /** The econtrol settings a block accepts, for the wiki. */
    public static Seq<Setting> settings(Block b){
        return Seq.with(Setting.all).select(s -> s.takenBy.get(b));
    }

    /** Scratch status for the machine fields (logic runs on one thread). */
    static final MachineStatus.Status status = new MachineStatus.Status();

    /** An ECLIPSE value of a building into a logic variable: a number, a content, or null when the block doesn't have it. */
    static void sense(Building b, Field f, LVar out){
        if(!f.answeredBy.get(b.block)){
            out.setobj(null);
        }else if(f == Field.missing){
            out.setobj(MachineStatus.of(b, status).content);
        }else if(f == Field.recipe){
            RecipeBuild r = (RecipeBuild)b;
            out.setobj(r.recipe == null ? null : r.recipe.output());
        }else if(f == Field.leaking){
            out.setobj(((RecipeBuild)b).leaking);
        }else if(f == Field.liquid){
            out.setobj(((AnalyzerBuild)b).last);
        }else{
            double v = number(b, f);
            if(Double.isNaN(v)){
                out.setobj(null);
            }else{
                out.setnum(v);
            }
        }
    }

    /** A numeric field of a building whose block answers it ({@link Field#answeredBy}); NaN for the content fields. */
    static double number(Building b, Field f){
        switch(f){
            case status -> {
                return MachineStatus.of(b, status).kind.ordinal();
            }
            case stalled -> {
                return MachineStatus.of(b, status).problem() ? 1 : 0;
            }
            case overclock -> {
                return ((RecipeBuild)b).level;
            }
            case heat -> {
                if(b instanceof RecipeBuild r) return r.heatOut > 0f ? r.heatOut : r.heat;
                if(b instanceof HeatCrafterBuild h) return h.heat;
                return ((HeatBlock)b).heat();
            }
            case pressure -> {
                return ((Chemistry.Build)b).pressure();
            }
            case catalyst -> {
                return Chemistry.craftsLeft(b);
            }
            case charge -> {
                return b instanceof OrbitalBuild o ? o.chargeFraction() : ((EngineBuild)b).progress();
            }
            case stored -> {
                return ((EngineBuild)b).stored;
            }
            case stage -> {
                return ((EngineBuild)b).stage;
            }
            case targetX, targetY -> {
                OrbitalBuild o = (OrbitalBuild)b;
                if(!o.validTarget()) return -1;
                Tile t = world.tile(o.target);
                return f == Field.targetX ? t.x : t.y;
            }
            case waveGround, waveAir, waveBoss, waveTime -> {
                ScannerBuild s = (ScannerBuild)b;
                if(!s.online() || !state.rules.waves) return -1;
                if(f == Field.waveTime) return state.wavetime / 60f;
                int n = 0;
                for(WaveInfo.Entry e : WaveInfo.nextWave()){
                    if(f == Field.waveBoss ? e.boss : (f == Field.waveAir) == e.type.flying) n += e.count;
                }
                return n;
            }
            case modules -> {
                return ((CouplerBuild)b).workingModules().size;
            }
            case filter -> {
                RecipeBuild r = (RecipeBuild)b;
                return r.filtered() ? r.recipe.craftsPerFilter - r.filterUses : 0;
            }
            case spent -> {
                RecipeBuild r = (RecipeBuild)b;
                int n = 0;
                for(Item item : ((RecipeCrafter)b.block).spentItems) n += r.items.get(item);
                return n;
            }
        }
        return Double.NaN;
    }

    /** Applies an econtrol setting; false if the block doesn't take it. */
    public static boolean control(Building b, Setting s, @Nullable Object v1, double n1, double n2){
        if(!s.takenBy.get(b.block)) return false;
        switch(s){
            case overclock -> {
                RecipeBuild r = (RecipeBuild)b;
                int level = Math.max(0, Math.min((int)n1, RecipeCrafter.overclockSpeed.length - 1));
                if(level != r.level) b.configureAny(RecipeCrafter.configOf(r.fixed, level));
                return true;
            }
            case recipe -> {
                RecipeBuild r = (RecipeBuild)b;
                RecipeCrafter rc = (RecipeCrafter)b.block;
                Recipe target = v1 instanceof UnlockableContent c ? rc.recipeFor(c) : null;
                if(target != r.fixed) b.configureAny(RecipeCrafter.configOf(target, r.level));
                return true;
            }
            case target -> {
                OrbitalBuild o = (OrbitalBuild)b;
                Tile t = n1 < 0 ? null : world.tile((int)n1, (int)n2);
                int pos = t == null ? -1 : t.pos();
                if(pos != o.target) b.configureAny(pos);
                return true;
            }
        }
        return false;
    }

    /** A value of the recipe making an item, into a logic variable; null when no ECLIPSE machine makes it. */
    static void recipe(@Nullable Object item, RecipeField f, int index, LVar out){
        RecipeTree.Source s = item instanceof Item it ? RecipeTree.sourceOf(it) : null;
        int items = s == null ? 0 : s.io.in.size, all = s == null ? 0 : items + s.io.liqIn.size;
        boolean indexed = f == RecipeField.input || f == RecipeField.inputAmount;
        if(s == null || indexed && (index < 0 || index >= all)){
            out.setobj(null);
            return;
        }
        switch(f){
            case machine -> out.setobj(s.io.block);
            case input -> out.setobj(index < items ? s.io.in.get(index).item : s.io.liqIn.get(index - items).liquid);
            case time -> out.setnum(s.io.seconds);
            case amount -> out.setnum(s.amount);
            case power -> out.setnum(s.io.powerUse * 60f);
            case tier -> out.setnum(s.io.tier());
            case inputs -> out.setnum(all);
            case inputAmount -> out.setnum(index < items ? s.io.in.get(index).amount : s.io.liqIn.get(index - items).amount * 60f * s.io.seconds);
        }
    }

    /** The ECLIPSE statements, with their shared enum picker. */
    abstract static class EStatement extends LStatement{
        /** A button naming the current choice; picking another sets it and rebuilds the statement (its fields may change). */
        <T extends Enum<T>> void picker(Table table, T[] values, Prov<T> current, Cons<T> set, float width){
            table.button(b -> {
                b.label(() -> current.get().name());
                b.clicked(() -> showSelect(b, values, current.get(), v -> {
                    set.get(v);
                    build(table);
                }, 2, c -> c.width(150f)));
            }, Styles.logict, () -> {}).size(width, 40f).color(table.color);
        }
    }

    public static class ESensorStatement extends EStatement{
        public String result = "result", target = "block1";
        public Field field = Field.status;

        @Override
        public void build(Table table){
            table.clearChildren();
            field(table, result, s -> result = s);
            table.add(" = ");
            picker(table, Field.all, () -> field, f -> field = f, 160f);
            table.add(" in ");
            field(table, target, s -> target = s);
        }

        @Override
        public LExecutor.LInstruction build(LAssembler b){
            LVar out = b.var(result), block = b.var(target);
            Field f = field;
            return exec -> {
                if(block.obj() instanceof Building build){
                    sense(build, f, out);
                }else{
                    out.setobj(null);
                }
            };
        }

        @Override
        public LCategory category(){
            return LCategory.block;
        }

        @Override
        public void write(StringBuilder b){
            b.append("esensor ").append(result).append(' ').append(target).append(' ').append(field.name());
        }
    }

    public static class EControlStatement extends EStatement{
        public Setting setting = Setting.overclock;
        public String target = "block1", p1 = "0", p2 = "0";

        @Override
        public void build(Table table){
            table.clearChildren();
            table.add(" set ");
            picker(table, Setting.all, () -> setting, s -> setting = s, 130f);
            table.add(" of ");
            field(table, target, s -> target = s);
            table.add(" to ");
            fields(table, setting == Setting.target ? "x" : "value", p1, s -> p1 = s);
            if(setting == Setting.target) fields(table, "y", p2, s -> p2 = s);
        }

        @Override
        public LExecutor.LInstruction build(LAssembler b){
            LVar block = b.var(target), v1 = b.var(p1), v2 = b.var(p2);
            Setting s = setting;
            return exec -> {
                if(!(block.obj() instanceof Building build)) return;
                if(!exec.privileged && (exec.build == null || !exec.build.validLink(build))) return;
                control(build, s, v1.obj(), v1.num(), v2.num());
            };
        }

        @Override
        public LCategory category(){
            return LCategory.block;
        }

        @Override
        public void write(StringBuilder b){
            b.append("econtrol ").append(setting.name()).append(' ').append(target).append(' ').append(p1).append(' ').append(p2);
        }
    }

    public static class RecipeStatement extends EStatement{
        public String result = "result", item = "@eclipse-copper-gear", index = "0";
        public RecipeField field = RecipeField.machine;

        @Override
        public void build(Table table){
            table.clearChildren();
            field(table, result, s -> result = s);
            table.add(" = ");
            picker(table, RecipeField.values(), () -> field, f -> field = f, 150f);
            table.add(" of ");
            field(table, item, s -> item = s);
            if(field == RecipeField.input || field == RecipeField.inputAmount) fields(table, "#", index, s -> index = s);
        }

        @Override
        public LExecutor.LInstruction build(LAssembler b){
            LVar out = b.var(result), it = b.var(item), idx = b.var(index);
            RecipeField f = field;
            return exec -> recipe(it.obj(), f, (int)idx.num(), out);
        }

        @Override
        public LCategory category(){
            return LCategory.operation;
        }

        @Override
        public void write(StringBuilder b){
            b.append("recipe ").append(result).append(' ').append(item).append(' ').append(field.name()).append(' ').append(index);
        }
    }
}
