package eclipse.content.units.tide;

import arc.math.geom.*;
import arc.struct.*;
import mindustry.game.*;
import mindustry.world.*;
import mindustry.world.blocks.storage.CoreBlock.*;

/**
 * Where a naval unit ends up on its way to a team's nearest core. The game leads boats along the route with the least land in it, and
 * they stop where that route first leaves the water: at the core's shore, or stuck in a pond.
 */
public class SeaRoute{
    final Seq<Tile> cores = new Seq<>();
    /** By tile: the water tile a boat from there stops at; null if it has no route. */
    final Tile[] stops;

    public SeaRoute(Tiles tiles, Team team){
        //read from the map: while a save loads, the team doesn't know its cores yet
        for(Tile t : tiles) if(t.build instanceof CoreBuild && t.isCenter() && t.team() == team) cores.add(t);
        stops = new Tile[tiles.width * tiles.height];
        int[] land = new int[stops.length];
        java.util.Arrays.fill(land, Integer.MAX_VALUE);
        //outward from the cores, tiles with less land on their route first
        Queue<Tile> next = new Queue<>();
        for(Tile core : cores){
            land[core.array()] = 0;
            next.addLast(core);
        }
        while(!next.isEmpty()){
            Tile t = next.removeFirst();
            for(Point2 d : Geometry.d4){
                Tile o = tiles.get(t.x + d.x, t.y + d.y);
                if(o == null || o.build == null && o.solid()) continue;
                boolean water = o.floor().isLiquid;
                int cost = land[t.array()] + (water ? 0 : 1);
                if(cost >= land[o.array()]) continue;
                land[o.array()] = cost;
                if(water) stops[o.array()] = t.floor().isLiquid && stops[t.array()] != null ? stops[t.array()] : o;
                if(water) next.addFirst(o);
                else next.addLast(o);
            }
        }
    }

    /** Whether a boat starting on this tile gets within this range (world units) of a core. */
    public boolean reaches(Tile from, float range){
        Tile stop = stops[from.array()];
        return stop != null && cores.contains(core -> stop.within(core, range));
    }
}
