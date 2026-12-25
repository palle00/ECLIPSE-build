package eclipse.content.transport;

import arc.math.geom.*;
import eclipse.content.augments.*;
import eclipse.content.augments.AugmentationCoupler.*;
import eclipse.content.machines.*;
import eclipse.content.machines.RecipeCrafter.*;
import eclipse.content.machines.electrolyzer.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.distribution.Conveyor.*;
import mindustry.world.blocks.liquid.Conduit.*;
import org.junit.jupiter.api.*;

import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** Belts and conduits bend towards a block on the sides it gives something out of, and run straight past the others. */
class LineJoinsTest{
    static final String front = "F", frontAndSides = "FLR", everySide = "FLBR", none = "";

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    static Block block(String name){
        Block b = content.block("eclipse-" + name);
        assertNotNull(b, name);
        return b;
    }

    /** A line running along one side of a building (0 front, 1 left, 2 back, 3 right), starting next to it. */
    static Building lineAt(Building b, Block line, int side){
        int size = b.block.size, dir = (side + b.rotation) % 4;
        Point2 d = Geometry.d4(dir);
        int reach = d.x + d.y > 0 ? size / 2 + 1 : (size - 1) / 2 + 1;
        return place(line, b.tileX() + d.x * reach, b.tileY() + d.y * reach, (dir + 1) % 4);
    }

    static boolean bent(Building line){
        return (line instanceof ConveyorBuild c ? c.blendbits : ((ConduitBuild)line).blendbits) != 0;
    }

    /** The sides whose lines bend towards the building: F(ront), L(eft), B(ack), R(ight). */
    static String joins(Building b, Block line){
        StringBuilder out = new StringBuilder();
        for(int side = 0; side < 4; side++) if(bent(lineAt(b, line, side))) out.append("FLBR".charAt(side));
        return out.toString();
    }

    static void check(String name, Block line, String sides){
        for(int rotation = 0; rotation < 4; rotation++){
            world(20, 20);
            assertEquals(sides, joins(place(block(name), 10, 10, rotation), line), name + " at rotation " + rotation);
        }
    }

    @Test
    void beltsBendTowardsEveryOutputOfARouter(){
        for(String name : new String[]{"controlled-splitter", "line-balancer", "three-way-sorter", "distribution-hub", "advanced-item-filter"}){
            check(name, Blocks.conveyor, frontAndSides);
        }
        for(String name : new String[]{"priority-merger", "flow-meter", "batch-gate", "small-logistics-buffer", "industrial-logistics-buffer"}){
            check(name, Blocks.conveyor, front);
        }
    }

    @Test
    void conduitsBendTowardsEveryOutputOfAValve(){
        check("liquid-balancer", Blocks.conduit, frontAndSides);
        check("liquid-overflow-valve", Blocks.conduit, frontAndSides);
        check("reserve-valve", Blocks.conduit, front);
        check("liquid-analyzer", Blocks.conduit, front);
    }

    @Test
    void conduitsBendTowardsMachinesThatPushWasteOutAnywhere(){
        check("boring-machine", Blocks.conduit, everySide);
        check("combined-cycle-turbine", Blocks.conduit, everySide);
    }

    @Test
    void beltsRunStraightPastBlocksThatOnlyTakeItems(){
        for(String name : new String[]{"boring-machine", "robot-dispatch-hub", "emergency-repair-dispatch-bay", "orbital-weapons-platform", "water-treatment-plant"}){
            check(name, Blocks.conveyor, none);
        }
    }

    @Test
    void conduitsFollowTheChosenRecipe(){
        for(int rotation = 0; rotation < 4; rotation++){
            world(20, 20);
            RecipeBuild machine = (RecipeBuild)place(Electrolyzer.electrolyzer, 10, 10, rotation);
            RecipeCrafter crafter = (RecipeCrafter)machine.block;
            Building[] lines = new Building[4];
            for(int side = 0; side < 4; side++) lines[side] = lineAt(machine, Blocks.conduit, side);
            for(int side = 0; side < 4; side++) assertFalse(bent(lines[side]), "joined without a recipe");
            for(Recipe r : crafter.recipes){
                machine.select(r, 0);
                for(int side = 0; side < 4; side++){
                    assertEquals(r.liquidLeaves(side), bent(lines[side]), r.output() + ", side " + side + ", rotation " + rotation);
                }
            }
        }
    }

    @Test
    void beltsBendTowardsACouplerOnlyWhileItRecycles(){
        world(20, 20);
        CouplerBuild coupler = (CouplerBuild)place(block("augmentation-coupler"), 10, 10);
        Building belt = lineAt(coupler, Blocks.conveyor, 1);
        AugmentModule recycler = AugmentModule.all().find(m -> m.recycleFraction > 0f);
        assertFalse(bent(belt), "joined without a module");
        coupler.handleStack(recycler, 1, null);
        assertTrue(bent(belt), "not joined with a recycling module");
        coupler.removeStack(recycler, 1);
        assertFalse(bent(belt), "still joined after the module was taken out");
    }
}
