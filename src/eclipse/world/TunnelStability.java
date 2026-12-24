package eclipse.world;

import arc.graphics.*;
import arc.math.*;
import arc.math.geom.*;
import arc.struct.*;
import arc.util.*;

import static eclipse.world.TunnelExcavation.*;

/**
 * How dug tiles weigh on supports, worked out from scratch each time something changes: a tile next to rock carries
 * itself, every other one weighs 1 on the nearest support in reach, and those with none in reach are loose. Outcrops
 * never need support. Give it tiles that are still rock and a support that isn't built yet to see what they would change.
 */
public class TunnelStability{
    /** Rock this far around a support counts when working out how much of it is gone. */
    public static final int rockRadius = 16;
    /** Share of the rock removed, and what the load is multiplied by at that share; evenly scaled in between. */
    static final float[] lossShare = {0.4f, 0.6f, 0.8f, 0.9f, 1f}, lossLoad = {1f, 1.75f, 2.5f, 3.75f, 5f};

    /** A support as the calculation sees it. */
    public static class Pillar{
        /** The position of its building, or where it would be built. */
        public final int pos;
        /** The tile at its bottom left, and its centre, in tiles. */
        public final int left, bottom;
        public final float x, y;
        public final int size, capacity;
        public final float reach;
        /** The tiles it carries. */
        public final IntSeq tiles = new IntSeq();
        /** How many of them a boring machine still holds. */
        public int held;
        /** What the load is multiplied by for the rock removed around it. */
        public float multiplier = 1f;

        public Pillar(int pos, int tileX, int tileY, int size, int capacity, float reach){
            this.pos = pos;
            this.size = size;
            this.capacity = capacity;
            this.reach = reach;
            left = tileX - (size - 1) / 2;
            bottom = tileY - (size - 1) / 2;
            x = left + (size - 1) / 2f;
            y = bottom + (size - 1) / 2f;
        }

        /** Load as a share of its capacity, with every tile it carries. */
        public float stress(){
            return tiles.size * multiplier / capacity;
        }

        /** The same without the tiles a boring machine holds for now: above 1 it gives way. */
        public float bearing(){
            return (tiles.size - held) * multiplier / capacity;
        }

        boolean covers(int tx, int ty){
            return tx >= left && ty >= bottom && tx < left + size && ty < bottom + size;
        }
    }

    public final Seq<Pillar> pillars = new Seq<>();
    /** Groups of connected loose tiles. */
    public final Seq<IntSeq> loose = new Seq<>();

    private final @Nullable IntSet planned;

    /** @param planned rock tiles to treat as dug already, or null */
    public TunnelStability(Seq<Pillar> supports, @Nullable IntSet planned){
        this.planned = planned;
        pillars.set(supports);
        pillars.sort((a, b) -> Integer.compare(a.pos, b.pos)); //the same order, so the same choice between two equally near supports, on every client

        IntIntMap carrier = new IntIntMap();
        IntFloatMap nearest = new IntFloatMap();
        for(int i = 0; i < pillars.size; i++) reach(i, carrier, nearest);

        IntSeq open = new IntSeq();
        for(var it = dug.keys(); it.hasNext; ) open.add(it.next());
        if(planned != null) open.addAll(planned.iterator().toArray());
        open.sort();
        IntSet unsupported = new IntSet();
        Outcrops outcrops = new Outcrops();
        for(int i = 0; i < open.size; i++){
            int pos = open.get(i), x = Point2.x(pos), y = Point2.y(pos);
            if(!isOpen(x, y) || nextToRock(x, y) || outcrops.contains(pos)) continue;
            int by = carrier.get(pos, -1);
            if(by == -1){
                //a plan shows what is left once the machines have finished and let go
                if(planned != null || !held(x, y)) unsupported.add(pos);
            }else if(!pillars.get(by).covers(x, y)){
                pillars.get(by).tiles.add(pos);
                if(planned == null && held(x, y)) pillars.get(by).held++;
            }
        }
        for(Pillar p : pillars) p.multiplier = loadFor(removed(p));
        for(int i = 0; i < open.size; i++) if(unsupported.contains(open.get(i))) loose.add(group(open.get(i), unsupported));
    }

    public @Nullable Pillar pillar(int pos){
        return pillars.find(p -> p.pos == pos);
    }

    /** The size of the largest group of loose tiles. */
    public int largestLoose(){
        int most = 0;
        for(IntSeq group : loose) most = Math.max(most, group.size);
        return most;
    }

    /** Whether the tile is dug (or planned to be) and not rock again. */
    boolean isOpen(int x, int y){
        return (planned != null && planned.contains(Point2.pack(x, y))) || TunnelExcavation.isOpen(x, y);
    }

    boolean nextToRock(int x, int y){
        for(Point2 d : Geometry.d4) if(isWall(x + d.x, y + d.y) && !isOpen(x + d.x, y + d.y)) return true;
        return false;
    }

    /** Claims every tile in a support's reach that no earlier support is nearer to. */
    void reach(int index, IntIntMap carrier, IntFloatMap nearest){
        Pillar p = pillars.get(index);
        for(int x = Mathf.ceil(p.x - p.reach); x <= p.x + p.reach; x++){
            for(int y = Mathf.ceil(p.y - p.reach); y <= p.y + p.reach; y++){
                float dst = Mathf.dst(x, y, p.x, p.y);
                int pos = Point2.pack(x, y);
                if(dst > p.reach || dst >= nearest.get(pos, Float.MAX_VALUE)) continue;
                nearest.put(pos, dst);
                carrier.put(pos, index);
            }
        }
    }

    /** The share of the original rock around a support that is gone. */
    float removed(Pillar p){
        int rock = 0, gone = 0;
        for(int x = Mathf.ceil(p.x - rockRadius); x <= p.x + rockRadius; x++){
            for(int y = Mathf.ceil(p.y - rockRadius); y <= p.y + rockRadius; y++){
                if(!Mathf.within(x, y, p.x, p.y, rockRadius)) continue;
                if(isOpen(x, y)) gone++;
                else if(isRock(x, y)) rock++;
            }
        }
        return gone == 0 ? 0f : gone / (float)(rock + gone);
    }

    /** What the load is multiplied by once this share of the rock is gone. */
    public static float loadFor(float removed){
        for(int i = lossShare.length - 1; i > 0; i--){
            if(removed > lossShare[i - 1]) return Mathf.map(removed, lossShare[i - 1], lossShare[i], lossLoad[i - 1], lossLoad[i]);
        }
        return lossLoad[0];
    }

    /** The four steps of the stress display: how many lamps are lit. */
    public static int stage(float stress){
        return stress > 1f ? 4 : stress >= 0.75f ? 3 : stress >= 0.5f ? 2 : 1;
    }

    static final Color[] colors = {Color.valueOf("84f491"), Color.valueOf("ffe27a"), Color.valueOf("ffa14f"), Color.valueOf("f25555")};

    public static Color color(float stress){
        return colors[stage(stress) - 1];
    }

    /** Takes the group of connected tiles that {@code start} belongs to out of {@code tiles}. */
    static IntSeq group(int start, IntSet tiles){
        IntSeq group = IntSeq.with(start);
        tiles.remove(start);
        for(int i = 0; i < group.size; i++){
            int x = Point2.x(group.get(i)), y = Point2.y(group.get(i));
            for(Point2 d : Geometry.d4){
                int next = Point2.pack(x + d.x, y + d.y);
                if(tiles.remove(next)) group.add(next);
            }
        }
        return group;
    }

    /**
     * Which tiles belong to an outcrop: a formation of at most {@link TunnelExcavation#outcropSize} tiles, counting what
     * was already dug from it, so a mountain cut down to a small rest never becomes one. Remembers what it has measured.
     */
    static class Outcrops{
        final IntSet small = new IntSet(), large = new IntSet();

        boolean contains(int start){
            if(small.contains(start)) return true;
            if(large.contains(start)) return false;
            IntSeq formation = IntSeq.with(start);
            IntSet seen = IntSet.with(start);
            boolean isLarge = false;
            for(int i = 0; i < formation.size && !isLarge; i++){
                int x = Point2.x(formation.get(i)), y = Point2.y(formation.get(i));
                for(Point2 d : Geometry.d4){
                    int next = Point2.pack(x + d.x, y + d.y);
                    if(large.contains(next)) isLarge = true;
                    if((isRock(x + d.x, y + d.y) || TunnelExcavation.isOpen(x + d.x, y + d.y)) && seen.add(next)) formation.add(next);
                }
                if(formation.size > outcropSize) isLarge = true;
            }
            (isLarge ? large : small).addAll(formation);
            return !isLarge;
        }
    }
}
