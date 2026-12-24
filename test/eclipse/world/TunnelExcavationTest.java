package eclipse.world;

import arc.files.*;
import arc.math.geom.*;
import arc.struct.*;
import eclipse.content.machines.*;
import eclipse.content.machines.boringmachine.*;
import eclipse.content.support.SupportBlock.*;
import eclipse.content.support.titaniumsupport.*;
import eclipse.test.*;
import eclipse.world.TunnelStability.*;
import mindustry.content.*;
import mindustry.core.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.io.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;
import org.junit.jupiter.api.*;

import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** Dug tiles: what may be dug, how it weighs on supports, cave-ins, and what the save keeps. */
class TunnelExcavationTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    /** An 80x80 world, solid stone wall but for a strip along the left side. */
    static void mountain(){
        world(80, 80);
        state.markers = new MapMarkers();
        world.tiles.each((x, y) -> {
            if(x >= 10) world.tile(x, y).setBlock(Blocks.stoneWall);
        });
    }

    static IntSeq area(int x, int y, int width, int height){
        IntSeq tiles = new IntSeq();
        for(int i = 0; i < width; i++) for(int j = 0; j < height; j++) tiles.add(Point2.pack(x + i, y + j));
        return tiles;
    }

    static SupportBuild support(int x, int y){
        SupportBuild b = (SupportBuild)place(TitaniumSupport.titaniumSupport, x, y);
        step(1);
        return b;
    }

    /** Digs and lets the loads settle. */
    static void dig(IntSeq tiles){
        TunnelExcavation.excavate(tiles, true);
        step(1);
    }

    static int loose(){
        int loose = 0;
        for(IntSeq group : TunnelExcavation.stability.loose) loose += group.size;
        return loose;
    }

    @Test
    void onlyNaturalRockCanBeDug(){
        world(20, 20);
        Seq<String> wrong = new Seq<>();
        ObjectSet<Block> not = ObjectSet.with(Blocks.darkMetal, Blocks.metalWall1, Blocks.pine, Blocks.snowPine, Blocks.sporePine, Blocks.boulder, Blocks.copperWall,
            content.block("eclipse-tide-wreck-wall"), content.block("eclipse-ironhold-bulwark-wall"), content.block("eclipse-hive-engulfed-wall"), content.block("eclipse-tide-palm"));
        ObjectSet<Block> rock = ObjectSet.with(Blocks.stoneWall, Blocks.sandWall, Blocks.redDiamondWall, Blocks.beryllicStoneWall,
            content.block("eclipse-tide-basalt-wall"), content.block("eclipse-ironhold-slag-wall"), content.block("eclipse-hive-flesh-wall"));
        for(ObjectSet<Block> blocks : new ObjectSet[]{not, rock}){
            for(Block b : blocks){
                world.tile(5, 5).setBlock(b);
                if(TunnelExcavation.isRock(5, 5) != (blocks == rock)) wrong.add(b.name);
            }
        }
        assertTrue(wrong.isEmpty(), () -> "taken for the wrong thing: " + wrong);
    }

    @Test
    void diggingLeavesTheFloorThatBelongsToTheWall(){
        Seq<String> bad = new Seq<>();
        for(Block wall : content.blocks()){
            if(!(wall instanceof StaticWall)) continue;
            world(12, 12);
            Tile tile = world.tile(6, 6);
            tile.setFloor(Blocks.deepwater.asFloor()); //what a map happens to have under a wall
            tile.setOverlay(Blocks.oreCopper);
            tile.setBlock(wall);
            if(!TunnelExcavation.isRock(tile)) continue;
            dig(area(6, 6, 1, 1));
            if(tile.block() != Blocks.air || !tile.floor().hasSurface() || tile.overlay() != Blocks.air) bad.add(wall.name + ": " + tile.floor().name + ", " + tile.overlay().name);
            if(tile.floor().wall != wall && content.blocks().contains(b -> b instanceof Floor f && f.wall == wall && f.hasSurface())) bad.add(wall.name + " leaves " + tile.floor().name);
        }
        assertTrue(bad.isEmpty(), () -> bad.toString("\n"));
        //a floor that fits already stays
        world(12, 12);
        world.tile(6, 6).setFloor(Blocks.magmarock.asFloor());
        world.tile(6, 6).setBlock(Blocks.duneWall);
        dig(area(6, 6, 1, 1));
        assertEquals(Blocks.magmarock, world.tile(6, 6).floor());
    }

    @Test
    void onlyTilesAwayFromRockWeigh(){
        mountain();
        dig(area(20, 20, 20, 2));
        assertEquals(0, loose(), "2 wide");
        mountain();
        dig(area(20, 20, 10, 3));
        assertEquals(8, loose(), "3 wide: the middle row, without its two ends");
        mountain();
        dig(area(20, 20, 10, 10));
        assertEquals(64, loose(), "10 x 10 room");
    }

    @Test
    void theNearestSupportInReachCarriesATile(){
        mountain();
        dig(area(20, 20, 24, 3));
        SupportBuild a = support(24, 20), b = support(34, 20);
        assertEquals(TunnelExcavation.stability.pillars.size, 2);
        assertEquals(22 - 4, a.carried() + b.carried() + loose(), "the middle row, without what the supports stand on");
        assertTrue(a.carried() > 0 && b.carried() > 0, a.carried() + " and " + b.carried());
        for(Pillar p : TunnelExcavation.stability.pillars){
            for(int i = 0; i < p.tiles.size; i++){
                int x = Point2.x(p.tiles.get(i)), y = Point2.y(p.tiles.get(i));
                float own = arc.math.Mathf.dst(x, y, p.x, p.y);
                assertTrue(own <= 5f, "carries a tile " + own + " away");
                for(Pillar o : TunnelExcavation.stability.pillars) assertTrue(own <= arc.math.Mathf.dst(x, y, o.x, o.y), "another support is nearer");
            }
        }
        int before = b.carried();
        a.tile.remove();
        step(1);
        assertTrue(b.carried() >= before && loose() > 0, "the lost support's tiles go to the next one in reach, the rest hang loose");
    }

    @Test
    void theTableOfRockLoss(){
        float[][] table = {{0f, 1f}, {0.4f, 1f}, {0.5f, 1.375f}, {0.6f, 1.75f}, {0.8f, 2.5f}, {0.9f, 3.75f}, {1f, 5f}};
        for(float[] row : table) assertEquals(row[1], TunnelStability.loadFor(row[0]), 0.001f, "at " + row[0]);
    }

    @Test
    void aSupportWeighsMoreWhenTheRockAroundItIsGone(){
        //a lone hill, dug out but for its rim
        world(80, 80);
        for(int i : area(30, 30, 14, 14).toArray()) world.tile(i).setBlock(Blocks.stoneWall);
        dig(area(31, 31, 12, 12));
        SupportBuild s = support(36, 36);
        float removed = 144f / 196f;
        Pillar p = TunnelExcavation.stability.pillar(s.pos());
        assertEquals(TunnelStability.loadFor(removed), p.multiplier, 0.001f);
        assertEquals(p.tiles.size * p.multiplier / 16f, s.stress(), 0.001f);
    }

    @Test
    void twelveLooseTilesHoldAndThirteenCaveIn(){
        mountain();
        dig(area(20, 20, 14, 3));
        assertEquals(12, loose());
        assertTrue(TunnelExcavation.caveIns.isEmpty());
        dig(area(34, 20, 1, 3));
        assertEquals(13, loose());
        assertEquals(1, TunnelExcavation.caveIns.size);
        assertEquals(1, state.markers.mapMarkers.size, "a mark on the minimap");
        //a support in time stops it
        step(60 * 30);
        support(27, 20);
        assertTrue(TunnelExcavation.caveIns.isEmpty());
        assertEquals(0, state.markers.mapMarkers.size);
        step(60 * 30);
        assertFalse(world.tile(27, 22).solid(), "it fell in all the same");
    }

    @Test
    void aCaveInPutsTheSameRockBackAndDestroysWhatStandsThere(){
        mountain();
        //rock of two kinds, with something else than plain stone under it
        for(int i : area(30, 20, 10, 3).toArray()){
            world.tile(i).setBlock(Blocks.iceWall);
            world.tile(i).setFloor(Blocks.basalt.asFloor());
            world.tile(i).setOverlay(Blocks.oreLead);
        }
        dig(area(20, 20, 20, 3));
        place(Blocks.conveyor, 25, 21);
        place(Blocks.container, 32, 20);
        Building machine = place(BoringMachine.boringMachine, 41, 23); //in the rock, 2 tiles away
        state.rules.unitCap = 5;
        Unit dagger = UnitTypes.dagger.create(Team.sharded);
        dagger.set(28 * tilesize, 21 * tilesize);
        dagger.add();
        //the clock starts when the roof hangs, and runs 45 seconds
        step(60 * 44);
        assertFalse(world.tile(26, 21).solid());
        step(60 * 2);
        for(int x = 21; x < 39; x++){
            Tile tile = world.tile(x, 21);
            assertEquals(x < 30 ? Blocks.stoneWall : Blocks.iceWall, tile.block(), "at " + x);
            assertEquals(x < 30 ? Blocks.stone : Blocks.basalt, tile.floor(), "at " + x);
            assertEquals(x < 30 ? Blocks.air : Blocks.oreLead, tile.overlay(), "at " + x);
        }
        assertNull(world.build(32, 20), "the container");
        assertFalse(world.tile(33, 20).solid(), "only the loose tiles fall");
        assertEquals(0.7f, machine.healthf(), 0.01f, "a boring machine nearby is shaken");
        assertEquals(0.25f, ((BoringMachineBlock.BoringBuild)machine).wear, 0.001f, "and worn");
        assertEquals(0.4f, dagger.healthf(), 0.01f, "the unit under it");
        assertFalse(dagger.tileOn().solid(), "the unit is out of the rock");
        assertTrue(TunnelExcavation.caveIns.isEmpty() && loose() == 0, "what came back carries its surroundings again");
    }

    @Test
    void anOverloadedSupportFallsWithWhatItCarries(){
        mountain();
        dig(area(20, 20, 12, 8));
        SupportBuild s = support(25, 23);
        assertTrue(s.stress() > 1f, "stress " + s.stress());
        assertTrue(TunnelExcavation.caveIns.contains(c -> c.support == s.pos()));
        int carried = s.carried();
        IntSeq tiles = new IntSeq(TunnelExcavation.stability.pillar(s.pos()).tiles);
        step(60 * 46);
        assertFalse(s.isValid());
        for(int i = 0; i < carried; i++) assertTrue(world.tile(tiles.get(i)).solid());
        assertTrue(world.tile(25, 23).solid(), "where it stood");
    }

    @Test
    void outcropsNeverCaveInButTheRestOfAMountainDoes(){
        world(80, 80);
        for(int i : area(20, 20, 10, 6).toArray()) world.tile(i).setBlock(Blocks.stoneWall); //60 tiles
        dig(area(20, 20, 9, 6));
        assertEquals(0, loose());
        dig(area(29, 20, 1, 6));
        step(60 * 50);
        assertFalse(world.tile(24, 22).solid());

        world(80, 80);
        for(int i : area(20, 20, 20, 6).toArray()) world.tile(i).setBlock(Blocks.stoneWall);
        dig(area(20, 20, 19, 6));
        assertTrue(loose() > 12, "a mountain cut down to a small rest is no outcrop");
        assertFalse(TunnelExcavation.isOutcrop(area(39, 20, 1, 6)));
    }

    @Test
    void drillHeadsHoldTheRockAroundThem(){
        mountain();
        dig(area(20, 20, 20, 3));
        assertFalse(TunnelExcavation.caveIns.isEmpty());
        TunnelExcavation.hold(1, 26, 21);
        TunnelExcavation.hold(2, 36, 21);
        step(1);
        assertTrue(TunnelExcavation.caveIns.isEmpty());
        assertEquals(0, loose());
        step(60 * 59);
        assertTrue(TunnelExcavation.caveIns.isEmpty(), "let go too early");
        step(60 * 2);
        assertFalse(TunnelExcavation.caveIns.isEmpty(), "never let go");
    }

    @Test
    void protectedRock(){
        mountain();
        state.rules.borderDarkness = true;
        assertTrue(TunnelExcavation.isProtected(world.tile(79, 40), Team.sharded), "the edge of the map");
        assertFalse(TunnelExcavation.isProtected(world.tile(40, 40), Team.sharded), "deep inside the rock");
        world.tile(50, 50).setBlock(Blocks.coreShard, Team.crux);
        state.teams.updateTeamStats();
        assertTrue(TunnelExcavation.isProtected(world.tile(55, 50), Team.sharded), "beside an enemy core");
        assertFalse(TunnelExcavation.isProtected(world.tile(55, 50), Team.crux), "beside one's own core");
    }

    @Test
    void theSaveKeepsWhatWasDugAndTheRunningCountdown(){
        mountain();
        for(int i : area(20, 20, 8, 3).toArray()) world.tile(i).setBlock(Blocks.iceWall);
        dig(area(20, 20, 20, 3));
        TunnelExcavation.hold(7, 60, 60);
        step(60 * 20);
        float left = TunnelExcavation.caveIns.first().time;
        Fi file = Fi.tempFile("tunnel");
        SaveIO.write(file);
        world(20, 20);
        assertFalse(TunnelExcavation.isOpen(21, 21), "a new map starts without dug tiles");
        SaveIO.load(file);
        state.set(GameState.State.playing);
        assertTrue(TunnelExcavation.isOpen(21, 21) && TunnelExcavation.held(60, 60));
        assertEquals(left, TunnelExcavation.caveIns.first().time, 1f);
        step(60 * 26);
        assertEquals(Blocks.iceWall, world.tile(22, 21).block());
        assertEquals(Blocks.stoneWall, world.tile(32, 21).block());
    }

    @Test
    void supportsOnlyStandOnDugTiles(){
        mountain();
        dig(area(20, 20, 6, 3));
        Block support = TitaniumSupport.titaniumSupport;
        assertTrue(support.canPlaceOn(world.tile(22, 20), Team.sharded, 0));
        assertFalse(support.canPlaceOn(world.tile(22, 22), Team.sharded, 0), "half in the rock");
        assertFalse(support.canPlaceOn(world.tile(4, 20), Team.sharded, 0), "on open ground");
        assertTrue(Build.validPlace(support, Team.sharded, 22, 20, 0, false), "the game itself refuses it");
    }

    @Test
    void aPlanShowsWhatDiggingWouldDo(){
        mountain();
        TunnelStability after = TunnelExcavation.planDig(area(20, 20, 12, 5));
        assertEquals(30, after.largestLoose(), "a 12 x 5 hall has 10 x 3 tiles away from the rock");
        assertEquals(0, loose(), "nothing was dug");
        dig(area(20, 20, 12, 5));
        assertEquals(30, loose());
    }
}
