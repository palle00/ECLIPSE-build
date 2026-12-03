package eclipse.systems;

import arc.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.augments.closedloopprocessing.*;
import eclipse.content.machines.RecipeCrafter.*;
import mindustry.game.EventType.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.blocks.power.*;
import mindustry.world.blocks.production.*;

import static mindustry.Vars.*;

/**
 * The zero-discharge milestone: ten minutes in which a team discharges nothing, while at least 30 acid-consuming crafts
 * run. Discharge is a vented output nothing took (flue gas included), anything the Flare Stack burns, and neutralized
 * acidic waste. Liquid voids are sandbox-only, and milestones don't run in sandbox. Reward: the milestone and one
 * Closed-Loop Processing module in the core.
 */
public class ZeroDischarge{
    public static final String id = "zero-discharge";
    /** Clean game time needed, in ticks, and the acid-consuming crafts that must run in it. */
    public static final float window = 10f * 60f * 60f;
    public static final int craftsNeeded = 30;

    static final IntFloatMap clean = new IntFloatMap();
    static final IntIntMap acidCrafts = new IntIntMap();
    static float scanTimer;

    public static void init(){
        Events.on(WorldLoadEvent.class, e -> {
            clean.clear();
            acidCrafts.clear();
        });
        Events.run(Trigger.update, () -> {
            if(!state.isPlaying() || state.rules.editor || state.rules.infiniteResources) return;
            scanTimer += Time.delta;
            boolean scan = scanTimer >= 60f;
            if(scan) scanTimer = 0f;
            for(Teams.TeamData data : state.teams.getActive()){
                if(scan) scanVents(data.team);
                clean.increment(data.team.id, 0f, Time.delta);
                check(data.team);
            }
        });
    }

    /** Something of the team's was vented, flared or neutralized: the clean window starts over. */
    public static void discharge(Team team){
        clean.put(team.id, 0f);
        acidCrafts.put(team.id, 0);
    }

    /** A craft that consumed acid (a reason to care about waste at all). */
    public static void acidCraft(Team team){
        acidCrafts.increment(team.id);
    }

    public static float cleanTime(Team team){
        return clean.get(team.id, 0f);
    }

    /** Fixed generators and heaters vent their flue gas when it can't leave: a full output while running is discharge. */
    static void scanVents(Team team){
        for(Building b : team.data().buildings){
            if(b instanceof RecipeBuild || b.liquids == null || b.efficiency <= 0f) continue;
            Liquid out = b.block instanceof GenericCrafter g && g.outputLiquid != null ? g.outputLiquid.liquid
                : b.block instanceof ConsumeGenerator cg && cg.outputLiquid != null ? cg.outputLiquid.liquid : null;
            if(out != null && b.liquids.get(out) >= b.block.liquidCapacity - 0.01f){
                discharge(team);
                return;
            }
        }
    }

    static void check(Team team){
        if(cleanTime(team) < window || acidCrafts.get(team.id, 0) < craftsNeeded) return;
        if(!Milestones.reach(team, id)) return;
        if(!net.client() && team.core() != null) team.core().items.add(ClosedLoopProcessing.closedLoopProcessing, 1);
        if(player != null && player.team() == team) Milestones.announce(id);
    }
}
