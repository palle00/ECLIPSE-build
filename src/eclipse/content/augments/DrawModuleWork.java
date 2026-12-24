package eclipse.content.augments;

import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.util.*;
import mindustry.gen.*;
import mindustry.world.*;
import mindustry.world.draw.*;

/**
 * A module machine at work: the module on its fixture, taking shape (or being eaten) as the craft goes on, under the
 * machine's "-frameN" layers. Both keep step with the craft, not the clock: modules take between 6 and 20 seconds, so a
 * craft is as many loops of the frames as fit {@link #loopTime}. Each subclass shows a module being made in its own way.
 * All positions and sizes are in sprite pixels, y down, times within a loop from 0 to 1, like in the drafts.
 */
public abstract class DrawModuleWork extends DrawFrames{
    /** Modules are drawn on a 32 x 32 canvas. */
    static final int canvas = 32;
    /** The case's left and right halves meet in this column. */
    static final int split = 16;

    /** The middle of the module on the block's sprite. */
    public float moduleX, moduleY;
    public float loopTime = 300f;
    /** How strongly a chosen module shows on the fixture before it is made. */
    public float ghost = 0.28f;

    public DrawModuleWork(int frames, float moduleX, float moduleY){
        this.frames = frames;
        this.moduleX = moduleX;
        this.moduleY = moduleY;
        sine = false;
    }

    @Override
    public void draw(Building build){
        ModuleWork work = (ModuleWork)build;
        AugmentModule module = work.module();
        float time = 0f;
        if(module != null){
            int loops = Math.max(1, Math.round(work.craftTime() / loopTime));
            float done = Mathf.clamp(build.progress()) * loops;
            int loop = Math.min((int)done, loops - 1);
            time = Math.min(done - loop, 0.9999f);
            float px = build.block.size * 16f;
            float x = build.x + (moduleX - px) / 4f, y = build.y - (moduleY - px) / 4f;
            drawModule(module.fullIcon, x, y, loop, loops, time);
            Draw.reset();
        }
        Draw.rect(regions[(int)(time * frames)], build.x, build.y);
    }

    /** Draws the module at x, y (world units), {@code time} into loop {@code loop} of {@code loops}. */
    abstract void drawModule(TextureRegion icon, float x, float y, int loop, int loops, float time);

    void drawGhost(TextureRegion icon, float x, float y){
        Draw.alpha(ghost);
        drawPart(icon, x, y, 0, 0, canvas, canvas);
        Draw.color();
    }

    /** Draws a rectangle of the icon where it sits in the whole icon. */
    static void drawPart(TextureRegion icon, float x, float y, int px, int py, int w, int h){
        if(w <= 0 || h <= 0) return;
        Tmp.tr1.set(icon, px, py, w, h);
        Draw.rect(Tmp.tr1, x + (px + w / 2f - canvas / 2f) / 4f, y - (py + h / 2f - canvas / 2f) / 4f, w / 4f, h / 4f);
    }

    /** Darkens what is drawn next: 1 leaves it as it is. (Draw.color(float) takes a packed colour, not a brightness.) */
    static void shade(float brightness){
        Draw.color(brightness, brightness, brightness);
    }

    /** 0 before {@code from}, 1 after {@code to}, eased in between. */
    static float ease(float time, float from, float to){
        return Interp.smooth.apply(Mathf.curve(time, from, to));
    }

    /** The two halves of the case slide in from the sides, dark until the module is switched on. */
    public static class Halves extends DrawModuleWork{
        public float from, to, lit, travel = 14f;

        public Halves(int frames, float moduleX, float moduleY){
            super(frames, moduleX, moduleY);
        }

        @Override
        void drawModule(TextureRegion icon, float x, float y, int loop, int loops, float time){
            drawGhost(icon, x, y);
            float in = ease(time, from, to);
            if(in <= 0f) return;
            shade(0.62f + 0.38f * ease(time, lit, lit + 0.04f));
            float off = travel * (1f - in) / 4f;
            drawPart(icon, x - off, y, 0, 0, split, canvas);
            drawPart(icon, x + off, y, split, 0, canvas - split, canvas);
        }
    }

    /** Every loop puts a layer on the left half, then on the right one: a dark shell first, the lit module last. */
    public static class Layers extends DrawModuleWork{
        public float left, right;

        public Layers(int frames, float moduleX, float moduleY){
            super(frames, moduleX, moduleY);
        }

        @Override
        void drawModule(TextureRegion icon, float x, float y, int loop, int loops, float time){
            drawGhost(icon, x, y);
            for(int side = 0; side < 2; side++){
                int layers = loop + (time >= (side == 0 ? left : right) ? 1 : 0);
                if(layers == 0) continue;
                shade(0.25f + 0.75f * layers / loops);
                drawPart(icon, x, y, side == 0 ? 0 : split, 0, side == 0 ? split : canvas - split, canvas);
            }
        }
    }

    /** The module grows out from its middle, a step at each of the {@code steps} of every loop, with a bright edge. */
    public static class Growing extends DrawModuleWork{
        public float[] steps = {};
        public float stepTime = 0.1f;
        public Color edge = Color.white;

        public Growing(int frames, float moduleX, float moduleY){
            super(frames, moduleX, moduleY);
        }

        @Override
        void drawModule(TextureRegion icon, float x, float y, int loop, int loops, float time){
            drawGhost(icon, x, y);
            float grown = loop * steps.length;
            boolean growing = false;
            for(float step : steps){
                float in = ease(time, step, step + stepTime);
                grown += in;
                growing |= in > 0f && in < 1f;
            }
            int r = Math.round(canvas / 2f * grown / (loops * steps.length));
            drawPart(icon, x, y, canvas / 2 - r, canvas / 2 - r, r * 2, r * 2);
            if(growing){
                float half = Math.min(r, 13) / 4f;
                Lines.stroke(0.4f, edge);
                Lines.rect(x - half, y - half, half * 2f, half * 2f);
            }
        }
    }

    /** Struck once per loop: the module flares up in the {@code hot} colour and cools, each time a little more itself. */
    public static class Forged extends DrawModuleWork{
        public float strike;
        public Color hot = Color.white;

        public Forged(int frames, float moduleX, float moduleY){
            super(frames, moduleX, moduleY);
        }

        @Override
        void drawModule(TextureRegion icon, float x, float y, int loop, int loops, float time){
            drawGhost(icon, x, y);
            boolean struck = time >= strike;
            int strikes = loop + (struck ? 1 : 0);
            if(strikes == 0) return;
            float since = struck ? time - strike : time - strike + 1f;
            float heat = (1f - ease(since, 0f, 0.75f)) * 0.9f + 0.55f * (1f - (float)strikes / loops);
            Draw.mixcol(hot, Math.min(heat, 1f));
            drawPart(icon, x, y, 0, 0, canvas, canvas);
            Draw.mixcol();
        }
    }

    /** A finished module rides down from its place to {@code endY} into a drum that eats all of it below {@code nip}. */
    public static class Shredded extends DrawModuleWork{
        public float start, endY, nip;

        public Shredded(int frames, float moduleX, float moduleY){
            super(frames, moduleX, moduleY);
        }

        @Override
        void drawModule(TextureRegion icon, float x, float y, int loop, int loops, float time){
            float down = (endY - moduleY) * Mathf.curve(time, start, 1f);
            int left = Mathf.clamp(Math.round(nip - (moduleY + down - canvas / 2f)), 0, canvas);
            drawPart(icon, x, y - down / 4f, 0, 0, canvas, left);
        }
    }
}
