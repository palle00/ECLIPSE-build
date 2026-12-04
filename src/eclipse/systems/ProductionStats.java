package eclipse.systems;

import arc.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.machines.RecipeCrafter.*;
import java.util.*;
import mindustry.ctype.*;
import mindustry.game.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.world.*;
import mindustry.world.blocks.heat.*;
import mindustry.world.blocks.power.*;
import mindustry.world.blocks.production.*;
import mindustry.world.blocks.storage.CoreBlock.*;

import static mindustry.Vars.*;

/**
 * Data for the production panel: for every item and liquid, how much the player's machines, drills and generators
 * make and use per second, the last minute of that as history, and totals since the world loaded; and the same for
 * power, by generator and consumer block. Sampled twice a second on every client.
 */
public class ProductionStats{
    /** Samples per second, and how many are kept: one minute of history. */
    public static final float interval = 30f;
    public static final int historySize = 120;

    /** One direction of material flow (made, or used): its rates, totals, history and the blocks behind it. */
    public static class Flow{
        /** Smoothed rates per second (about the last three seconds). */
        public final ObjectFloatMap<UnlockableContent> rate = new ObjectFloatMap<>();
        /** Amounts since the world loaded. */
        public final ObjectFloatMap<UnlockableContent> total = new ObjectFloatMap<>();
        /** Per material, per block: what each kind of building makes or uses per second right now, and how many of them do. */
        public final ObjectMap<UnlockableContent, ObjectFloatMap<Block>> by = new ObjectMap<>();
        public final ObjectMap<UnlockableContent, ObjectIntMap<Block>> byCount = new ObjectMap<>();
        final ObjectMap<UnlockableContent, float[]> rings = new ObjectMap<>();
        /** The current sample, and one building's part of it. */
        final ObjectFloatMap<UnlockableContent> sample = new ObjectFloatMap<>(), one = new ObjectFloatMap<>();

        void clear(){
            rate.clear();
            total.clear();
            by.clear();
            byCount.clear();
            rings.clear();
        }

        void startSample(){
            sample.clear();
            for(var m : by.values()) m.clear();
            for(var m : byCount.values()) m.clear();
        }

        /** Adds one building's part (in `one`) to the sample, and empties `one` for the next building. */
        void add(Block block){
            for(var e : one){
                sample.increment(e.key, 0f, e.value);
                by.get(e.key, ObjectFloatMap::new).increment(block, 0f, e.value);
                byCount.get(e.key, ObjectIntMap::new).increment(block);
            }
            one.clear();
        }

        /** Blends the sample into the rates, and adds it to the totals and the history (one value per tracked material). */
        void record(){
            blend(rate, sample);
            for(var e : sample) total.increment(e.key, 0f, e.value * interval / 60f);
            for(var e : rate) if(!rings.containsKey(e.key)) rings.put(e.key, new float[historySize]);
            for(var e : rings) e.value[head] = rate.get(e.key, 0f);
        }

        /** The recorded history of a material's rate, oldest first; empty before the first sample. */
        public float[] history(UnlockableContent c){
            return ordered(rings.get(c));
        }
    }

    /** What machines make from wastes and spent catalysts (part of {@link #made}): see {@link eclipse.content.machines.Recipe#recovers()}. */
    public static final Flow made = new Flow(), used = new Flow(), recovered = new Flow();
    static int head, filled;

    /** Power, per second: made, wanted, in batteries, battery capacity, and how much of the demand is met (0-1). */
    public static float powerMade, powerUsed, powerStored, powerCapacity, satisfaction = 1f;
    static final float[] histPowerMade = new float[historySize], histPowerUsed = new float[historySize];
    /** Power per second by block, and how many of each block are running. */
    public static final ObjectFloatMap<Block> powerByGenerator = new ObjectFloatMap<>(), powerByConsumer = new ObjectFloatMap<>();
    public static final ObjectIntMap<Block> generatorCount = new ObjectIntMap<>(), consumerCount = new ObjectIntMap<>();

    /** Machines that make things (crafters), how many of them are running, and the stopped ones grouped by block and reason. */
    public static int crafters, running;
    public static final Seq<Stall> stalls = new Seq<>();

    /** Stopped machines of one block for one reason (and the same missing or blocked material). */
    public static class Stall{
        public Block block;
        public MachineStatus.Status status;
        public int count;
    }
    static final float smoothing = 0.35f;
    static float timer;

    /** Samples the player's team on any client. Call on ClientLoadEvent. */
    public static void install(){
        Events.run(Trigger.update, () -> {
            if(!state.isGame() || player == null) return;
            if((timer += Time.delta) < interval) return;
            timer = 0f;
            sample(player.team());
        });
        Events.on(WorldLoadEvent.class, e -> clear());
    }

    public static void clear(){
        made.clear();
        used.clear();
        recovered.clear();
        head = filled = 0;
        Arrays.fill(histPowerMade, 0f);
        Arrays.fill(histPowerUsed, 0f);
        powerMade = powerUsed = powerStored = powerCapacity = 0f;
        satisfaction = 1f;
        stalls.clear();
        crafters = running = 0;
    }

    static final ObjectSet<PowerGraph> graphs = new ObjectSet<>();
    static final MachineStatus.Status status = new MachineStatus.Status();

    /** One sample of a team's rates, in one pass over its buildings: blended into the averages, added to the history and the totals. */
    public static void sample(Team team){
        made.startSample();
        used.startSample();
        recovered.startSample();
        crafters = running = 0;
        stalls.clear();
        powerByGenerator.clear();
        powerByConsumer.clear();
        generatorCount.clear();
        consumerCount.clear();
        graphs.clear();
        sampleMade = sampleUsed = sampleWanted = 0f;
        for(Building b : team.data().buildings){
            if(!b.isValid()) continue;
            sampleMaterials(b);
            sampleStall(b);
            samplePower(b);
        }
        stalls.sort(st -> -st.count);
        finishPower();
        record();
    }

    /** What a building makes and uses, added to the totals and to its block's share. */
    static void sampleMaterials(Building b){
        Rates.of(b, used.one, made.one);
        //the core's own refining (see CoreRefining), counted on the team's first core
        if(b instanceof CoreBuild && b == b.team.core()){
            var m = CoreRefining.made.get(b.team.id);
            var u = CoreRefining.used.get(b.team.id);
            if(m != null) for(var e : m) made.one.increment(e.key, 0f, e.value);
            if(u != null) for(var e : u) used.one.increment(e.key, 0f, e.value);
        }
        if(b instanceof RecipeBuild r && r.recipe != null && r.recipe.recovers()) recovered.one.putAll(made.one);
        made.add(b.block);
        used.add(b.block);
        recovered.add(b.block);
    }

    /** Crafters: counted, and a stopped one added to the group for its block and reason. */
    static void sampleStall(Building b){
        if(!(b.block instanceof GenericCrafter) || b.block instanceof HeatProducer) return;
        crafters++;
        MachineStatus.Status s = MachineStatus.of(b, status);
        if(s.problem()){
            stall(b.block, s).count++;
        }else{
            running++;
        }
    }

    /** The group of stopped machines of this block for this reason (and material); a new one if there is none yet. */
    static Stall stall(Block block, MachineStatus.Status s){
        for(Stall st : stalls){
            if(st.block == block && st.status.kind == s.kind && st.status.content == s.content) return st;
        }
        Stall st = new Stall();
        st.block = block;
        st.status = new MachineStatus.Status().copy(s);
        stalls.add(st);
        return st;
    }

    /** This sample's power so far: made, used, and wanted by consumers. */
    static float sampleMade, sampleUsed, sampleWanted;

    /** Power made (a generator's output) and used (what a consumer asks for, times how much of it its grid can give). */
    static void samplePower(Building b){
        if(b.power == null) return;
        graphs.add(b.power.graph);
        if(b instanceof PowerGenerator.GeneratorBuild g && g.getPowerProduction() > 0f){
            float out = g.getPowerProduction() * 60f * g.timeScale();
            powerByGenerator.increment(b.block, 0f, out);
            generatorCount.increment(b.block);
            sampleMade += out;
        }else if(b.block.consPower != null && !b.block.consPower.buffered && b.shouldConsumePower){ //as the grid: idle machines draw nothing
            float want = b.block.consPower.requestedPower(b) * 60f;
            if(want > 0f){
                powerByConsumer.increment(b.block, 0f, want);
                consumerCount.increment(b.block);
                sampleWanted += want;
                sampleUsed += want * b.power.graph.getSatisfaction();
            }
        }
    }

    /** Blends the sample's power into the averages, and reads the batteries of every grid it touched. */
    static void finishPower(){
        float ps = 0f, pc = 0f;
        for(PowerGraph g : graphs){
            ps += g.getLastPowerStored();
            pc += g.getLastCapacity();
        }
        powerMade = powerMade * (1f - smoothing) + sampleMade * smoothing;
        powerUsed = powerUsed * (1f - smoothing) + sampleUsed * smoothing;
        powerStored = ps;
        powerCapacity = pc;
        satisfaction = sampleWanted <= 0f ? 1f : Math.min(sampleUsed / sampleWanted, 1f);
    }

    /** Blends the sample into the averages, and adds it to the totals and the history, all at the same index. */
    static void record(){
        made.record();
        used.record();
        recovered.record();
        histPowerMade[head] = powerMade;
        histPowerUsed[head] = powerUsed;
        head = (head + 1) % historySize;
        filled = Math.min(filled + 1, historySize);
    }

    static void blend(ObjectFloatMap<UnlockableContent> avg, ObjectFloatMap<UnlockableContent> now){
        ObjectSet<UnlockableContent> keys = new ObjectSet<>();
        for(var e : avg) keys.add(e.key);
        for(var e : now) keys.add(e.key);
        for(UnlockableContent c : keys){
            float v = avg.get(c, 0f) * (1f - smoothing) + now.get(c, 0f) * smoothing;
            if(v < 0.001f){
                avg.remove(c, 0f);
            }else{
                avg.put(c, v);
            }
        }
    }

    public static float[] powerHistory(boolean madeSide){
        return ordered(madeSide ? histPowerMade : histPowerUsed);
    }

    static float[] ordered(@Nullable float[] ring){
        float[] out = new float[filled];
        if(ring == null) return out;
        for(int i = 0; i < filled; i++) out[i] = ring[(head - filled + i + historySize) % historySize];
        return out;
    }

    /** Average net rate (made - used) over the recorded history. */
    public static float averageNet(UnlockableContent c){
        float[] m = made.history(c), u = used.history(c);
        if(m.length == 0) return made.rate.get(c, 0f) - used.rate.get(c, 0f);
        float sum = 0f;
        for(int i = 0; i < m.length; i++) sum += m[i] - u[i];
        return sum / m.length;
    }

    /** Everything that has been made or used since the world loaded. */
    public static Seq<UnlockableContent> tracked(){
        ObjectSet<UnlockableContent> all = new ObjectSet<>();
        for(Flow f : new Flow[]{made, used}){
            for(var e : f.rate) all.add(e.key);
            for(var e : f.total) all.add(e.key);
        }
        return all.toSeq();
    }
}
