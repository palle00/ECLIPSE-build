package eclipse.systems;

import arc.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.machines.*;
import eclipse.content.machines.orecrusher.*;
import mindustry.ctype.*;
import mindustry.game.EventType.*;
import mindustry.game.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;
import mindustry.world.blocks.storage.CoreBlock.*;

import static mindustry.Vars.*;

/**
 * Cores refine the ore minerals they hold into metal, at the Ore Crusher's ratio (one copper per chalcocite) but slowly:
 * each core refines up to {@link #perTile} of every mineral per second for each tile it covers, so a Core: Shard does
 * 3 a second. That covers the early game; past it, refining lines are faster and give more metal per ore.
 */
public class CoreRefining{
    public static final float perTile = 1f / 3f;

    /** Ore mineral → the Ore Crusher's recipe for it (one mineral in, one metal out), found on first use. */
    static final ObjectMap<Item, Recipe> recipes = new ObjectMap<>();
    /** Refining carried over between seconds, per team and mineral. */
    static final IntMap<ObjectFloatMap<Item>> budget = new IntMap<>();
    /** What each team's cores refined in the last second, for the production panel. */
    public static final IntMap<ObjectFloatMap<UnlockableContent>> made = new IntMap<>(), used = new IntMap<>();
    static float timer;

    public static void init(){
        Events.on(WorldLoadEvent.class, e -> {
            budget.clear();
            made.clear();
            used.clear();
        });
        Events.run(Trigger.update, () -> {
            if(!state.isPlaying() || net.client()) return;
            if((timer += Time.delta) < 60f) return;
            timer -= 60f;
            if(recipes.isEmpty()) findRecipes();
            for(Teams.TeamData data : state.teams.getActive()) refine(data);
        });
    }

    static void findRecipes(){
        ObjectSet<Item> ores = new ObjectSet<>();
        for(Block b : content.blocks()) if((b instanceof OreBlock || b instanceof StaticWall) && b.itemDrop != null) ores.add(b.itemDrop);
        for(Recipe r : ((RecipeCrafter)OreCrusher.oreCrusher).recipes){
            if(r.inputs.length == 1 && r.outputs.length == 1 && r.liquidInputs.length == 0 && ores.contains(r.inputs[0].item)) recipes.put(r.inputs[0].item, r);
        }
    }

    static void refine(Teams.TeamData data){
        CoreBuild core = data.core();
        ObjectFloatMap<UnlockableContent> madeNow = made.get(data.team.id, ObjectFloatMap::new), usedNow = used.get(data.team.id, ObjectFloatMap::new);
        madeNow.clear();
        usedNow.clear();
        if(core == null) return;
        float rate = 0f;
        for(CoreBuild c : data.cores) rate += c.block.size * c.block.size * perTile;
        ObjectFloatMap<Item> left = budget.get(data.team.id, ObjectFloatMap::new);
        for(var e : recipes){
            ItemStack in = e.value.inputs[0], out = e.value.outputs[0];
            float can = left.get(e.key, 0f) + rate;
            int batches = Math.min((int)(can / in.amount), core.items.get(e.key) / in.amount);
            batches = Math.min(batches, Math.max(core.storageCapacity - core.items.get(out.item), 0) / out.amount);
            if(batches > 0){
                core.items.remove(e.key, batches * in.amount);
                core.items.add(out.item, batches * out.amount);
                usedNow.put(e.key, batches * in.amount);
                madeNow.increment(out.item, 0f, batches * out.amount);
            }
            //unused refining carries over for at most a second, so an empty core doesn't bank it
            left.put(e.key, Math.min(can - batches * in.amount, rate));
        }
    }
}
