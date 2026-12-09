package eclipse.content.machines;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.struct.*;
import arc.util.*;
import eclipse.*;
import eclipse.defs.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static mindustry.Vars.*;

/**
 * Production animation for every ECLIPSE crafter, active only while the block is producing:
 * its "-glow" layer pulses in the colour of what it makes, its "-rotator" layer (agitators, fans, gears,
 * centrifuges, crushers), where the sprite generator drew one, turns around the block centre, and its "-press" layer
 * (press plates, mould clamps) presses down at the end of every production cycle.
 * Crafters that already had a glow keep their own colour; heat-output blocks keep "-glow" for their heat port.
 */
public class Animations{

    public static void load(){
        for(Block b : content.blocks()){
            if(!EclipseMod.owns(b) || !(b instanceof GenericCrafter c)) continue;
            Seq<DrawBlock> parts = c.drawer instanceof DrawMulti m ? Seq.with(m.drawers) : Seq.with(c.drawer);
            int main = parts.indexOf(d -> d instanceof DrawDefault);
            DrawRotor rotor = new DrawRotor();
            if(Definitions.of(b) instanceof Machine machine && machine.rotorSpeed > 0f) rotor.speed = machine.rotorSpeed;
            parts.insert(main + 1, rotor);
            parts.insert(main + 1, new DrawPress());
            boolean hasGlow = parts.contains(d -> d instanceof DrawGlowRegion || d instanceof DrawHeatOutput);
            if(!hasGlow){
                DrawGlowRegion glow = c instanceof RecipeCrafter ? new RecipeGlow() : new DrawGlowRegion();
                glow.color = productColor(c);
                glow.alpha = 0.75f;
                parts.add(glow);
            }
            c.drawer = new DrawMulti(parts.toArray(DrawBlock.class));
        }
    }

    static Color productColor(GenericCrafter c){
        if(c.outputItem != null) return c.outputItem.item.color;
        if(c.outputItems != null && c.outputItems.length > 0) return c.outputItems[0].item.color;
        if(c.outputLiquid != null) return c.outputLiquid.liquid.color;
        if(c.outputLiquids != null && c.outputLiquids.length > 0) return c.outputLiquids[0].liquid.color;
        return Pal.accent;
    }

    /**
     * A RecipeCrafter's glow, in the colour of what its current recipe makes: such a block has no single output, so
     * {@link #productColor} would give every recipe the same accent colour.
     */
    static class RecipeGlow extends DrawGlowRegion{
        Color base;

        @Override
        public void draw(Building build){
            //color points at an item's own Color, so swap the reference and never set() it
            if(base == null) base = color;
            Color c = recipeColor(build);
            color = c == null ? base : c;
            super.draw(build);
        }
    }

    /** The colour of what a RecipeCrafter's current recipe makes, or null when none is selected. */
    static Color recipeColor(Building build){
        Recipe r = build instanceof RecipeCrafter.RecipeBuild b ? b.recipe : null;
        return r == null ? null : r.outputs.length > 0 ? r.outputs[0].item.color
            : r.liquidOutputs.length > 0 ? r.liquidOutputs[0].liquid.color : null;
    }

    /**
     * Draws "&lt;block&gt;&lt;suffix&gt;", a white mask, in the colour of what the current recipe makes, whether or
     * not the machine is working, like the metal showing in the ore it crushes. Nothing while no recipe is selected.
     */
    public static class DrawRecipeTint extends DrawBlock{
        public String suffix;
        public TextureRegion region;

        public DrawRecipeTint(String suffix){
            this.suffix = suffix;
        }

        @Override
        public void load(Block block){
            region = Core.atlas != null && Core.atlas.has(block.name + suffix) ? Core.atlas.find(block.name + suffix) : null;
        }

        @Override
        public void draw(Building build){
            Color c = recipeColor(build);
            if(region == null || c == null) return;
            Draw.color(c);
            Draw.rect(region, build.x, build.y);
            Draw.color();
        }

        @Override
        public TextureRegion[] icons(Block block){
            return new TextureRegion[0];
        }
    }

    /**
     * Draws "&lt;block&gt;-press": a press plate seen from above. Over the last 30% of each production cycle it goes
     * down and comes back up; going down, it looks a little smaller and darker (further from the camera).
     * Does nothing for blocks that have no press sprite.
     */
    public static class DrawPress extends DrawBlock{
        public float depth = 0.07f;
        public TextureRegion region;

        @Override
        public void load(Block block){
            region = Core.atlas != null && Core.atlas.has(block.name + "-press") ? Core.atlas.find(block.name + "-press") : null;
        }

        @Override
        public void draw(Building build){
            if(region == null) return;
            float down = Mathf.slope(Mathf.curve(build.progress(), 0.7f, 1f)) * Mathf.clamp(build.warmup() * 2f);
            float scale = 1f - depth * down;
            Draw.color(Tmp.c1.set(Color.white).mul(1f - 0.18f * down));
            Draw.rect(region, build.x, build.y, region.width * region.scl() * scale, region.height * region.scl() * scale);
            Draw.color();
        }

        @Override
        public TextureRegion[] icons(Block block){
            return region == null ? new TextureRegion[0] : new TextureRegion[]{region};
        }
    }

    /**
     * A small "&lt;block&gt;&lt;suffix&gt;" part (fan, spool) spinning at x, y world units from the block centre while the
     * machine works. Left out of the build-menu icon: the main sprite carries a copy at rest.
     */
    public static DrawRegion spin(String suffix, float speed, float x, float y){
        DrawRegion d = new DrawRegion(suffix, speed, true){
            @Override
            public TextureRegion[] icons(Block block){
                return new TextureRegion[0];
            }
        };
        d.x = x;
        d.y = y;
        return d;
    }

    /**
     * Draws "&lt;block&gt;&lt;suffix&gt;", a full-size layer, moving back and forth while the machine works: it swings
     * by {@code swing} degrees about a pivot, and/or slides by {@code slideX, slideY}. Pivot and slide are in world
     * units from the block centre (y up). One back-and-forth takes {@code period} ticks of production progress.
     * With {@code oneWay} it only shows on the way from +swing/+slide to -swing/-slide, like a part an arm carries
     * in, and stays out of the build-menu icon. With {@code byCraft} it moves once from -swing/-slide to
     * +swing/+slide during each craft instead, in step with {@link DrawStages}.
     */
    public static class DrawMove extends DrawBlock{
        public String suffix;
        public float pivotX, pivotY, swing, slideX, slideY, period = 90f, phase;
        public boolean oneWay, byCraft;
        public TextureRegion region;

        public DrawMove(String suffix){
            this.suffix = suffix;
        }

        @Override
        public void load(Block block){
            region = Core.atlas != null && Core.atlas.has(block.name + suffix) ? Core.atlas.find(block.name + suffix) : null;
        }

        @Override
        public void draw(Building build){
            if(region == null) return;
            float a = build.totalProgress() * Mathf.PI2 / period + phase;
            if(oneWay && Mathf.cos(a) >= 0f) return;
            float s = byCraft ? build.progress() * 2f - 1f : Mathf.sin(a);
            float w = region.width * region.scl(), h = region.height * region.scl();
            Draw.rect(region, build.x + slideX * s, build.y + slideY * s, w, h, w / 2f + pivotX, h / 2f + pivotY, swing * s);
        }

        @Override
        public TextureRegion[] icons(Block block){
            return region == null || oneWay ? new TextureRegion[0] : new TextureRegion[]{region};
        }
    }

    /**
     * Draws full-size layers "&lt;block&gt;&lt;suffix&gt;0" to "...&lt;count - 1&gt;" one after another as a craft
     * goes on: layer k shows from progress (k + 0.5) / count until the craft ends, like parts placed on a board.
     */
    public static class DrawStages extends DrawBlock{
        public String suffix;
        public int count;
        public TextureRegion[] regions;

        public DrawStages(String suffix, int count){
            this.suffix = suffix;
            this.count = count;
        }

        @Override
        public void load(Block block){
            regions = new TextureRegion[count];
            for(int i = 0; i < count; i++) regions[i] = Core.atlas != null ? Core.atlas.find(block.name + suffix + i) : null;
        }

        @Override
        public void draw(Building build){
            float p = build.progress();
            for(int i = 0; i < count && p >= (i + 0.5f) / count; i++){
                if(regions[i] != null && regions[i].found()) Draw.rect(regions[i], build.x, build.y);
            }
        }

        @Override
        public TextureRegion[] icons(Block block){
            return new TextureRegion[0];
        }
    }

    /** Draws "<block>-rotator" spinning with production progress; does nothing for blocks that have no rotator sprite. */
    public static class DrawRotor extends DrawBlock{
        public float speed = 2.5f;
        public TextureRegion region;

        @Override
        public void load(Block block){
            region = Core.atlas != null && Core.atlas.has(block.name + "-rotator") ? Core.atlas.find(block.name + "-rotator") : null;
        }

        @Override
        public void draw(Building build){
            if(region != null) Draw.rect(region, build.x, build.y, build.totalProgress() * speed);
        }

        @Override
        public TextureRegion[] icons(Block block){
            return region == null ? new TextureRegion[0] : new TextureRegion[]{region};
        }
    }
}
