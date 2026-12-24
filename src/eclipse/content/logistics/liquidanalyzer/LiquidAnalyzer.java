package eclipse.content.logistics.liquidanalyzer;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.util.*;
import eclipse.qol.common.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.logic.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.meta.*;

import static mindustry.Vars.*;

/**
 * Liquid Analyzer: placed in a pipe, it passes liquid from its back straight out of its front and measures how much of
 * each liquid went through per second, averaged over {@link #window} seconds, as the Flow Meter does for items.
 */
public class LiquidAnalyzer extends Block{
    public static final int window = 5;
    public static final float slotTicks = 30f;

    public LiquidAnalyzer(String name){
        super(name);
        update = true;
        solid = false;
        underBullets = true;
        rotate = true;
        hasLiquids = true;
        liquidCapacity = 20f;
        outputsLiquid = true;
        group = BlockGroup.liquids;
        envEnabled = Env.any;
    }

    @Override
    public void setBars(){
        super.setBars();
        addBar("eclipse-liquid-flow", (AnalyzerBuild e) -> new Bar(
            () -> Core.bundle.format("bar.eclipse-liquid-flow", e.last == null ? "-" : e.last.localizedName, Strings.autoFixed(e.rate(), 1)),
            () -> e.last == null ? Color.gray : e.last.color,
            () -> Math.min(e.rate() / 120f, 1f)));
    }

    public class AnalyzerBuild extends Building{
        /** Liquid passed over the window, per liquid (by id). */
        final RollingSum passed = new RollingSum(window, slotTicks, content.liquids().size);
        /** Real ticks counted (as the Flow Meter: overdrive must not change the reading). */
        double clock;
        /** The liquid that passed last. */
        public @Nullable Liquid last;

        /** Liquid units per second of all liquids. */
        public float rate(){
            float sum = 0f;
            for(int i = 0; i < passed.columns; i++) sum += passed.sum(i, clock);
            return sum / seconds();
        }

        public float rate(Liquid liquid){
            return liquid.id >= passed.columns ? 0f : passed.sum(liquid.id, clock) / seconds();
        }

        float seconds(){
            return Math.max((float)Math.min(clock, passed.span(clock)), slotTicks) / 60f;
        }

        @Override
        public boolean acceptLiquid(Building source, Liquid liquid){
            if(source == null || source.team != team || relativeTo(source) != Mathf.mod(rotation + 2, 4)) return false;
            if(liquids.currentAmount() > 0.2f && liquids.current() != liquid) return false;
            return liquids.get(liquid) < liquidCapacity;
        }

        @Override
        public void updateTile(){
            clock += Time.delta;
            Liquid liquid = liquids.current();
            if(liquids.currentAmount() <= 0.0001f) return;
            Building front = front();
            if(front == null || front.team != team) return;
            float moved = moveLiquid(front, liquid);
            if(moved > 0f){
                passed.add(liquid.id, moved, clock);
                last = liquid;
            }
        }

        @Override
        public void draw(){
            super.draw();
            if(last != null && rate() > 0f){
                Draw.color(last.color);
                Fill.circle(x, y, 1.4f);
                Draw.color();
            }
        }

        //logic: "sensor r analyzer1 @water" = water per second, "@totalLiquids" = all liquids per second

        @Override
        public double sense(Content content){
            return content instanceof Liquid liquid ? rate(liquid) : 0d;
        }

        @Override
        public double sense(LAccess sensor){
            if(sensor == LAccess.totalLiquids) return rate();
            return super.sense(sensor);
        }
    }
}
