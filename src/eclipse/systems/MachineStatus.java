package eclipse.systems;

import arc.*;
import arc.graphics.*;
import arc.util.*;
import eclipse.*;
import eclipse.content.machines.*;
import eclipse.content.machines.RecipeCrafter.*;
import eclipse.ui.*;
import mindustry.ctype.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.blocks.production.GenericCrafter.*;
import mindustry.world.blocks.production.HeatCrafter.*;
import mindustry.world.consumers.*;

import static eclipse.ui.EclipseStyles.*;
import static mindustry.Vars.*;

/**
 * Why an ECLIPSE machine is not working, in words: a status bar on every ECLIPSE crafter, e.g. "Stopped: Acidic Waste has
 * nowhere to go" or "No heat (needs 10)". Vanilla only shows a coloured dot, which is not enough for chemistry that can
 * stall on a full waste output, missing heat, a missing catalyst or pressure.
 */
public class MachineStatus{
    public enum Kind{working, disabled, outputFull, noPower, missing, noCatalyst, noHeat, pressurizing, lowHeat, noRecipe, autoWaiting, underpowered, heatShort,
        /** Working, but a toxic byproduct is vented because nothing takes it. */
        venting,
        /** No recipe: the saved one moved to another machine ({@link Status#block}). */
        moved,
        /** The recipe waits until the team has made it by its separate line ({@link Status#content}: what names it). */
        unlearned}

    public static class Status{
        public Kind kind = Kind.working;
        public @Nullable UnlockableContent content;
        /** Heat required (noHeat), or a fraction 0-1 (lowHeat speed, pressurizing progress, underpowered grid satisfaction). */
        public float value;
        /** Power per second needed (underpowered). */
        public float need;
        /** The machine a recipe moved to (moved). */
        public @Nullable Block block;
        /** Crafts' worth of filter left while working (0: no filter in use). */
        public int filterLeft;
        /** What is poisoning the running recipe's catalyst, or null. */
        public @Nullable UnlockableContent poisonedBy;

        /** A copy of another status (the wiki keeps why a machine stopped after the machine moves on). */
        public Status copy(Status o){
            kind = o.kind;
            content = o.content;
            value = o.value;
            need = o.need;
            block = o.block;
            filterLeft = o.filterLeft;
            poisonedBy = o.poisonedBy;
            return this;
        }

        Status set(Kind kind, @Nullable UnlockableContent content, float value){
            this.kind = kind;
            this.content = content;
            this.value = value;
            return this;
        }

        public boolean problem(){
            return kind != Kind.working && kind != Kind.lowHeat && kind != Kind.pressurizing && kind != Kind.venting;
        }

        public String text(){
            String name = content == null ? "" : content.localizedName;
            return switch(kind){
                case working -> Core.bundle.get("eclipse-status.working")
                    + (filterLeft > 0 ? " · " + Core.bundle.format("eclipse-status.filter", filterLeft) : "")
                    + (poisonedBy != null ? " · " + Core.bundle.format("eclipse-status.poisoned", poisonedBy.localizedName) : "");
                case disabled -> Core.bundle.get("eclipse-status.disabled");
                case outputFull -> Core.bundle.format("eclipse-status.output-full", name);
                case noPower -> Core.bundle.get("eclipse-status.no-power");
                case missing -> content == null ? Core.bundle.get("eclipse-status.missing-fuel") : Core.bundle.format("eclipse-status.missing", name);
                case noCatalyst -> Core.bundle.format("eclipse-status.no-catalyst", name);
                case noHeat -> Core.bundle.format("eclipse-status.no-heat", Strings.autoFixed(value, 1));
                case pressurizing -> Core.bundle.format("eclipse-status.pressurizing", Math.round(value * 100));
                case lowHeat -> Core.bundle.format("eclipse-status.low-heat", Math.round(value * 100));
                case noRecipe -> Core.bundle.get("eclipse-status.no-recipe");
                case autoWaiting -> Core.bundle.get("eclipse-status.auto-waiting");
                case heatShort -> Core.bundle.format("eclipse-status.heat-short", Strings.autoFixed(value, 1), Strings.autoFixed(need, 1));
                case underpowered -> Core.bundle.format("eclipse-status.underpowered", Strings.autoFixed(need, 1), (int)(value * 100));
                case venting -> Core.bundle.format("eclipse-status.venting", name);
                case moved -> Core.bundle.format("eclipse-status.moved", block == null ? "" : block.localizedName);
                case unlearned -> Core.bundle.format("eclipse-status.unlearned", name);
            };
        }

        public Color color(){
            return kind == Kind.working ? Pal.heal : problem() ? Pal.remove : accent;
        }
    }

    /** What is holding a machine back, checked in the order a player should fix it. */
    public static Status of(Building b){
        return of(b, new Status());
    }

    /** {@link #of(Building)} written into the caller's status, for callers that ask every frame or tick. */
    public static Status of(Building b, Status s){
        s.set(Kind.working, null, 0f);
        s.need = 0f;
        s.block = null;
        s.filterLeft = 0;
        s.poisonedBy = null;
        if(!b.enabled) return s.set(Kind.disabled, null, 0f);
        if(outputBlocked(b, s) != null) return s;

        for(Consume c : b.block.consumers){
            if(c.optional) continue;
            //a stopped machine reports its liquids as unusable (they scale with its own speed): check what is actually there
            if(c instanceof ConsumeLiquidsDynamic cd ? !Structs.contains(cd.liquids.get(b), st -> b.liquids.get(st.liquid) < st.amount) : c.efficiency(b) > 0.0001f) continue;
            if(c instanceof ConsumePower) return s.set(Kind.noPower, null, 0f);
            return s.set(Kind.missing, missingOf(b, c), 0f);
        }
        return processShort(b, s);
    }

    /** No recipe chosen, or an output with nowhere to go: the status, or null if the machine can get rid of its products. */
    static @Nullable Status outputBlocked(Building b, Status s){
        //universal machines: a recipe must be chosen, and only its own outputs can block it
        if(b instanceof RecipeBuild r){
            if(r.recipe == null && r.movedTo != null){
                s.block = r.movedTo;
                return s.set(Kind.moved, null, 0f);
            }
            if(r.recipe == null) return s.set(r.auto() ? Kind.autoWaiting : Kind.noRecipe, null, 0f);
            if(r.unlearned()) return s.set(Kind.unlearned, r.recipe.output(), 0f);
            for(ItemStack out : r.recipe.outputs) if(b.items.get(out.item) + out.amount > b.block.itemCapacity) return s.set(Kind.outputFull, out.item, 0f);
            for(LiquidStack out : r.recipe.liquidOutputs){
                if(!r.recipe.vents(out.liquid) && b.liquids.get(out.liquid) >= b.block.liquidCapacity - 0.001f) return s.set(Kind.outputFull, out.liquid, 0f);
            }
        }

        if(b.block instanceof GenericCrafter g && b instanceof GenericCrafterBuild && !(b instanceof RecipeBuild)){
            if(g.outputItems != null){
                for(ItemStack out : g.outputItems) if(b.items.get(out.item) + out.amount > g.itemCapacity) return s.set(Kind.outputFull, out.item, 0f);
            }
            if(g.outputLiquids != null && !g.ignoreLiquidFullness){
                LiquidStack full = null;
                boolean allFull = true;
                for(LiquidStack out : g.outputLiquids){
                    if(b.liquids.get(out.liquid) >= g.liquidCapacity - 0.001f){
                        if(full == null) full = out;
                    }else{
                        allFull = false;
                    }
                }
                //a crafter that dumps extra liquid only stops when every output is full
                if(full != null && (!g.dumpExtraLiquid || allFull)) return s.set(Kind.outputFull, full.liquid, 0f);
            }
        }
        return null;
    }

    /** Inputs all there, but the process itself is short of catalyst, pressure, heat or full power; the status as it is otherwise. */
    static Status processShort(Building b, Status s){
        if(b instanceof Chemistry.Build c){
            if(c.catalystMissing()) return s.set(Kind.noCatalyst, c.catalyst(), 0f);
            if(c.pressure() < c.pressureNeeded()) return s.set(Kind.pressurizing, null, c.pressure() / c.pressureNeeded());
        }

        //heat-scaled recipes slow down with too little heat instead of stopping, as vanilla heat crafters do
        if(b instanceof RecipeBuild r && r.recipe != null && r.recipe.heatScales && r.heat < r.heatNeeded()){
            if(r.heat <= 0.001f) return s.set(Kind.noHeat, null, r.heatNeeded());
            return s.set(Kind.lowHeat, null, r.heat / r.heatNeeded());
        }

        if(b instanceof RecipeBuild r && r.heatShort()){
            if(r.heat <= 0.001f) return s.set(Kind.noHeat, null, r.heatNeeded());
            s.need = r.heatNeeded();
            return s.set(Kind.heatShort, null, r.heat);
        }

        //tier recipes stop below full power instead of slowing down
        if(b instanceof RecipeBuild r && r.underpowered()){
            s.need = r.powerNeeded() * 60f;
            return s.set(Kind.underpowered, null, r.power.status);
        }

        if(b instanceof HeatCrafterBuild h){
            float need = h.heatRequirement();
            if(need > 0f && h.heat <= 0.001f) return s.set(Kind.noHeat, null, need);
            if(need > 0f && h.heat < need) return s.set(Kind.lowHeat, null, h.heat / need);
        }

        if(b instanceof RecipeBuild r){
            if(r.leaking != null) return s.set(Kind.venting, r.leaking, 0f);
            if(r.filtered()) s.filterLeft = Math.max(b.items.get(r.recipe.filter) * r.recipe.craftsPerFilter - r.filterUses, 0);
            s.poisonedBy = r.recipe.poisonedBy;
        }
        return s;
    }

    /** The input a consumer is waiting for (null for "any fuel"). */
    static @Nullable UnlockableContent missingOf(Building b, Consume c){
        if(c instanceof ConsumeItems ci){
            for(ItemStack st : ci.items) if(b.items.get(st.item) < st.amount) return st.item;
        }
        if(c instanceof ConsumeItemDynamic cd){
            for(ItemStack st : cd.items.get(b)) if(b.items.get(st.item) < st.amount) return st.item;
        }
        if(c instanceof ConsumeLiquidsDynamic cd){
            for(LiquidStack st : cd.liquids.get(b)) if(b.liquids.get(st.liquid) < st.amount) return st.liquid;
        }
        if(c instanceof ConsumeLiquid cl) return cl.liquid;
        if(c instanceof ConsumeLiquids cls){
            for(LiquidStack st : cls.liquids) if(b.liquids.get(st.liquid) < st.amount) return st.liquid;
            return cls.liquids.length > 0 ? cls.liquids[0].liquid : null;
        }
        return null;
    }

    public static final String bar = "eclipse-status";
    static boolean barsShown;

    /** A status bar on every ECLIPSE crafter, unless the Machine status line setting is off. Call on ClientLoadEvent. */
    public static void install(){
        Events.on(ClientLoadEvent.class, e -> showBars(EclipseSettings.machineStatus.on()));
    }

    /** Adds the status bar to every ECLIPSE crafter, or takes it away again (the Machine status line setting). */
    public static void showBars(boolean show){
        if(show == barsShown) return;
        barsShown = show;
        for(Block block : content.blocks()){
            if(!(block instanceof GenericCrafter) || !EclipseMod.owns(block)) continue;
            if(!show){
                block.removeBar(bar);
                continue;
            }
            block.addBar(bar, (GenericCrafterBuild b) -> {
                Status s = of(b, new Status());
                return new Bar(() -> of(b, s).text(), s::color, () -> 1f);
            });
        }
    }
}
