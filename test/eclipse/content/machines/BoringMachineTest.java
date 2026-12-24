package eclipse.content.machines;

import arc.*;
import arc.files.*;
import arc.math.*;
import arc.math.geom.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.machines.BoringMachineBlock.*;
import eclipse.content.support.emergencyrepairdispatchbay.*;
import eclipse.test.*;
import eclipse.world.*;
import mindustry.content.*;
import mindustry.core.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.io.*;
import mindustry.type.*;
import mindustry.world.*;
import org.junit.jupiter.api.*;

import static eclipse.content.machines.advancedboringmachine.AdvancedBoringMachine.*;
import static eclipse.content.machines.boringmachine.BoringMachine.*;
import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.water.Water.*;
import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** Two Boring Machines dig the rock between them: linking, what is dug, what it takes, and what stops and resumes a job. */
class BoringMachineTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    /** A 60x60 world with rock from 20 to 39 both ways, apart from what the test puts there. */
    static void block(){
        world(60, 60);
        for(int x = 20; x < 40; x++) for(int y = 20; y < 40; y++) world.tile(x, y).setBlock(Blocks.stoneWall);
    }

    /** Two linked machines on both sides of the block, the first looking this way. */
    static BoringBuild[] pair(int rotation, int width){
        return pair(boringMachine, rotation, width, null);
    }

    static BoringBuild[] pair(Block block, int rotation, int width, Liquid reagent){
        int[][] at = {{18, 29}, {29, 18}, {40, 29}, {29, 40}};
        BoringBuild a = (BoringBuild)place(block, at[rotation][0], at[rotation][1], rotation);
        BoringBuild b = (BoringBuild)place(block, at[(rotation + 2) % 4][0], at[(rotation + 2) % 4][1], (rotation + 2) % 4);
        a.configureAny(a.layout(b.pos(), width, Structs.indexOf(RockType.reagents, reagent) + 1));
        return new BoringBuild[]{a, b};
    }

    static void cheat(){
        state.rules.teams.get(Team.sharded).cheat = true;
    }

    static void fill(BoringBuild... machines){
        for(BoringBuild m : machines){
            m.items.set(anfo, 20);
            m.items.set(Items.blastCompound, 20);
            m.liquids.set(Liquids.cryofluid, 30f);
        }
    }

    static void powered(BoringBuild a, BoringBuild b){
        place(Blocks.powerSource, a.tile.x, a.tile.y - 1);
        place(Blocks.powerSource, b.tile.x, b.tile.y - 1);
    }

    static int rock(){
        int[] rock = {0};
        world.tiles.eachTile(t -> rock[0] += t.solid() && t.build == null ? 1 : 0);
        return rock[0];
    }

    static Point2 turn(int x, int y, int rotation){
        //about the middle of the map, where four tiles meet
        for(int i = 0; i < rotation; i++){
            int was = x;
            x = 59 - y;
            y = was;
        }
        return new Point2(x, y);
    }

    @Test
    void everyDirectionDigsTheSameRoute(){
        for(int rotation = 0; rotation < 4; rotation++){
            block();
            cheat();
            BoringBuild[] m = pair(rotation, 4);
            assertEquals(m[1], m[0].partner(), "linked from the first, rotation " + rotation);
            assertEquals(m[0], m[1].partner());
            assertEquals(4, m[1].width);
            m[0].configureAny(true);
            assertTrue(m[1].digging);
            step((int)(60 * 6.25f * 80) + 120);
            assertFalse(m[0].digging || m[1].digging, "still digging, rotation " + rotation);
            //looking east: as far below the machine's middle as above it
            IntSet dug = new IntSet();
            for(int x = 20; x < 40; x++) for(int y = 28; y < 32; y++) dug.add(turn(x, y, rotation).pack());
            int wrong = 0;
            for(int x = 20; x < 40; x++) for(int y = 20; y < 40; y++) if(world.tile(x, y).solid() == dug.contains(Point2.pack(x, y))) wrong++;
            assertEquals(0, wrong, "tiles dug or left by mistake, rotation " + rotation);
        }
    }

    @Test
    void aRouteTakesWhatTheMenuSays(){
        block();
        BoringBuild[] m = pair(0, 2);
        powered(m[0], m[1]);
        fill(m);
        m[0].configureAny(true);
        float cryofluid = 0f;
        int anfoUsed = 0, blastUsed = 0, seconds = 0;
        while(m[0].digging && seconds < 400){
            step(60);
            seconds++;
            for(BoringBuild b : m){
                cryofluid += 30f - b.liquids.get(Liquids.cryofluid);
                anfoUsed += 20 - b.items.get(anfo);
                blastUsed += 20 - b.items.get(Items.blastCompound);
            }
            fill(m);
        }
        assertEquals(0, rock() - (400 - 40), "40 tiles are gone");
        assertEquals(150f, seconds, 3f, "3.75 seconds a tile, two at a time");
        assertEquals(40, anfoUsed);
        assertEquals(10, blastUsed);
        assertEquals(450f, cryofluid, 12f);
        assertEquals(10f, m[0].powerUse() * 2f, 0.001f, "600 power a second");
        for(BoringBuild b : m) assertEquals(40 * 0.004f, b.wear, 0.0001f);
    }

    @Test
    void theAdvancedMachineIsFasterAndWider(){
        block();
        BoringBuild[] m = pair(advancedBoringMachine, 0, 8, null);
        powered(m[0], m[1]);
        m[0].configureAny(true);
        float cryofluid = 0f;
        int anfoUsed = 0, blastUsed = 0, seconds = 0;
        while((m[0].digging || seconds == 0) && seconds < 500){
            for(BoringBuild b : m){
                b.items.set(anfo, 30);
                b.items.set(Items.blastCompound, 30);
                b.liquids.set(Liquids.cryofluid, 80f);
            }
            step(60);
            seconds++;
            for(BoringBuild b : m){
                cryofluid += 80f - b.liquids.get(Liquids.cryofluid);
                anfoUsed += 30 - b.items.get(anfo);
                blastUsed += 30 - b.items.get(Items.blastCompound);
                assertTrue(b.wear <= 0.6f || seconds > 100);
                b.wear = Math.min(b.wear, 0.5f);
            }
        }
        assertEquals(400 - 160, rock());
        assertEquals(400f, seconds, 5f, "2.5 seconds a tile, eight at a time");
        assertEquals(240, anfoUsed);
        assertEquals(80, blastUsed);
        assertEquals(6000f, cryofluid, 100f);
        assertEquals(7000f / 120f, m[0].powerUse() * 2f, 0.001f);
    }

    @Test
    void theMoreRockAtOnceTheSlowerEachTileGoes(){
        //the same 20 rows with 1, 2 and 4 tiles of rock in each, across the 4 lanes of the route
        float[] seconds = {2.5f, 3.75f, 6.25f};
        for(int i = 0; i < 3; i++){
            int across = 1 << i;
            world(60, 60);
            cheat();
            for(int x = 20; x < 40; x++) for(int y = 28; y < 28 + across; y++) world.tile(x, y).setBlock(Blocks.stoneWall);
            BoringBuild[] m = pair(0, 4);
            float expected = 20 * across * seconds[i];
            assertEquals(expected, m[0].survey().blastLoad * boringMachineBlock().blastTime / 60f, 0.01f, "the menu's time, " + across + " at once");
            m[0].configureAny(true);
            step((int)(expected * 60) - 120);
            assertTrue(m[0].digging, across + " at once: finished too soon");
            step(240);
            assertFalse(m[0].digging, across + " at once: still digging");
        }
    }

    static BoringMachineBlock boringMachineBlock(){
        return (BoringMachineBlock)boringMachine;
    }

    @Test
    void theTiersDontPair(){
        block();
        BoringBuild a = (BoringBuild)place(boringMachine, 18, 29, 0), b = (BoringBuild)place(advancedBoringMachine, 40, 29, 2);
        a.configureAny(a.layout(b.pos(), 2, 0));
        assertNull(a.partner());
    }

    /** Runs a pair with this reagent and nothing else, and returns {seconds, reagent used, waste made}. */
    static float[] dissolve(BoringBuild[] m, Liquid reagent, Liquid waste){
        powered(m[0], m[1]);
        for(BoringBuild b : m) b.liquids.set(reagent, 30f);
        m[0].configureAny(true);
        float used = 0f, made = 0f;
        int seconds = 0;
        while(m[0].digging && seconds < 1500){
            step(60);
            seconds++;
            for(BoringBuild b : m){
                used += 30f - b.liquids.get(reagent);
                made += b.liquids.get(waste);
                b.liquids.set(reagent, 30f);
                b.liquids.set(waste, 0f);
            }
        }
        return new float[]{seconds, used, made};
    }

    @Test
    void dissolvingNeedsOnlyTheRightLiquidAndPower(){
        block();
        BoringBuild[] m = pair(boringMachine, 0, 2, sodiumHydroxide);
        assertTrue(m[0].acceptLiquid(m[0], sodiumHydroxide));
        assertFalse(m[0].acceptLiquid(m[0], brine), "takes a liquid it has no use for");
        float[] took = dissolve(m, sodiumHydroxide, wastewater);
        assertEquals(360, rock());
        assertEquals(360f, took[0], 5f, "9 seconds a tile");
        assertEquals(800f, took[1], 12f, "20 a tile");
        assertEquals(took[1], took[2], 1f, "as much waste as reagent");
        for(BoringBuild b : m) assertEquals(40 * 0.002f, b.wear, 0.0001f);

        for(int x = 20; x < 40; x++) for(int y = 20; y < 40; y++) world.tile(x, y).setBlock(Blocks.iceWall);
        m = pair(boringMachine, 0, 2, Liquids.water);
        took = dissolve(m, Liquids.water, wastewater);
        assertEquals(360, rock());
        assertEquals(120f, took[0], 4f, "3 seconds a tile");
        assertEquals(800f, took[1], 15f, "20 a tile, however fast it goes");
    }

    @Test
    void dissolvingTakesTheSamePowerPerTileWhateverTheRock(){
        Block[] rock = {Blocks.snowWall, Blocks.ferricStoneWall, Blocks.carbonWall, Blocks.stoneWall, Blocks.redDiamondWall};
        for(RockType type : RockType.values()){
            block();
            for(int x = 20; x < 40; x++) for(int y = 20; y < 40; y++) world.tile(x, y).setBlock(rock[type.ordinal()]);
            BoringBuild[] m = pair(boringMachine, 0, 2, type.dissolvedBy[0]);
            m[0].configureAny(true);
            step(1);
            assertTrue(m[0].dissolving, type.name());
            assertEquals(1500f, m[0].powerUse() * 2f * 480f * type.time, 0.1f, type.name());
        }
    }

    @Test
    void wasteWithNowhereToGoStopsBoth(){
        block();
        BoringBuild[] m = pair(boringMachine, 0, 2, sodiumHydroxide);
        powered(m[0], m[1]);
        for(BoringBuild b : m) b.liquids.set(sodiumHydroxide, 30f);
        m[0].configureAny(true);
        step(60 * 5);
        m[1].liquids.set(wastewater, 30f);
        step(2);
        float a = m[0].progress;
        step(60 * 5);
        assertEquals(a, m[0].progress, 0.1f);
        String full = Core.bundle.format("eclipse-status.output-full", wastewater.localizedName);
        assertEquals(full, m[1].statusText());
        assertEquals(Core.bundle.format("eclipse-boring.other", full), m[0].statusText());
        //a conduit away from it is enough
        place(Blocks.liquidVoid, m[1].tile.x, m[1].tile.y + 2);
        step(60 * 5);
        assertTrue(m[0].progress > a + 60f);
    }

    @Test
    void rockTheLiquidCantDissolveIsBlastedFirst(){
        block();
        for(int x = 20; x < 40; x++) world.tile(x, 30).setBlock(Blocks.snowWall);
        BoringBuild[] m = pair(boringMachine, 0, 2, Liquids.water);
        powered(m[0], m[1]);
        for(BoringBuild b : m) b.liquids.set(Liquids.water, 30f);
        m[0].configureAny(true);
        step(60 * 5);
        assertEquals(400, rock());
        assertEquals(Core.bundle.format("eclipse-status.missing", anfo.localizedName), m[0].statusText());
        fill(m);
        step(60 * 7);
        assertTrue(world.tile(20, 30).solid() && world.tile(39, 30).solid(), "the snow goes last");
        assertFalse(world.tile(20, 29).solid() || world.tile(39, 29).solid());
        assertEquals(Core.bundle.get("eclipse-boring.dissolving"), m[0].statusText());
        for(int i = 0; i < 400 && m[0].digging; i++){
            fill(m);
            for(BoringBuild b : m){
                b.liquids.set(Liquids.water, 30f);
                b.liquids.set(wastewater, 0f);
            }
            step(60);
        }
        assertEquals(360, rock());
    }

    @Test
    void wearSlowsThenStopsUntilServiced(){
        block();
        BoringBuild[] m = pair(0, 2);
        powered(m[0], m[1]);
        fill(m);
        m[0].configureAny(true);
        step(60);
        float before = m[0].progress;
        step(60);
        float fresh = m[0].progress - before;
        m[1].wear = 0.7f;
        step(2);
        before = m[0].progress;
        step(60);
        assertEquals(fresh * 0.75f, m[0].progress - before, 0.5f, "both slow down");

        assertFalse(m[0].acceptItem(m[0], Items.surgeAlloy), "nothing to service");
        m[1].wear = 1f;
        step(2);
        before = m[0].progress;
        step(60);
        assertEquals(before, m[0].progress, 0.1f);
        assertEquals(Core.bundle.get("eclipse-boring.worn"), m[1].statusText());
        assertEquals(10, m[1].acceptStack(Items.surgeAlloy, 50, null));
        m[1].handleStack(Items.surgeAlloy, 3, null);
        step(1);
        assertEquals(0.7f, m[1].wear, 0.001f, "10% each");
        assertEquals(0, m[1].items.get(Items.surgeAlloy));
        step(60);
        assertTrue(m[0].progress > before);
    }

    @Test
    void theRepairBayRenewsWornParts(){
        block();
        cheat();
        BoringBuild m = pair(0, 2)[0];
        m.wear = 0.5f;
        m.health = m.maxHealth - 100f;
        var bay = (RepairDispatchBay.BayBuild)place(EmergencyRepairDispatchBay.repairDispatchBay, 10, 29);
        bay.configureAny(m.pos());
        bay.items.set(titaniumRod, 4);
        step(1);
        assertNull(bay.idleReason());
        step(60 * 60);
        assertEquals(m.maxHealth, m.health, 0.01f);
        assertEquals(0.5f - (4 * 120f - 100f) / m.maxHealth, m.wear, 0.001f, "4 rods: 100 health, the rest wear");
        bay.items.set(titaniumRod, 4);
        step(60 * 60);
        assertEquals(0f, m.wear, 0.001f);
        assertEquals(Core.bundle.get("eclipse-bay.full"), bay.idleReason());
    }

    @Test
    void bothWaitWhenOneRunsOut(){
        block();
        BoringBuild[] m = pair(0, 2);
        powered(m[0], m[1]);
        fill(m);
        m[1].configureAny(true);
        step(60 * 5);
        assertTrue(m[0].progress > 0f && m[1].progress > 0f);
        m[1].liquids.clear();
        step(30);
        float a = m[0].progress, b = m[1].progress;
        step(60 * 10);
        assertEquals(a, m[0].progress, 1f, "went on without the other");
        assertEquals(b, m[1].progress, 1f);
        String missing = Core.bundle.format("eclipse-status.missing", Liquids.cryofluid.localizedName);
        assertEquals(missing, m[1].statusText());
        assertEquals(Core.bundle.format("eclipse-boring.other", missing), m[0].statusText());
        assertTrue(m[0].digging && m[1].digging, "the job is kept");
        fill(m);
        step(60);
        assertTrue(m[0].progress > a);
        assertEquals(Core.bundle.get("eclipse-boring.digging"), m[0].statusText());

        //without explosives for the next row
        for(BoringBuild x : m) x.items.clear();
        for(int i = 0; i < 60; i++){
            for(BoringBuild x : m) x.liquids.set(Liquids.cryofluid, 30f);
            step(60);
        }
        int left = rock();
        for(int i = 0; i < 20; i++){
            for(BoringBuild x : m) x.liquids.set(Liquids.cryofluid, 30f);
            step(60);
        }
        assertEquals(left, rock(), "digs without explosives");
        assertTrue(left > 360, "charges for 4 tiles each at most: " + left);
    }

    @Test
    void aNewMachineInTheSamePlaceGoesOn(){
        block();
        cheat();
        BoringBuild[] m = pair(0, 4);
        m[0].configureAny(true);
        step(60 * 60);
        int left = rock();
        assertTrue(left < 400);
        m[1].tile.remove();
        step(60 * 20);
        assertEquals(left, rock(), "one machine alone digs");
        BoringBuild again = (BoringBuild)place(boringMachine, 40, 29, 2);
        step(2);
        assertEquals(m[0], again.partner());
        assertTrue(again.digging);
        assertEquals(4, again.width);
        //500 seconds in all, 60 of them done; much later the middle, which has no supports, falls in again
        step(60 * 450);
        assertEquals(400 - 80, rock());
    }

    @Test
    void stoppingKeepsWhatIsDugAndTheLinkCanBeCut(){
        block();
        cheat();
        BoringBuild[] m = pair(0, 2);
        m[0].configureAny(true);
        step(60 * 60);
        m[1].configureAny(false);
        int left = rock();
        assertFalse(m[0].digging);
        step(60 * 30);
        assertEquals(left, rock());
        m[0].configureAny(m[0].layout(-1, 2, 0));
        assertNull(m[1].partner());
        step(5);
        assertEquals(-1, m[1].link, "linked itself again");
    }

    @Test
    void placement(){
        block();
        assertTrue(boringMachine.canPlaceOn(world.tile(18, 29), Team.sharded, 0));
        assertFalse(boringMachine.canPlaceOn(world.tile(17, 29), Team.sharded, 0), "a tile away from the rock");
        assertFalse(boringMachine.canPlaceOn(world.tile(18, 29), Team.sharded, 1), "looking along the rock");
        assertFalse(boringMachine.canPlaceOn(world.tile(18, 19), Team.sharded, 0), "one front tile beside the rock");
        world.tile(20, 29).setBlock(Blocks.darkMetal);
        assertFalse(boringMachine.canPlaceOn(world.tile(18, 29), Team.sharded, 0), "metal");
    }

    @Test
    void onlyMachinesThatFaceEachOtherLink(){
        block();
        BoringBuild a = (BoringBuild)place(boringMachine, 18, 29, 0), aside = (BoringBuild)place(boringMachine, 40, 31, 2), away = (BoringBuild)place(boringMachine, 40, 27, 0);
        for(BoringBuild b : new BoringBuild[]{aside, away}){
            a.configureAny(a.layout(b.pos(), 2, 0));
            assertNull(a.partner());
        }
        world(80, 40);
        for(int x = 20; x < 51; x++) for(int y = 10; y < 30; y++) world.tile(x, y).setBlock(Blocks.stoneWall);
        a = (BoringBuild)place(boringMachine, 18, 20, 0);
        BoringBuild far = (BoringBuild)place(boringMachine, 51, 20, 2);
        a.configureAny(a.layout(far.pos(), 2, 0));
        assertNull(a.partner(), "31 tiles apart");
        far.tile.remove();
        BoringBuild near = (BoringBuild)place(boringMachine, 50, 20, 2);
        a.configureAny(a.layout(near.pos(), 2, 0));
        assertEquals(near, a.partner(), "30 tiles apart");
    }

    @Test
    void routesThatCantBeDug(){
        world(60, 60);
        for(int x = 20; x < 22; x++) for(int y = 0; y < 60; y++) world.tile(x, y).setBlock(Blocks.stoneWall);
        BoringBuild a = (BoringBuild)place(boringMachine, 18, 29, 0), b = (BoringBuild)place(boringMachine, 22, 29, 2);
        assertEquals("eclipse-boring.unlinked", a.problem());
        a.configureAny(a.layout(b.pos(), 2, 0));
        assertEquals("eclipse-boring.thin", a.problem());
        a.configureAny(true);
        assertFalse(a.digging, "starts all the same");

        //the same two rows as an outcrop of 24 tiles
        for(int x = 20; x < 22; x++) for(int y = 0; y < 60; y++) if(y < 24 || y >= 36) world.tile(x, y).setBlock(Blocks.air);
        TunnelExcavation.changed();
        assertNull(a.problem());

        block();
        world.tile(30, 50).setBlock(Blocks.coreShard, Team.crux);
        BoringBuild[] m = pair(0, 2);
        assertEquals("eclipse-boring.protected", m[0].problem(), "beside an enemy core");

        block();
        for(int x = 20; x < 40; x++) for(int y = 29; y < 31; y++) world.tile(x, y).setBlock(Blocks.air);
        m = pair(0, 2);
        assertEquals("eclipse-boring.nothing", m[0].problem());
    }

    @Test
    void aTunnelCanBeWidened(){
        block();
        cheat();
        BoringBuild[] m = pair(0, 2);
        m[0].configureAny(true);
        step(60 * 5 * 40 + 120);
        assertEquals(360, rock());
        m[0].configureAny(m[0].layout(m[1].pos(), 4, 0));
        assertNull(m[0].problem());
        m[0].configureAny(true);
        step(60 * 5 * 40 + 120);
        assertEquals(320, rock());
        assertFalse(m[0].digging);
    }

    @Test
    void theWidthIsEvenAndWithinItsLimits(){
        block();
        BoringBuild[] m = pair(0, 9);
        assertEquals(4, m[0].width);
        m[0].configureAny(m[0].layout(m[1].pos(), 3, 99));
        assertEquals(2, m[1].width);
        assertEquals(RockType.reagents.length, m[1].method);
        m[0].configureAny(m[0].layout(m[1].pos(), 0, 0));
        assertEquals(2, m[1].width);
        assertEquals(m[1], m[0].partner());
    }

    @Test
    void copiesKeepTheirLinkAndSettingsHoweverTheyAreTurned(){
        block();
        BoringBuild[] m = pair(boringMachine, 0, 4, nitricAcid);
        Schematic s = new Schematic(Seq.with(new Schematic.Stile(boringMachine, 0, 0, m[0].config(), (byte)0),
            new Schematic.Stile(boringMachine, 22, 0, m[1].config(), (byte)2)), new StringMap(), 24, 2);
        for(int turn = 0; turn < 4; turn++, s = Schematics.rotate(s, 1)){
            world(80, 80);
            Seq<BoringBuild> copy = new Seq<>();
            s.tiles.each(t -> {
                BoringBuild b = (BoringBuild)place(t.block, 30 + t.x, 30 + t.y, t.rotation);
                b.configured(null, t.config);
                copy.add(b);
            });
            assertEquals(copy.get(1), copy.get(0).partner(), "turned " + turn);
            for(BoringBuild c : copy){
                assertEquals(4, c.width, "turned " + turn);
                assertEquals(nitricAcid, c.reagent(), "turned " + turn);
            }
        }
    }

    @Test
    void aSavedJobGoesOn(){
        block();
        cheat();
        BoringBuild[] m = pair(3, 4);
        m[0].configureAny(true);
        step(60 * 5 * 20 + 200);
        float progress = m[0].progress;
        int left = rock();
        assertTrue(progress > 0f);
        Fi file = Fi.tempFile("boring");
        SaveIO.write(file);
        world(20, 20);
        SaveIO.load(file);
        state.set(GameState.State.playing);
        cheat();
        BoringBuild a = (BoringBuild)world.build(29, 40);
        step(1);
        assertTrue(a.digging);
        assertTrue(a.progress >= progress && a.progress < progress + 5f, progress + " became " + a.progress);
        assertEquals(left, rock());
        assertEquals(m[0].wear, a.wear, 0.0001f);
        step(60 * 5 * 80);
        assertEquals(400 - 80, rock());
        assertEquals(0, Mathf.round(a.progress));
    }
}
