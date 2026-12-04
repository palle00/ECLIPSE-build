package eclipse.content.logistics.catalystbank;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.machines.*;
import eclipse.content.machines.RecipeCrafter.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.storage.*;

import static mindustry.Vars.*;

/**
 * Catalyst storage for a district of machines: it keeps every adjacent universal machine stocked with the catalyst and
 * filter of its recipe, and takes their spent catalyst out. An unloader on the bank feeds the spent catalyst to
 * regeneration, so one unloader serves the whole district.
 */
public class CatalystBank extends StorageBlock{
    /** How many of its catalyst and filter an adjacent machine is kept stocked with. */
    public int stock = 2;
    /** Ticks between rounds of the adjacent machines. */
    public float interval = 20f;
    /** Every catalyst, filter and spent catalyst a universal machine uses: all the bank takes (filled in init). */
    public final ObjectSet<Item> accepted = new ObjectSet<>();
    public Color glowColor = Color.valueOf("84f491");
    public TextureRegion glowRegion;

    public CatalystBank(String name){
        super(name);
        coreMerge = false;
        update = true;
    }

    @Override
    public void init(){
        super.init();
        for(Block b : content.blocks()){
            if(!(b instanceof RecipeCrafter rc)) continue;
            for(Recipe r : rc.recipes){
                if(r.catalyst != null) accepted.add(r.catalyst);
                if(r.filter != null) accepted.add(r.filter);
                if(r.spentCatalyst != null) accepted.add(r.spentCatalyst);
            }
        }
    }

    @Override
    public void load(){
        super.load();
        glowRegion = Core.atlas.find(name + "-glow");
    }

    public class BankBuild extends StorageBuild{
        float timer, sinceMoved = 999f, warmup;

        @Override
        public boolean acceptItem(Building source, Item item){
            return accepted.contains(item) && items.get(item) < getMaximumAccepted(item);
        }

        @Override
        public void updateTile(){
            sinceMoved += delta();
            warmup = Mathf.approachDelta(warmup, sinceMoved < 60f ? 1f : 0f, 0.02f);
            if((timer += delta()) < interval) return;
            timer = 0f;
            for(Building b : proximity){
                if(b instanceof RecipeBuild r && r.team == team) serve(r);
            }
        }

        /** Takes a machine's spent catalyst out (unless its recipe runs on it), then tops up its catalyst and filter. */
        void serve(RecipeBuild r){
            Recipe recipe = r.recipe != null ? r.recipe : r.fixed;
            for(Item spent : ((RecipeCrafter)r.block).spentItems){
                int n = Math.min(r.items.get(spent), getMaximumAccepted(spent) - items.get(spent));
                if(n <= 0 || recipe != null && recipe.uses(spent)) continue;
                r.items.remove(spent, n);
                items.add(spent, n);
                sinceMoved = 0f;
            }
            if(recipe == null) return;
            give(r, recipe.catalyst);
            give(r, recipe.filter);
        }

        void give(RecipeBuild r, @Nullable Item item){
            if(item == null) return;
            while(items.has(item) && r.items.get(item) < stock && r.acceptItem(this, item)){
                r.handleItem(this, item);
                items.remove(item, 1);
                sinceMoved = 0f;
            }
        }

        @Override
        public void draw(){
            super.draw();
            if(warmup < 0.01f || !glowRegion.found()) return;
            Draw.z(Layer.blockAdditive);
            Draw.blend(Blending.additive);
            Draw.color(glowColor, warmup * (0.7f + Mathf.absin(8f, 0.3f)));
            Draw.rect(glowRegion, x, y);
            Draw.blend();
            Draw.reset();
        }
    }
}
