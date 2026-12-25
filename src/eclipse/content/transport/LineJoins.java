package eclipse.content.transport;

import arc.math.*;
import mindustry.gen.*;
import mindustry.world.*;
import mindustry.world.blocks.*;

import static mindustry.Vars.*;

/**
 * Which belts and conduits are drawn joined to a block. The game bends a line towards a neighbour that gives something
 * out, but takes a block with {@code rotate = true} to do so only at its front (and never sees the front of one larger
 * than 1x1). A rotating block that gives out elsewhere overrides {@link Block#rotatedOutput(int, int, Tile)}, where true
 * means "not joined here".
 */
public final class LineJoins{

    private LineJoins(){}

    /** Whether the line at {@code line} is beside none of the sides the block at (x, y) gives out of (0 front, 1 left, 2 back, 3 right). */
    public static boolean closed(Block block, int x, int y, Tile line, int... outputSides){
        Building b = world.build(x, y);
        //still a build plan: the game doesn't say which way it faces
        if(b == null || b.block != block) return false;
        int side = Mathf.mod(b.relativeTo(line) - b.rotation, 4);
        for(int s : outputSides) if(s == side) return false;
        return true;
    }

    /** Redraws the lines around a building whose outputs changed; the game only looks when something is built or removed. */
    public static void refresh(Building b){
        for(Building other : b.proximity) if(other.block instanceof Autotiler) other.onProximityUpdate();
    }
}
