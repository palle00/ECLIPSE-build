package eclipse.ui;

import arc.*;
import arc.func.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.scene.*;
import arc.scene.ui.layout.*;
import arc.util.*;
import eclipse.systems.*;
import mindustry.ui.*;

import static eclipse.ui.EclipseStyles.*;
import static eclipse.ui.Numbers.*;

/** The production panel's small drawings: fill bars, net bars and line graphs. */
class ProductionGraphs{
    /** What the two lines of a {@link LineGraph} are: made and used. */
    static void legend(Table g){
        g.table(legend -> {
            legend.right();
            legend.image().color(madeColor).size(10f).padRight(4f);
            legend.add(Core.bundle.get("eclipse-production.col.made")).padRight(14f);
            legend.image().color(usedColor).size(10f).padRight(4f);
            legend.add(Core.bundle.get("eclipse-production.col.used"));
        }).growX().row();
    }

    /** A thin horizontal bar, filled to a fraction. */
    static class Bar extends Element{
        final float value;
        final Color fill;

        Bar(float value, Color fill){
            this.value = value;
            this.fill = fill;
        }

        @Override
        public void draw(){
            Draw.color(barTrack, parentAlpha);
            Fill.crect(x, y, width, height);
            Draw.color(fill, parentAlpha);
            Fill.crect(x, y, width * value, height);
            Draw.reset();
        }
    }

    /** A thin bar along the bottom edge of the Net cell (under the number): the deficit share in red, or the surplus share in green. */
    static class NetBar extends Element{
        final float made, used;

        NetBar(float made, float used){
            this.made = made;
            this.used = used;
        }

        @Override
        public void draw(){
            float h = Scl.scl(3f), w = width - Scl.scl(10f), y0 = y + Scl.scl(2f);
            if(made <= 0.005f && used <= 0.005f) return;
            float frac;
            if(used > made){
                frac = (used - made) / used;
                Draw.color(bad, parentAlpha);
            }else{
                frac = made <= 0f ? 0f : (made - used) / made;
                Draw.color(good, parentAlpha);
            }
            Fill.crect(x, y0, w * frac, h);
            Draw.reset();
        }
    }

    /** Made and used over the last minute, with a 0..max scale on the left and a soft fill under each line. */
    static class LineGraph extends Element{
        final Prov<float[]> a, b;

        LineGraph(Prov<float[]> a, Prov<float[]> b){
            this.a = a;
            this.b = b;
        }

        @Override
        public void draw(){
            float[] da = a.get(), db = b.get();
            float max = 0f;
            for(float v : da) max = Math.max(max, v);
            for(float v : db) max = Math.max(max, v);
            max = niceMax(max);
            float left = Scl.scl(44f), bottom = Scl.scl(8f), top = Scl.scl(8f);
            float px = x + left, pw = width - left - Scl.scl(6f), py = y + bottom, ph = height - bottom - top;
            for(int i = 0; i <= 4; i++){
                float yy = py + ph * i / 4f;
                Draw.color(graphGrid, parentAlpha);
                Lines.stroke(Scl.scl(1f));
                Lines.line(px, yy, px + pw, yy);
                EclipseFonts.get(EclipseFonts.Kind.outline, 0.8f).draw(shortNumber(max * i / 4f), px - Scl.scl(6f), yy + Scl.scl(6f), subtle, 1f, true, Align.right);
            }
            series(da, madeColor, px, py, pw, ph, max);
            series(db, usedColor, px, py, pw, ph, max);
            Draw.reset();
        }

        void series(float[] d, Color c, float px, float py, float pw, float ph, float max){
            if(d.length < 2) return;
            float step = pw / (ProductionStats.historySize - 1);
            float x0 = px + pw - step * (d.length - 1);
            Draw.color(c, 0.12f * parentAlpha);
            for(int i = 1; i < d.length; i++){
                float xa = x0 + step * (i - 1), xb = x0 + step * i, ya = py + ph * d[i - 1] / max, yb = py + ph * d[i] / max;
                Fill.quad(xa, py, xa, ya, xb, yb, xb, py);
            }
            Draw.color(c, parentAlpha);
            Lines.stroke(Scl.scl(2f));
            for(int i = 1; i < d.length; i++){
                Lines.line(x0 + step * (i - 1), py + ph * d[i - 1] / max, x0 + step * i, py + ph * d[i] / max);
            }
        }

        static final float[] niceSteps = {1f, 2f, 2.5f, 5f, 10f};

        static float niceMax(float v){
            if(v <= 0.0001f) return 1f;
            float mag = (float)Math.pow(10, Math.floor(Math.log10(v)));
            for(float m : niceSteps) if(v <= m * mag) return m * mag;
            return 10f * mag;
        }
    }
}
