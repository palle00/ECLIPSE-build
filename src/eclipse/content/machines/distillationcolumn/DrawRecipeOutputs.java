package eclipse.content.machines.distillationcolumn;

import arc.*;
import arc.util.*;
import arc.graphics.g2d.*;
import arc.struct.*;
import eclipse.content.machines.*;
import eclipse.content.machines.RecipeCrafter.*;
import mindustry.entities.units.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

/**
 * Vanilla's DrawLiquidOutputs for a universal machine: the pipe couplings ("-<liquid>-output1/2") of the running recipe's
 * fixed-side liquid outputs. A recipe output without coupling sprites is simply not drawn.
 */
public class DrawRecipeOutputs extends DrawBlock{
    final ObjectMap<Liquid, TextureRegion[]> regions = new ObjectMap<>();

    @Override
    public void load(Block block){
        for(Recipe r : ((RecipeCrafter)block).recipes){
            for(LiquidStack s : r.liquidOutputs){
                if(regions.containsKey(s.liquid)) continue;
                TextureRegion one = Core.atlas.find(block.name + "-" + s.liquid.name + "-output1", (TextureRegion)null);
                TextureRegion two = Core.atlas.find(block.name + "-" + s.liquid.name + "-output2", (TextureRegion)null);
                if(one != null && two != null) regions.put(s.liquid, new TextureRegion[]{one, two});
            }
        }
    }

    @Override
    public void draw(Building build){
        Recipe r = ((RecipeBuild)build).recipe;
        if(r != null) draw(r, build.x, build.y, build.rotation);
    }

    @Override
    public void drawPlan(Block block, BuildPlan plan, Eachable<BuildPlan> list){
        RecipeCrafter rc = (RecipeCrafter)block;
        Recipe r = rc.recipeOf(plan.config);
        draw(r != null ? r : rc.recipes.first(), plan.drawx(), plan.drawy(), plan.rotation);
    }

    void draw(Recipe r, float x, float y, int rotation){
        for(int i = 0; i < r.liquidOutputs.length; i++){
            int side = r.sideOf(i);
            TextureRegion[] pair = regions.get(r.liquidOutputs[i].liquid);
            if(side < 0 || pair == null) continue;
            int realRot = (side + rotation) % 4;
            Draw.rect(pair[realRot > 1 ? 1 : 0], x, y, realRot * 90);
        }
    }
}
