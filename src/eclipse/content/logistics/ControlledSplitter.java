package eclipse.content.logistics;

import arc.*;
import arc.math.geom.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import arc.util.io.*;
import eclipse.content.transport.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.*;

/**
 * Splits one input (back) across output branches.
 * <ul>
 * <li>Even: branches take turns; a blocked branch is skipped.</li>
 * <li>Weighted: ratios such as 2:1 or 3:1:1 (weights 0-3; 0 disables a branch), applied over time with smooth
 * weighted round-robin. Only branches that can accept are counted, so blocked branches don't stall the others.</li>
 * <li>Priority: the first branch in the order gets everything it can take; later branches get the rest.</li>
 * </ul>
 * Used by the Controlled Splitter (1x1, branches = left/front/right) and the Line Balancer (2x2, up to 4 branches,
 * one per adjacent building on the output sides). Config: Integer mode, Point2(branch, weight), Point2(10 + rank, branch)
 * for the priority order, Point2[] full state, null resets.
 */
public class ControlledSplitter extends RoutingBlock{
    /** Modes: branches take turns, by weight, or in a priority order. */
    public static final int even = 0, weighted = 1, priority = 2, modes = 3;
    /** The highest weight a branch can have. */
    public static final int maxWeight = 3;
    /** Point2 configs: x = setMode sets the mode to y; x = setRank + k puts branch y at rank k of the priority order. */
    static final int setMode = 9, setRank = 10;
    /** The output sides of a 1x1 splitter, in branch order: left, front, right. */
    static final int[] branchSides = {1, 0, 3};
    static final String[] modeKeys = {"eclipse-split-even", "eclipse-split-weighted", "eclipse-split-priority"};
    public int maxBranches = 3;
    /** Line Balancer mode: each adjacent building on the output sides is a branch, and every side but the front also accepts input. */
    public boolean perBuilding = false;

    public ControlledSplitter(String name){
        super(name);
        config(Integer.class, (SplitterBuild b, Integer mode) -> b.mode = Math.max(0, Math.min(mode, modes - 1)));
        sideConfigs(this);
    }

    @Override
    public boolean rotatedOutput(int fromX, int fromY, Tile destination){
        return LineJoins.closed(this, fromX, fromY, destination, branchSides);
    }

    public class SplitterBuild extends RoutingBuild implements SideConfig{
        public int mode = even;
        public final int[] weights = new int[maxBranches];
        public final int[] order = new int[maxBranches];
        /** Smooth weighted round-robin credits, and last time each branch was served (even mode). */
        final float[] credit = new float[maxBranches];
        final float[] lastServed = new float[maxBranches];
        final Seq<Building> branches = new Seq<>();

        {
            reset();
        }

        public void reset(){
            mode = even;
            for(int i = 0; i < maxBranches; i++){
                weights[i] = 1;
                order[i] = i;
                credit[i] = 0f;
            }
        }

        public void apply(Point2 p){
            if(p.x == setMode){
                mode = Math.max(0, Math.min(p.y, modes - 1));
            }else if(p.x >= 0 && p.x < maxBranches){
                weights[p.x] = Math.max(0, Math.min(p.y, maxWeight));
            }else if(p.x >= setRank && p.x < setRank + maxBranches && p.y >= 0 && p.y < maxBranches){
                int rank = p.x - setRank;
                for(int i = 0; i < maxBranches; i++){
                    if(order[i] == p.y){
                        order[i] = order[rank];
                        order[rank] = p.y;
                        break;
                    }
                }
            }
        }

        @Override
        public void onProximityUpdate(){
            super.onProximityUpdate();
            branches.clear();
            if(perBuilding){
                for(int side : branchSides) for(Building b : sides[side]) if(branches.size < maxBranches) branches.add(b);
            }else{
                //1x1: one branch per side, kept in fixed positions (left, front, right) even when a side is empty
                for(int side : branchSides) branches.add(sides[side].isEmpty() ? null : sides[side].first());
            }
        }

        @Override
        public boolean acceptsFrom(Building source){
            int r = rel(source);
            return perBuilding ? r >= 1 && !branches.contains(source) : r == 2;
        }

        /** Branch index side for drawing/marking. */
        int sideOf(int branch){
            Building b = branch < branches.size ? branches.get(branch) : null;
            return b == null ? branchSides[Math.min(branch, branchSides.length - 1)] : rel(b);
        }

        boolean open(Building source, int i, Item item){
            Building b = i < branches.size ? branches.get(i) : null;
            return b != null && canPass(source, b, item);
        }

        @Override
        public @Nullable Building route(@Nullable Building source, Item item, boolean commit){
            int chosen = -1;
            int n = Math.min(branches.size, maxBranches);
            if(mode == priority){
                for(int k = 0; k < n && chosen < 0; k++) if(open(source, order[k], item)) chosen = order[k];
            }else if(mode == weighted){
                float total = 0f, best = -Float.MAX_VALUE;
                for(int i = 0; i < n; i++){
                    if(weights[i] <= 0 || !open(source, i, item)) continue;
                    total += weights[i];
                    float c = credit[i] + weights[i];
                    if(c > best){
                        best = c;
                        chosen = i;
                    }
                }
                if(chosen >= 0 && commit){
                    for(int i = 0; i < n; i++) if(weights[i] > 0 && open(source, i, item)) credit[i] += weights[i];
                    credit[chosen] -= total;
                }
            }else{
                //even: the open branch served longest ago
                float oldest = Float.MAX_VALUE;
                for(int i = 0; i < n; i++){
                    if(open(source, i, item) && lastServed[i] < oldest){
                        oldest = lastServed[i];
                        chosen = i;
                    }
                }
            }

            if(chosen < 0){
                if(commit) for(int i = 0; i < n; i++) markBlocked(sideOf(i));
                return null;
            }
            if(commit){
                lastServed[chosen] = Time.time + chosen * 0.001f;
            }
            return branches.get(chosen);
        }

        @Override
        public void buildConfiguration(Table table){
            table.background(Styles.black6);
            table.table(t -> {
                for(int m = 0; m < modes; m++){
                    int mm = m;
                    t.button(Core.bundle.get(modeKeys[m]), Styles.flatTogglet, () -> configure(mm)).height(36f).growX().checked(b -> mode == mm);
                }
            }).growX().row();
            for(int i = 0; i < maxBranches; i++){
                int branch = i;
                table.table(t -> {
                    t.add(Core.bundle.format("eclipse-split-branch", branch + 1)).padRight(6f);
                    for(int w = 0; w <= maxWeight; w++){
                        int ww = w;
                        t.button(String.valueOf(w), Styles.flatTogglet, () -> configure(new Point2(branch, ww))).size(36f).checked(b -> weights[branch] == ww);
                    }
                    t.button(Core.bundle.get("eclipse-split-first"), Styles.flatTogglet, () -> configure(new Point2(setRank, branch)))
                        .height(36f).padLeft(6f).checked(b -> order[0] == branch);
                }).left().row();
            }
            resetButton(table, this);
        }

        @Override
        public Object config(){
            Point2[] all = new Point2[1 + maxBranches * 2];
            all[0] = new Point2(setMode, mode);
            for(int i = 0; i < maxBranches; i++){
                all[1 + i] = new Point2(i, weights[i]);
                all[1 + maxBranches + i] = new Point2(setRank + i, order[i]);
            }
            return all;
        }

        @Override
        public byte version(){
            return 2;
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.b(mode);
            write.b(maxBranches);
            for(int i = 0; i < maxBranches; i++){
                write.b(weights[i]);
                write.b(order[i]);
            }
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            if(revision >= 2){
                mode = read.b();
                int n = read.b();
                for(int i = 0; i < n; i++){
                    byte w = read.b(), o = read.b();
                    if(i < maxBranches){
                        weights[i] = w;
                        order[i] = o;
                    }
                }
            }
        }
    }
}
