package eclipse.setup;

import arc.*;
import arc.math.*;
import arc.struct.*;
import eclipse.*;
import eclipse.content.planets.hive.*;
import eclipse.content.planets.ironhold.*;
import eclipse.content.planets.tide.*;
import eclipse.content.units.swarm.*;
import eclipse.content.units.tide.*;
import eclipse.ui.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.units.strikeline.StrikeLine.*;
import static eclipse.content.units.tankline.TankLine.*;
import static mindustry.Vars.*;

/**
 * The factions join the waves of every custom game and campaign sector. The map's own (vanilla) waves keep running every
 * wave; the factions come on top of them in their own rhythms, so they take turns instead of stacking: the Swarm every
 * 2nd wave, the Dominion every 3rd, the Tide every 5th; every 6th wave the Swarm and the Dominion arrive together, and
 * every 10th the Tide joins the Swarm.
 * Applied once per game, on a new game or the first load of an older save (tag "eclipse-faction" in the rules, so the save
 * keeps it; an older save with only the first two factions gets the Tide added). PvP and the editor are never touched.
 * Each faction's own planet gets only that faction. On Serpulo's campaign sectors everything but each faction's first unit
 * comes later ({@link #campaignWaves}).
 */
public class FactionWaves{
    public static final String tag = "eclipse-faction";
    /** Wave rhythm of each faction: the Swarm on waves 2, 4, 6...; the Dominion on waves 3, 6, 9... (0-based wave indices). */
    public static final int swarmSpacing = 2, swarmPhase = 1, dominionSpacing = 3, dominionPhase = 2, tideSpacing = 5, tidePhase = 4;

    /**
     * A faction's own world: only that faction attacks. Checked on every load, not once: the game
     * writes fresh vanilla waves when it invades a captured sector, and those are replaced too.
     */
    static boolean applyFactionWorld(){
        Planet planet = state.rules.planet;
        if(planet != TidePlanet.tide && planet != HivePlanet.hive && planet != IronholdPlanet.ironhold) return false;
        Seq<SpawnGroup> base = planet == TidePlanet.tide ? tideWorldWaves() : planet == HivePlanet.hive ? swarmWorldWaves() : dominionWorldWaves();
        Seq<SpawnGroup> own = planet == TidePlanet.tide ? new Seq<>(base).addAll(subWorldWaves()) : base;
        ObjectSet<UnitType> ownTypes = new ObjectSet<>(), baseTypes = new ObjectSet<>();
        base.each(g -> baseTypes.add(g.type));
        own.each(g -> ownTypes.add(g.type));
        String worldTag = planet == TidePlanet.tide ? "tide-world" : planet == HivePlanet.hive ? "swarm-world" : "dominion-world";
        //already only this faction (and tagged): leave it, so a saved wave list keeps its exact groups
        //(an older save missing a unit type added since, like Scrabba or the Lamprey, gets the current list, and so does
        //a Tide save whose submarines have the spawn points of another map: up to 1.2.7 they never came)
        if(worldTag.equals(state.rules.tags.get(tag)) && !state.rules.spawns.contains(g -> !ownTypes.contains(g.type))
            && !baseTypes.toSeq().contains(t -> !state.rules.spawns.contains(g -> g.type == t))
            && (planet != TidePlanet.tide || samePins(own, state.rules.spawns) && samePins(state.rules.spawns, own))) return true;
        //one list serves every sector: near the start sector everything after the opening group comes later (15 waves
        //there, none on the far side), so the start sector doesn't meet a T5 boss by wave 25-30
        int delay = worldDelay();
        if(delay > 0) for(int i = 1; i < own.size; i++) if(own.get(i).begin > 0) own.get(i).begin += delay;
        state.rules.spawns = own;
        state.rules.tags.put(tag, worldTag);
        if(!headless && EclipseSettings.announce()) ui.showInfoToast(Core.bundle.get("eclipse-factions-" + worldTag), 6f);
        return true;
    }

    /**
     * Whether shared waves are fair to change: always outside PvP; in PvP only when the wave team is nobody's side
     * (owns no core), since the waves then attack every team alike. Also used by the ECLIPSE wave event.
     */
    public static boolean neutralWaves(){
        return !state.rules.pvp || state.rules.waveTeam.cores().isEmpty();
    }

    /** Applies the factions whenever a game starts or a save loads. */
    public static void init(){
        Events.on(EventType.PlayEvent.class, e -> apply());
        //custom-game saves from before the factions get them the first time they load (once: the tag marks it)
        Events.on(EventType.WorldLoadEndEvent.class, e -> apply());
    }

    /** New custom game, PvP map with waves or campaign sector: the map's waves stay, and the factions join them in their own rhythms. */
    public static void apply(){
        if(net.client() || state.rules.editor || !state.rules.waves || !neutralWaves()) return;
        //the game lists a map's spawn points only after WorldLoadEndEvent: until then they are the last map's
        spawner.reset();
        if(!applyFactionWorld()) addFactions();
        keepOffDeepWater();
    }

    /** How much tougher faction units are on Erekir, whose turrets and units are far stronger than Serpulo's (Breach alone
     * out-damages Serpulo's early turrets several times over). Given as wave shields, so the units themselves are unchanged. */
    public static final float erekirToughness = 3f;

    /** Whether the current map is on Erekir (a campaign sector or a custom game on an Erekir map). */
    public static boolean onErekir(){
        return state.rules.planet == Planets.erekir;
    }

    /**
     * Faction groups made ready for the current planet: on Erekir each unit gets wave shields worth (erekirToughness - 1)
     * times its health, so it is about three times as tough. Unchanged elsewhere.
     */
    public static Seq<SpawnGroup> local(Seq<SpawnGroup> groups){
        if(onErekir()) for(SpawnGroup g : groups) g.shields += g.type.health * (erekirToughness - 1f);
        return groups;
    }

    /** In the tag of a Serpulo sector that has the campaign's schedule. */
    static final String laterTag = "+later";

    /** Whether this is a campaign sector on Serpulo, where the factions' heavier units come later. */
    static boolean onSerpuloSector(){
        return state.rules.sector != null && state.rules.sector.planet == Planets.serpulo;
    }

    /**
     * Gives a Serpulo sector the campaign's schedule, once. A sector in progress swaps its old faction groups for it; the
     * map's own groups stay, ECLIPSE units in them too.
     */
    static void addCampaignFactions(){
        String done = state.rules.tags.get(tag);
        if(done != null && done.contains(laterTag)) return;
        Seq<SpawnGroup> old = swarmWaves().addAll(dominionWaves()).addAll(tideWaves()).addAll(subGroups());
        Seq<SpawnGroup> own = done == null ? state.rules.spawns
            : state.rules.spawns.select(g -> !old.contains(o -> o.type == g.type && o.begin == g.begin && o.spacing == g.spacing));
        state.rules.spawns = new Seq<>(own).addAll(oneSpawnEach(campaignWaves()));
        state.rules.tags.put(tag, "swarm+dominion+tide+scrabba+lamprey" + laterTag);
        if(!headless && EclipseSettings.announce()) ui.showInfoToast(Core.bundle.get(done == null ? "eclipse-factions-start" : "eclipse-factions-later"), 6f);
    }

    /** Health from which a unit is a heavy one: the T4s and the bosses. */
    static final float heavyHealth = 7000f;

    /**
     * A group comes from every spawn point at once, so a map with four would get four Annihilators where another gets one.
     * Each heavy group is pinned to one spawn instead, the next one to the next. (Walkers only to a spawn on land.)
     */
    static Seq<SpawnGroup> oneSpawnEach(Seq<SpawnGroup> groups){
        Seq<Tile> spawns = spawner.getSpawns(), land = spawns.select(t -> !t.floor().isDeep());
        if(spawns.size < 2) return groups;
        int next = 0;
        for(SpawnGroup g : groups){
            if(g.type.health < heavyHealth) continue;
            Seq<Tile> usable = drowns(g.type) ? land : spawns;
            if(usable.any()) g.spawn = usable.get(next++ % usable.size).pos();
        }
        return groups;
    }

    static boolean drowns(UnitType t){
        return !t.flying && !t.hovering && !t.naval && t.canDrown;
    }

    static void addFactions(){
        if(onSerpuloSector()){
            addCampaignFactions();
            return;
        }
        String done = state.rules.tags.get(tag);
        if(done == null){
            //a new list, so the map's own wave list is never changed
            state.rules.spawns = new Seq<>(state.rules.spawns).addAll(local(swarmWaves())).addAll(local(dominionWaves())).addAll(local(tideWaves())).addAll(local(subWaves()));
            state.rules.tags.put(tag, "swarm+dominion+tide+scrabba+lamprey");
            if(!headless && EclipseSettings.announce()) ui.showInfoToast(Core.bundle.get("eclipse-factions-start"), 6f);
            return;
        }
        if(!done.contains("tide")){
            //an older save that has the Swarm and the Dominion: the Tide joins (with its Lampreys)
            state.rules.spawns = new Seq<>(state.rules.spawns).addAll(local(tideWaves())).addAll(local(subWaves()));
            done += "+tide+lamprey";
            state.rules.tags.put(tag, done);
            if(!headless && EclipseSettings.announce()) ui.showInfoToast(Core.bundle.get("eclipse-factions-tide"), 6f);
        }
        if(!done.contains("scrabba")){
            //an older save from before Scrabba and the Lamprey: they join their factions' rhythms
            Seq<SpawnGroup> newcomers = swarmWaves().select(g -> g.type == Swarm.scrabba);
            if(!done.contains("lamprey")) newcomers.addAll(tideWaves().select(g -> g.type == Tide.lamprey));
            state.rules.spawns = new Seq<>(state.rules.spawns).addAll(local(newcomers));
            state.rules.tags.put(tag, done + "+scrabba" + (done.contains("lamprey") ? "" : "+lamprey"));
            if(!headless && EclipseSettings.announce()) ui.showInfoToast(Core.bundle.get("eclipse-factions-newcomers"), 6f);
        }
    }

    /**
     * ECLIPSE ground units that come from every spawn point would drown at one on deep water: on a map with such a spawn,
     * each of those groups is pinned to every land spawn instead (none at all if every spawn is on deep water).
     * Runs on every load, so older saves are fixed too; pinned groups are left alone the next time.
     */
    static void keepOffDeepWater(){
        Seq<Tile> spawns = spawner.getSpawns(), land = spawns.select(t -> !t.floor().isDeep());
        if(land.size == spawns.size) return;
        Seq<SpawnGroup> out = new Seq<>();
        for(SpawnGroup g : state.rules.spawns){
            if(g.spawn != -1 || !drowns(g.type) || !EclipseMod.owns(g.type)){
                out.add(g);
                continue;
            }
            for(Tile spawn : land){
                SpawnGroup c = g.copy();
                c.spawn = spawn.pos();
                out.add(c);
            }
        }
        state.rules.spawns = out;
    }

    //They join the map's waves, so they are smaller than a full wave set: the Swarm grows a little on each of its waves,
    //the Dominion sends a few heavy units. Every begin is on the faction's rhythm and every spacing a multiple of it, so a
    //faction never shows up outside its own waves. Sizes grow per appearance, not per wave.

    /** The Swarm's groups, joining the map's waves. */
    public static Seq<SpawnGroup> swarmWaves(){
        Seq<SpawnGroup> s = new Seq<>();
        //the Swarm (waves 2, 4, 6...): mites from the start, flyers and spitters soon, breeders mid-game, a Behemoth every 12 waves
        //unit growth and caps kept low: with all three factions, more would give a custom game 2-3x vanilla's enemy health
        s.add(group(Swarm.mite, 1, -1, 2, 2, 2f, 0f, 10));
        s.add(group(Swarm.wasp, 5, -1, 2, 1, 4f, 0f, 6));
        //no wave shields: the Swarm grows its own exoskeleton
        s.add(group(Swarm.spitter, 9, -1, 4, 1, 4f, 0f, 4));
        s.add(group(Swarm.brood, 15, -1, 4, 1, 6f, 0f, 3));
        s.add(boss(Swarm.behemoth, 29, 12, 0f, 2), boss(Swarm.scrabba, 49, 20, 0f, 1));
        return s;
    }

    /** The Tide's groups, joining the map's waves. */
    public static Seq<SpawnGroup> tideWaves(){
        Seq<SpawnGroup> s = new Seq<>();
        //the Tide (waves 5, 10, 15...): skiffs first, then oil and cryofluid boats, slag boats late, a Maelstrom every 20 waves from wave 45
        s.add(group(Tide.skiff, 4, -1, 5, 1, 3f, 0f, 6));
        s.add(group(Tide.slicker, 9, -1, 5, 1, 4f, 0f, 5));
        s.add(group(Tide.frostwake, 14, -1, 5, 1, 5f, 5f, 4));
        s.add(group(Tide.lamprey, 14, -1, 5, 1, 5f, 0f, 4));
        s.add(group(Tide.cinderwake, 24, -1, 10, 1, 6f, 10f, 3));
        s.add(boss(Tide.maelstrom, 44, 20, 30f, 2));
        return s;
    }

    /** The Dominion's groups, joining the map's waves. */
    public static Seq<SpawnGroup> dominionWaves(){
        Seq<SpawnGroup> s = new Seq<>();
        //the Dominion (waves 3, 6, 9...): few, heavy, armoured; shields from mid-game; Colossus and Leviathan bosses late
        s.add(group(reaper, 2, -1, 3, 1, 4f, 0f, 4));
        s.add(group(wraith, 5, -1, 3, 1, 6f, 0f, 3));
        s.add(group(bulwark, 8, -1, 6, 1, 6f, 5f, 3));
        s.add(group(interceptor, 11, -1, 6, 1, 6f, 5f, 3));
        s.add(group(rampart, 14, -1, 6, 1, 6f, 10f, 2));
        s.add(group(valkyrie, 17, -1, 6, 1, 6f, 10f, 2));
        s.add(group(annihilator, 26, -1, 9, 1, 6f, 20f, 2));
        s.add(group(tempest, 32, -1, 9, 1, 6f, 20f, 2));
        s.add(boss(colossus, 47, 15, 40f, 2), boss(leviathan, 56, 15, 40f, 2));
        return s;
    }

    /**
     * Waves by which everything but each faction's first unit comes later on Serpulo's sectors. Without it an easy sector
     * met a T4 tank on wave 27 and all three factions with a Behemoth on wave 30, several times its own hardest wave.
     * Each is a multiple of the faction's rhythm, so they still take turns.
     */
    static final int swarmLater = 16, dominionLater = 15, tideLater = 15;

    /** All three factions as they join the waves of Serpulo's campaign sectors (without submarines). */
    public static Seq<SpawnGroup> campaignWaves(){
        return later(swarmWaves(), swarmLater).addAll(later(dominionWaves(), dominionLater)).addAll(later(tideWaves(), tideLater));
    }

    /** Starts every group but the first this many waves later. */
    static Seq<SpawnGroup> later(Seq<SpawnGroup> groups, int waves){
        for(int i = 1; i < groups.size; i++) groups.get(i).begin += waves;
        return groups;
    }

    /**
     * Waves by which a faction world's heavier groups and bosses start later on this sector: 15 on the start sector, falling
     * with the distance from it to 0 on the opposite side of the planet. (Distance, not threat: every sector of these
     * planets has the same threat.)
     */
    static int worldDelay(){
        Sector s = state.rules.sector;
        if(s == null) return 0;
        Sector start = s.planet.sectors.get(s.planet.startSector);
        //angle from the dot product, clamped: Vec3.angle gives NaN for a sector against itself (acos of 1.0000001)
        float cos = Mathf.clamp(s.tile.v.dot(start.tile.v) / (s.tile.v.len() * start.tile.v.len()), -1f, 1f);
        return Math.round((1f - (float)Math.acos(cos) / Mathf.PI) * 15f);
    }

    /** The Swarm on its own world (Hive): every wave, breeders and Behemoths sooner than elsewhere. */
    public static Seq<SpawnGroup> swarmWorldWaves(){
        Seq<SpawnGroup> s = new Seq<>();
        s.add(group(Swarm.mite, 0, -1, 1, 3, 1f, 0f, 20));
        s.add(group(Swarm.wasp, 2, -1, 2, 1, 2f, 0f, 12));
        s.add(group(Swarm.spitter, 4, -1, 3, 1, 2f, 0f, 8));
        s.add(group(Swarm.brood, 10, -1, 4, 1, 3f, 0f, 5));
        s.add(boss(Swarm.behemoth, 20, 15, 0f, 2), boss(Swarm.scrabba, 29, 20, 0f, 1));
        return s;
    }

    /** The Dominion on its own world (Ironhold): every wave, heavy units and both bosses sooner than elsewhere. */
    public static Seq<SpawnGroup> dominionWorldWaves(){
        Seq<SpawnGroup> s = new Seq<>();
        s.add(group(reaper, 0, -1, 1, 1, 2f, 0f, 8));
        s.add(group(wraith, 1, -1, 2, 1, 2.5f, 0f, 6));
        s.add(group(bulwark, 5, -1, 3, 1, 3f, 5f, 5));
        s.add(group(interceptor, 6, -1, 3, 1, 3f, 5f, 5));
        s.add(group(rampart, 10, -1, 4, 1, 3f, 10f, 4));
        s.add(group(valkyrie, 12, -1, 4, 1, 3f, 10f, 4));
        s.add(group(annihilator, 18, -1, 6, 1, 3f, 20f, 2));
        s.add(group(tempest, 21, -1, 6, 1, 3f, 20f, 2));
        s.add(boss(colossus, 29, 15, 40f, 2), boss(leviathan, 37, 15, 40f, 2));
        return s;
    }

    /** The Tide on its own world: a wave every wave, the heavier boats on shorter rhythms than on other planets. */
    public static Seq<SpawnGroup> tideWorldWaves(){
        Seq<SpawnGroup> s = new Seq<>();
        s.add(group(Tide.skiff, 0, -1, 1, 1, 2f, 0f, 14)); //one skiff to open (two would be 4x a Serpulo first wave)
        s.add(group(Tide.slicker, 2, -1, 2, 1, 2f, 0f, 8));
        s.add(group(Tide.frostwake, 6, -1, 3, 1, 2.5f, 5f, 6));
        s.add(group(Tide.lamprey, 4, -1, 2, 1, 2.5f, 0f, 8));
        s.add(group(Tide.cinderwake, 14, -1, 5, 1, 3f, 10f, 4));
        s.add(boss(Tide.maelstrom, 24, 15, 30f, 2));
        return s;
    }

    /**
     * The Tide's submarines, on the Tide's rhythm, pinned to each spawn point that is on water (a sub from a land spawn
     * would be stuck there). A map without a water spawn gets none.
     */
    public static Seq<SpawnGroup> subWaves(){
        Seq<SpawnGroup> s = new Seq<>();
        for(Tile spawn : spawner.getSpawns()){
            if(!spawn.floor().isLiquid) continue;
            for(SpawnGroup g : subGroups()){
                g.spawn = spawn.pos();
                s.add(g);
            }
        }
        return s;
    }

    /**
     * The submarines on the Tide's own world, only from spawn points they can attack the base from: a sector is won once no
     * enemy is left, and one stuck in a pond, where nothing can hit it, would keep it from ever being won.
     */
    static Seq<SpawnGroup> subWorldWaves(){
        Seq<SpawnGroup> s = new Seq<>();
        SeaRoute route = new SeaRoute(world.tiles, state.rules.defaultTeam);
        for(Tile spawn : spawner.getSpawns()){
            for(SpawnGroup g : subWorldGroups()){
                if(!route.reaches(spawn, g.type.maxRange)) continue;
                g.spawn = spawn.pos();
                s.add(g);
            }
        }
        return s;
    }

    /** The submarine groups one spawn point on the Tide's own world gets (not yet pinned to it): sooner and more often than elsewhere. */
    public static Seq<SpawnGroup> subWorldGroups(){
        return Seq.with(group(Tide.lurker, 5, -1, 3, 1, 2.5f, 0f, 6), group(Tide.barracuda, 12, -1, 4, 1, 3f, 5f, 4), boss(Tide.abyss, 59, 25, 40f, 1));
    }

    /** Whether each group of the first list that is pinned to a spawn point has its like in the second. */
    static boolean samePins(Seq<SpawnGroup> groups, Seq<SpawnGroup> in){
        return groups.allMatch(g -> g.spawn == -1 || in.contains(o -> o.type == g.type && o.spawn == g.spawn));
    }

    /** The submarine groups one water spawn point gets (not yet pinned to it); also what the wiki's unit pages read. */
    public static Seq<SpawnGroup> subGroups(){
        return Seq.with(group(Tide.lurker, 9, -1, 5, 1, 2f, 0f, 6), group(Tide.barracuda, 19, -1, 10, 1, 3f, 5f, 4), boss(Tide.abyss, 59, 25, 40f, 1));
    }

    /** A boss group: one unit every {@code spacing} waves from wave {@code begin + 1}, with the boss status. */
    static SpawnGroup boss(UnitType type, int begin, int spacing, float shieldScaling, int max){
        SpawnGroup g = group(type, begin, -1, spacing, 1, 0f, shieldScaling, max);
        g.effect = StatusEffects.boss;
        return g;
    }

    static SpawnGroup group(UnitType type, int begin, int end, int spacing, int amount, float scaling, float shieldScaling, int max){
        SpawnGroup g = new SpawnGroup(type);
        g.begin = begin;
        g.end = end < 0 ? SpawnGroup.never : end;
        g.spacing = spacing;
        g.unitAmount = amount;
        g.unitScaling = scaling <= 0f ? SpawnGroup.never : scaling;
        g.shieldScaling = shieldScaling;
        g.max = max;
        return g;
    }
}
