package eclipse.world;

import arc.math.geom.*;
import arc.struct.*;
import eclipse.content.support.surgesuperalloysupport.*;
import eclipse.content.support.titaniumsupport.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;
import org.junit.jupiter.api.*;

import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** What rock counts as what, how dark a tunnel is, and what lights it. */
class TunnelLightTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    /** Rock from x = 10 on with a tunnel two tiles wide into it, along y = 20 and 21. */
    static void tunnel(int length){
        world(60, 40);
        world.tiles.each((x, y) -> {
            if(x >= 10) world.tile(x, y).setBlock(Blocks.stoneWall);
        });
        IntSeq tiles = new IntSeq();
        for(int x = 10; x < 10 + length; x++) for(int y = 20; y < 22; y++) tiles.add(Point2.pack(x, y));
        TunnelExcavation.excavate(tiles, true);
        step(1);
        TunnelLight.update();
    }

    static float dark(int x, int y){
        return TunnelLight.at(x, y);
    }

    /** Looks at the lights again, as it does every quarter of a second. */
    static void relight(){
        step(3);
        TunnelLight.timer = TunnelLight.interval;
        TunnelLight.update();
    }

    @Test
    void aTunnelIsDarkFromThreeTilesInside(){
        tunnel(20);
        assertEquals(0f, dark(9, 20), "open ground");
        assertEquals(0.65f / 3f, dark(10, 20), 0.001f);
        assertEquals(0.65f * 2f / 3f, dark(11, 21), 0.001f);
        assertEquals(0.65f, dark(12, 20), 0.001f);
        assertEquals(0.65f, dark(25, 21), 0.001f);
        assertEquals(0.65f, dark(25, 22), 0.001f, "the rock beside it");
        assertEquals(0f, dark(25, 24), "rock further off");

        //through to the other side: light from there as well
        IntSeq rest = new IntSeq();
        for(int x = 30; x < 60; x++) for(int y = 20; y < 22; y++) rest.add(Point2.pack(x, y));
        for(int y = 0; y < 40; y++) world.tile(59, y).setBlock(Blocks.air);
        TunnelExcavation.excavate(rest, true);
        TunnelLight.update();
        assertEquals(0.65f / 3f, dark(58, 20), 0.001f);
        assertEquals(0.65f, dark(40, 20), 0.001f);
    }

    @Test
    void aClearedOutcropStaysBright(){
        world(40, 40);
        IntSeq tiles = new IntSeq();
        for(int x = 10; x < 17; x++) for(int y = 10; y < 17; y++){
            world.tile(x, y).setBlock(Blocks.stoneWall);
            tiles.add(Point2.pack(x, y));
        }
        TunnelExcavation.excavate(tiles, true);
        TunnelLight.update();
        assertEquals(0f, dark(13, 13));
    }

    @Test
    void anIlluminatorLightsEightTilesOfTunnel(){
        world(20, 20);
        assertFalse(Blocks.illuminator.isVisible());
        tunnel(40);
        assertTrue(Blocks.illuminator.isVisible(), "can be built where there is a tunnel to light");
        state.rules.teams.get(Team.sharded).cheat = true;
        place(Blocks.illuminator, 25, 20);
        relight();
        assertEquals(0f, dark(25, 20), 0.001f);
        assertEquals(0f, dark(28, 21), 0.001f, "full light in the inner half");
        assertTrue(dark(31, 20) > 0.05f && dark(31, 20) < 0.6f, "fading: " + dark(31, 20));
        assertEquals(0.65f, dark(33, 20), 0.001f, "8 tiles away");

        state.rules.teams.get(Team.sharded).cheat = false;
        relight();
        assertEquals(0.65f, dark(26, 20), 0.001f, "without power");
    }

    @Test
    void lightDoesNotGoThroughRock(){
        tunnel(40);
        state.rules.teams.get(Team.sharded).cheat = true;
        IntSeq beside = new IntSeq();
        for(int x = 10; x < 50; x++) for(int y = 24; y < 26; y++) beside.add(Point2.pack(x, y));
        TunnelExcavation.excavate(beside, true);
        place(Blocks.illuminator, 25, 24);
        relight();
        assertEquals(0f, dark(25, 25), 0.001f);
        assertEquals(0.65f, dark(25, 20), 0.001f);
    }

    @Test
    void supportsLightTheirSurroundings(){
        tunnel(40);
        place(TitaniumSupport.titaniumSupport, 25, 20);
        relight();
        assertEquals(0f, dark(25, 20), 0.001f);
        assertTrue(dark(27, 20) < 0.6f, "a tile beside it: " + dark(27, 20));
        assertEquals(0.65f, dark(29, 20), 0.001f);
    }

    @Test
    void aSupportsReachAndLoadGoWithItsSize(){
        world(80, 80);
        world.tiles.each((x, y) -> world.tile(x, y).setBlock(Blocks.stoneWall));
        IntSeq hall = new IntSeq();
        for(int x = 30; x < 45; x++) for(int y = 30; y < 45; y++) hall.add(Point2.pack(x, y));
        TunnelExcavation.excavate(hall, true);
        place(SurgeSuperalloySupport.surgeSuperalloySupport, 37, 37);
        step(1);
        //13 x 13 tiles away from the walls, less its own 9, all but the corners within 9 tiles
        var pillar = TunnelExcavation.stability.pillars.first();
        assertEquals(110, pillar.capacity);
        assertEquals(169 - 9, pillar.tiles.size, 4f);
        assertTrue(pillar.stress() > 1.4f, "one is not enough for a hall of 15 x 15");
    }

    @Test
    void everyWallIsOneKindOfRock(){
        int[] walls = new int[RockType.values().length];
        for(Block b : content.blocks()) if(b instanceof StaticWall) walls[RockType.of(b).ordinal()]++;
        assertEquals(9, walls[RockType.soluble.ordinal()]);
        assertEquals(6, walls[RockType.acid.ordinal()]);
        assertEquals(6, walls[RockType.carbon.ordinal()]);
        assertEquals(2, walls[RockType.hard.ordinal()]);
        for(Block b : new Block[]{Blocks.stoneWall, Blocks.daciteWall, Blocks.rhyoliteWall, Blocks.crystallineStoneWall,
            content.block("eclipse-tide-basalt-wall"), content.block("eclipse-ironhold-slag-wall")}) assertEquals(RockType.silicate, RockType.of(b), b.name);
        for(int i = 0; i < RockType.reagents.length; i++) assertNotNull(RockType.dissolvedBy(RockType.reagents[i]), RockType.reagents[i].name);
    }
}
