package eclipse.setup;

import arc.*;
import arc.files.*;
import arc.func.*;
import arc.struct.*;
import arc.util.*;
import eclipse.*;
import eclipse.content.planets.tide.*;
import eclipse.content.units.strikeline.*;
import eclipse.content.units.swarm.*;
import eclipse.content.units.tankline.*;
import eclipse.content.units.tide.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.entities.abilities.*;
import mindustry.game.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.io.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;
import org.junit.jupiter.api.*;

import java.io.*;

import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * The factions join the waves of every custom game and campaign sector in their own rhythms: the Swarm every 2nd wave,
 * the Dominion every 3rd, the Tide every 5th.
 */
class FactionWavesTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    static ObjectSet<UnitType> swarm(){
        return ObjectSet.with(Swarm.mite, Swarm.wasp, Swarm.spitter, Swarm.brood, Swarm.behemoth, Swarm.scrabba);
    }

    static ObjectSet<UnitType> dominion(){
        return ObjectSet.with(TankLine.reaper, TankLine.bulwark, TankLine.rampart, TankLine.annihilator, TankLine.colossus,
            StrikeLine.wraith, StrikeLine.interceptor, StrikeLine.valkyrie, StrikeLine.tempest, StrikeLine.leviathan);
    }

    static ObjectSet<UnitType> tide(){
        return ObjectSet.with(Tide.skiff, Tide.slicker, Tide.frostwake, Tide.lamprey, Tide.cinderwake, Tide.maelstrom);
    }

    @Test
    void eachFactionSendsOnlyItsOwnUnitsAndHasABoss(){
        Object[][] factions = {{"Swarm", FactionWaves.swarmWaves(), swarm()}, {"Dominion", FactionWaves.dominionWaves(), dominion()}, {"Tide", FactionWaves.tideWaves(), tide()}};
        for(Object[] f : factions){
            @SuppressWarnings("unchecked") Seq<SpawnGroup> waves = (Seq<SpawnGroup>)f[1];
            @SuppressWarnings("unchecked") ObjectSet<UnitType> own = (ObjectSet<UnitType>)f[2];
            assertFalse(waves.contains(g -> !own.contains(g.type)), () -> f[0] + " sends a unit that isn't its own");
            assertTrue(waves.contains(g -> g.effect == StatusEffects.boss), () -> f[0] + " has no boss");
        }
    }

    @Test
    void eachFactionComesOnlyOnItsOwnWaves(){
        Seq<SpawnGroup> swarm = FactionWaves.swarmWaves(), dominion = FactionWaves.dominionWaves(), tide = FactionWaves.tideWaves();
        int firstJoint = -1;
        for(int i = 0; i < 150; i++){
            int wave = i, number = i + 1;
            boolean s = swarm.contains(g -> g.getSpawned(wave) > 0), d = dominion.contains(g -> g.getSpawned(wave) > 0), t = tide.contains(g -> g.getSpawned(wave) > 0);
            assertFalse(s && (i - FactionWaves.swarmPhase) % FactionWaves.swarmSpacing != 0, () -> "the Swarm came off its rhythm on wave " + number);
            assertFalse(d && (i - FactionWaves.dominionPhase) % FactionWaves.dominionSpacing != 0, () -> "the Dominion came off its rhythm on wave " + number);
            assertFalse(t && (i - FactionWaves.tidePhase) % FactionWaves.tideSpacing != 0, () -> "the Tide came off its rhythm on wave " + number);
            if(s && d && firstJoint < 0) firstJoint = number;
        }
        assertTrue(swarm.contains(g -> g.getSpawned(1) > 0), "the Swarm should first come on wave 2");
        assertTrue(dominion.contains(g -> g.getSpawned(2) > 0), "the Dominion should first come on wave 3");
        assertEquals(6, firstJoint, "the first wave the Swarm and the Dominion arrive together");
    }

    @Test
    void theCampaignsLaterScheduleKeepsTheFactionsRhythms(){
        assertEquals(0, FactionWaves.swarmLater % FactionWaves.swarmSpacing, "the Swarm");
        assertEquals(0, FactionWaves.dominionLater % FactionWaves.dominionSpacing, "the Dominion");
        assertEquals(0, FactionWaves.tideLater % FactionWaves.tideSpacing, "the Tide");
    }

    @Test
    void theFactionsJoinACustomGameOnceAndLeaveTheMapsOwnWavesAlone(){
        world(30, 30);
        Seq<SpawnGroup> mapWaves = Seq.with(new SpawnGroup(UnitTypes.dagger));
        state.rules.waves = true;
        state.rules.spawns = mapWaves;
        Events.fire(new PlayEvent());
        int size = state.rules.spawns.size;
        assertEquals(1, mapWaves.size, "the map's own wave list was changed");
        assertTrue(state.rules.spawns.contains(g -> g.type == UnitTypes.dagger), "the map's waves are gone");
        assertTrue(state.rules.spawns.contains(g -> swarm().contains(g.type)) && state.rules.spawns.contains(g -> dominion().contains(g.type))
            && state.rules.spawns.contains(g -> tide().contains(g.type)), "not every faction joined");
        Events.fire(new PlayEvent());
        assertEquals(size, state.rules.spawns.size, "the factions were added twice");
    }

    @Test
    void anOlderSaveGetsTheFactionsAndLaterUnitsOnLoadOnce(){
        world(30, 30);
        //a save from before the factions
        state.rules.waves = true;
        state.rules.spawns = Seq.with(new SpawnGroup(UnitTypes.dagger));
        Events.fire(new WorldLoadEndEvent());
        assertTrue(state.rules.spawns.contains(g -> swarm().contains(g.type)), "a save from before the factions didn't get them");

        //a save with only the Swarm and the Dominion: the Tide joins, once
        state.rules.spawns = Seq.with(new SpawnGroup(UnitTypes.dagger));
        state.rules.tags.put(FactionWaves.tag, "swarm+dominion");
        Events.fire(new WorldLoadEndEvent());
        int size = state.rules.spawns.size;
        Events.fire(new WorldLoadEndEvent());
        assertTrue(state.rules.spawns.contains(g -> g.type == Tide.skiff), "the Tide didn't join");
        assertFalse(state.rules.spawns.contains(g -> g.type == Swarm.mite), "the other factions were added again");
        assertEquals(size, state.rules.spawns.size, "added twice");

        //a save from before Scrabba and the Lamprey: they join their factions' rhythms
        state.rules.spawns = Seq.with(new SpawnGroup(UnitTypes.dagger));
        state.rules.tags.put(FactionWaves.tag, "swarm+dominion+tide");
        Events.fire(new WorldLoadEndEvent());
        assertTrue(state.rules.spawns.contains(g -> g.type == Swarm.scrabba) && state.rules.spawns.contains(g -> g.type == Tide.lamprey), "Scrabba or the Lamprey didn't join");
        assertFalse(state.rules.spawns.contains(g -> g.type == Swarm.mite), "the other units were added again");
    }

    /** Lands on a sector as the game does: the world loads, then play starts. */
    static void startSector(SectorPreset p){
        world(10, 10);
        world.loadSector(p.sector);
        Events.fire(new PlayEvent());
    }

    /** Serpulo's own sectors that have waves, each loaded in turn. */
    static void eachWaveSector(Cons<SectorPreset> check){
        int checked = 0;
        for(SectorPreset p : content.sectors()){
            if(p.planet != Planets.serpulo || (p.captureWave <= 0 && p != SectorPresets.frontier)) continue;
            startSector(p);
            check.get(p);
            checked++;
        }
        assertTrue(checked > 10, "hardly any sector was checked");
    }

    /**
     * How much damage a wave's units of this group take in rounds of 20: health, shields and exoskeleton, times what armour
     * and the boss status take off.
     */
    static float toughness(SpawnGroup g, int wave){
        int points = g.type.flying ? spawner.countFlyerSpawns() : spawner.countGroundSpawns();
        float health = g.type.health + g.getShield(wave);
        for(Ability a : g.type.abilities) if(a instanceof ExoskeletonAbility e) health += e.max * Swarm.exoskeleton.healthMultiplier;
        float armour = 20f / Math.max(20f - g.type.armor, 20f * minArmorDamage);
        return g.getSpawned(wave) * (g.spawn != -1 ? 1 : points) * health * armour * (g.effect == null ? 1f : g.effect.healthMultiplier);
    }

    @Test
    void onSerpulosSectorsTheFactionsNeverMakeAWaveFarHarderThanTheMapsOwn(){
        //never over twice the hardest wave the map itself has sent so far; below ten Daggers' worth no wave counts as hard
        float limit = 2f, easy = 10f * UnitTypes.dagger.health;
        Seq<String> bad = new Seq<>();
        eachWaveSector(p -> {
            //a sector is won when its last wave comes up, before that wave is sent
            int waves = state.rules.winWave > 0 ? state.rules.winWave - 1 : 40;
            float hardest = easy;
            for(int i = 0; i < waves; i++){
                float map = 0f, factions = 0f;
                for(SpawnGroup g : state.rules.spawns){
                    if(g.getSpawned(i) <= 0) continue;
                    if(EclipseMod.owns(g.type)) factions += toughness(g, i);
                    else map += toughness(g, i);
                }
                hardest = Math.max(hardest, map);
                if(map + factions > hardest * limit) bad.add(p.name + " wave " + (i + 1) + ": x" + Strings.fixed((map + factions) / hardest, 1));
            }
        });
        assertTrue(bad.isEmpty(), () -> "waves over x" + limit + " the hardest the map has sent by then:\n" + bad.toString("\n"));
    }

    @Test
    void aSerpuloSectorInProgressChangesToTheLaterScheduleOnce(){
        startSector(SectorPresets.frozenForest);
        Seq<SpawnGroup> fresh = state.rules.spawns.copy();
        Seq<SpawnGroup> map = fresh.select(g -> !EclipseMod.owns(g.type));
        //an ECLIPSE unit in the map's own waves is the map's, not the factions'
        SpawnGroup mapsOwn = new SpawnGroup(TankLine.reaper);
        mapsOwn.begin = 7;
        map.add(mapsOwn);
        state.rules.spawns = map.copy().addAll(FactionWaves.swarmWaves()).addAll(FactionWaves.dominionWaves()).addAll(FactionWaves.tideWaves());
        state.rules.tags.put(FactionWaves.tag, "swarm+dominion+tide+scrabba+lamprey");
        Events.fire(new WorldLoadEndEvent());
        assertEquals(fresh.size + 1, state.rules.spawns.size, "not the groups a new sector gets");
        assertTrue(map.allMatch(state.rules.spawns::contains), "the map's own waves changed");
        assertEquals(30 + FactionWaves.swarmLater, state.rules.spawns.find(g -> g.type == Swarm.behemoth).begin + 1, "the Behemoth's first wave");
        Seq<SpawnGroup> changed = state.rules.spawns;
        Events.fire(new WorldLoadEndEvent());
        assertSame(changed, state.rules.spawns, "changed again on the next load");
    }

    @Test
    void heavyFactionUnitsComeFromOneSpawnPointOnSerpulosSectors(){
        Seq<String> bad = new Seq<>();
        //two spawns on land; five, two of them on deep water
        for(SectorPreset p : new SectorPreset[]{SectorPresets.testingGrounds, SectorPresets.weatheredChannels}){
            startSector(p);
            assertTrue(spawner.getSpawns().size > 1, () -> p.name + " has only one spawn point now: test another sector");
            assertTrue(state.rules.spawns.contains(g -> g.type == TankLine.annihilator), () -> p.name + " gets no Annihilator");
            for(SpawnGroup g : state.rules.spawns){
                if(!EclipseMod.owns(g.type) || g.type.health < FactionWaves.heavyHealth) continue;
                Tile spawn = g.spawn == -1 ? null : world.tile(g.spawn);
                if(spawn == null || spawn.overlay() != Blocks.spawn) bad.add(p.name + ": " + g.type.name + " isn't pinned to a spawn point");
                else if(FactionWaves.drowns(g.type) && spawn.floor().isDeep()) bad.add(p.name + ": " + g.type.name + " would drown at its spawn");
            }
        }
        assertTrue(bad.isEmpty(), () -> bad.toString("\n"));
    }

    static ObjectSet<UnitType> subs(){
        return ObjectSet.with(Tide.lurker, Tide.barracuda, Tide.abyss);
    }

    @Test
    void aBoatsRouteEndsInAPondUnlessTheSeaReachesTheBase(){
        //a core on land with the sea six tiles away, and a pond far behind it
        world(80, 40);
        place(Blocks.coreShard, 40, 20);
        for(int y = 0; y < 40; y++) for(int x = 0; x < 80; x++) if(x < 34 || x > 70) world.tile(x, y).setFloor((Floor)Blocks.deepwater);
        SeaRoute route = new SeaRoute(world.tiles, state.rules.defaultTeam);
        float range = Tide.lurker.maxRange;
        assertTrue(route.reaches(world.tile(3, 20), range), "a submarine at sea can't reach the base");
        assertFalse(route.reaches(world.tile(75, 20), range), "a submarine in the pond reaches the base");
        assertFalse(route.reaches(world.tile(50, 20), range), "a submarine on land reaches the base");
    }

    @Test
    void theTidesPlanetSendsSubmarinesOnlyFromSpawnPointsTheyCanAttackFrom(){
        //the start sector's second spawn point is in a pond; on sector 10 the sea doesn't reach the base at all
        for(int id : new int[]{TidePlanet.tide.startSector, 10}){
            world(10, 10);
            world.loadSector(TidePlanet.tide.sectors.get(id));
            Events.fire(new PlayEvent());
            SeaRoute route = new SeaRoute(world.tiles, state.rules.defaultTeam);
            Seq<SpawnGroup> sent = state.rules.spawns.select(g -> subs().contains(g.type));
            assertEquals(id != 10, sent.any(), () -> "sector " + id + " sends submarines: " + sent.any());
            assertTrue(sent.allMatch(g -> world.tile(g.spawn).overlay() == Blocks.spawn), () -> "sector " + id + ": a submarine isn't pinned to a spawn point");
            assertTrue(sent.allMatch(g -> route.reaches(world.tile(g.spawn), g.type.maxRange)), () -> "sector " + id + ": a submarine would be stuck");
            if(sent.any()) assertTrue(sent.contains(g -> g.type == Tide.lurker && g.begin < state.rules.winWave - 1), "the sector is won before its first submarine");
        }
    }

    @Test
    void aTideSaveWithSubmarinesOfAnotherMapGetsItsOwnOnce() throws IOException{
        world(10, 10);
        world.loadSector(TidePlanet.tide.sectors.get(TidePlanet.tide.startSector));
        Events.fire(new PlayEvent());
        Seq<SpawnGroup> right = state.rules.spawns;
        Seq<Integer> pins = right.select(g -> subs().contains(g.type)).map(g -> g.spawn);
        //what 1.2.7 and earlier saved: pinned to where the last map had its spawn points
        state.rules.spawns = right.select(g -> !subs().contains(g.type));
        for(SpawnGroup g : FactionWaves.subGroups()){
            g.spawn = world.tile(5, 5).pos();
            state.rules.spawns.add(g);
        }
        Fi file = Fi.tempFile("eclipse-tide-save");
        SaveIO.write(file);
        world(10, 10);
        SaveIO.load(file);
        assertEquals(pins, state.rules.spawns.select(g -> subs().contains(g.type)).map(g -> g.spawn), "the submarines' spawn points");
        Seq<SpawnGroup> repaired = state.rules.spawns;
        Events.fire(new WorldLoadEndEvent());
        assertTrue(repaired.size == state.rules.spawns.size && repaired.allMatch(g -> state.rules.spawns.contains(g, true)), "replaced again on the next load");
    }

    @Test
    void aLoadedMapsWavesNeverUseTheLastMapsSpawnPoints(){
        //the game lists a map's spawn points only after WorldLoadEndEvent; here the last map had one on deep water
        world(60, 60);
        world.tile(10, 30).setFloor((Floor)Blocks.deepwater);
        world.tile(10, 30).setOverlay(Blocks.spawn);
        world.tile(50, 30).setOverlay(Blocks.spawn);
        spawner.reset();
        world(60, 60);
        world.tile(30, 50).setOverlay(Blocks.spawn);
        state.rules.waves = true;
        state.rules.spawns = new Seq<>();
        Events.fire(new WorldLoadEndEvent());
        assertTrue(state.rules.spawns.any(), "no faction joined");
        assertTrue(state.rules.spawns.allMatch(g -> g.spawn == -1), "a group is pinned to the last map's spawn point");
    }

    @Test
    void inPvpTheFactionsOnlyJoinWavesThatBelongToNobody(){
        world(60, 60);
        place(Blocks.coreShard, 10, 10);
        place(Blocks.coreShard, 50, 50, 0, Team.blue);
        for(Team waveTeam : new Team[]{Team.crux, Team.blue}){
            state.rules = new Rules();
            state.rules.pvp = true;
            state.rules.waves = true;
            state.rules.waveTeam = waveTeam;
            FactionWaves.apply();
            boolean joined = state.rules.spawns.contains(g -> swarm().contains(g.type));
            //crux owns no core here, so its waves attack every team alike; blue is a player's team
            assertEquals(waveTeam == Team.crux, joined, () -> "factions joined: " + joined + ", with the waves belonging to " + waveTeam.name);
        }
    }

    @Test
    void onErekirFactionUnitsGetShieldsWorthTwiceTheirHealth(){
        world(10, 10);
        state.rules.planet = Planets.serpulo;
        float serpulo = FactionWaves.local(FactionWaves.dominionWaves()).find(g -> g.type == TankLine.reaper).shields;
        state.rules.planet = Planets.erekir;
        float erekir = FactionWaves.local(FactionWaves.dominionWaves()).find(g -> g.type == TankLine.reaper).shields;
        assertEquals(0f, serpulo, "shields on Serpulo");
        assertEquals(TankLine.reaper.health * (FactionWaves.erekirToughness - 1f), erekir, 0.5f, "a Reaper's shields on Erekir");
    }

    @Test
    void groundUnitsFromEverySpawnAreKeptOffASpawnOnDeepWater(){
        //a map with one spawn on deep water and one on land: walking faction units come from the land spawn only
        world(60, 60);
        for(int x = 0; x < 20; x++) for(int y = 0; y < 60; y++) world.tile(x, y).setFloor((Floor)Blocks.deepwater);
        world.tile(10, 30).setOverlay(Blocks.spawn);
        world.tile(50, 30).setOverlay(Blocks.spawn);
        spawner.reset();
        state.rules.waves = true;
        state.rules.spawns = new Seq<>();
        FactionWaves.apply();
        int land = world.tile(50, 30).pos();
        Seq<SpawnGroup> walkers = state.rules.spawns.select(g -> !g.type.flying && !g.type.hovering && !g.type.naval && g.type.canDrown && g.type.name.startsWith("eclipse-"));
        assertTrue(walkers.any(), "no walking faction units to check");
        assertTrue(walkers.allMatch(g -> g.spawn == land), "a walking faction unit can come from the spawn on deep water");
    }
}
