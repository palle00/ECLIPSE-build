package eclipse.content.augments;

import arc.*;
import arc.func.*;
import arc.math.*;
import arc.struct.*;
import eclipse.content.augments.AugmentationCoupler.*;
import mindustry.entities.*;
import mindustry.entities.bullet.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.blocks.defense.turrets.Turret.*;

import static mindustry.Vars.*;

/**
 * Central augmentation controller. Tracks which couplers serve which machine and combines all their modules into
 * one {@link Effects} per machine, so bonuses are calculated once instead of being stacked independently per coupler.
 * <p>
 * Stacking rules: the strongest module of a kind counts fully, each further one half as much as the previous
 * (diminishing returns), up to a cap. Speed penalties add up without diminishing. Within an exclusive group only one
 * module family may be active per machine (the first attached wins); unique and legendary modules work once per
 * machine. Blocked modules are reported as conflicting.
 * <p>
 * Links change only on events (target selected, coupler or machine removed, world loaded); there is no map scan.
 * Military bullet effects are applied in one pass over new bullets per tick, only while armed turrets exist.
 */
public class Augmentation{
    public static final float diminishing = 0.5f;

    static final ObjectMap<Building, Seq<CouplerBuild>> links = new ObjectMap<>();
    static final ObjectMap<Building, Effects> effects = new ObjectMap<>();
    /** Turrets whose bullets need adjusting. */
    static final ObjectSet<Building> armed = new ObjectSet<>();
    /** Ids of augmented turrets' bullets already adjusted (a pooled bullet gets a new id for every life). */
    static IntSet adjusted = new IntSet(), alive = new IntSet();
    /** Bullets adjusted per turret (building id); for diagnostics and tests. */
    public static final IntIntMap adjustedBullets = new IntIntMap();

    /** Combined effect of every active module on one machine. */
    public static class Effects{
        /** Net speed change (bonuses minus penalties), e.g. 0.15 = +15%, -0.2 = -20%. */
        public float speed, powerReduction, yield, inputSaving, recycle;
        public float thermal, pressure, catalystLife, liquidYield, wasteRecovery;
        public float thermalRecovery;
        public float damage, accuracy, projectileSpeed, cooling;
        public boolean analyzer, cryoFree;
        /** Modules that are attached but blocked (exclusive group or unique). */
        public final ObjectSet<AugmentModule> conflicting = new ObjectSet<>();

        public boolean military(){
            return damage > 0f || accuracy > 0f || projectileSpeed > 0f;
        }
    }

    static final Effects none = new Effects();

    public static void init(){
        //buildings from the previous world are gone; couplers re-link themselves from their saved target
        Events.on(WorldLoadEvent.class, e -> {
            links.clear();
            effects.clear();
            armed.clear();
            adjusted.clear();
            adjustedBullets.clear();
        });
        Events.run(Trigger.update, Augmentation::updateBullets);
        //lasers and point-blank shots hit before updateBullets sees them: add their damage bonus on the hit itself
        Events.on(UnitDamageEvent.class, e -> {
            float extra = instantBonus(e.bullet);
            if(extra <= 0f || e.unit.dead) return;
            //armor counts once, as if the boosted shot had hit (same armor rules as the bullet's own hit)
            if(!e.bullet.type.pierceArmor){
                float base = e.bullet.damage, armor = (e.unit.armorOverride >= 0f ? e.unit.armorOverride : e.unit.armor) * e.bullet.type.armorMultiplier;
                extra = Damage.applyArmor(base + extra, armor) - Damage.applyArmor(base, armor);
            }
            e.unit.damagePierce(extra);
        });
        Events.on(BuildDamageEvent.class, e -> {
            float extra = instantBonus(e.source);
            if(extra <= 0f || e.build.dead) return;
            float mult = e.source.type.buildingDamageMultiplier, base = e.source.damage * mult;
            extra *= mult;
            if(!e.source.type.pierceArmor) extra = Damage.applyArmor(base + extra, e.build.block.armor) - Damage.applyArmor(base, e.build.block.armor);
            e.build.damage(extra);
        });
    }

    /** Extra damage for a hit by an augmented turret's shot that has not been adjusted yet (lasers deal all their damage when fired). */
    static float instantBonus(Bullet b){
        if(armed.isEmpty() || b == null || !(b.owner instanceof TurretBuild t) || !armed.contains(t) || adjusted.contains(b.id) || !firedBy(t, b.type)) return 0f;
        return b.damage * effects(t).damage;
    }

    public static void link(CouplerBuild coupler, Building target){
        Seq<CouplerBuild> list = links.get(target, Seq::new);
        if(!list.contains(coupler)) list.add(coupler);
    }

    public static void unlink(CouplerBuild coupler, Building target){
        Seq<CouplerBuild> list = links.get(target);
        if(list == null) return;
        list.remove(coupler);
        if(list.isEmpty()){
            links.remove(target);
            effects.remove(target);
            armed.remove(target);
        }
    }

    public static Seq<CouplerBuild> couplers(Building target){
        Seq<CouplerBuild> list = links.get(target);
        return list == null ? Seq.with() : list;
    }

    /** The coupler that applies the combined effects for this machine (the first linked one). */
    public static boolean isLead(CouplerBuild coupler, Building target){
        Seq<CouplerBuild> list = links.get(target);
        return list != null && list.first() == coupler;
    }

    /** Last calculated effects for a machine (recalculated by its lead coupler every update). */
    public static Effects effects(Building target){
        return effects.get(target, none);
    }

    /** What modules add up on a machine, each combined separately: the module stat it reads, and the most it can reach. */
    enum Bonus{
        speed(m -> m.speedBonus, 1.5f),
        power(m -> m.powerReduction, 0.5f),
        yield(m -> m.yieldBonus, 0.5f),
        saving(m -> m.inputSaving, 0.5f),
        recycle(m -> m.recycleFraction, 0.3f),
        thermal(m -> m.thermalSupply, 0.75f),
        pressure(m -> m.pressureBoost, 2f),
        catalyst(m -> m.catalystLife, 2f),
        liquid(m -> m.liquidYield, 0.5f),
        waste(m -> m.wasteRecovery, 0.6f),
        recovery(m -> m.thermalRecovery, 0.5f),
        damage(m -> m.damageBonus, 0.6f),
        accuracy(m -> m.accuracy, 1f),
        projectile(m -> m.projectileSpeed, 1f),
        cooling(m -> m.coolingBonus, 3f);

        static final Bonus[] all = values();
        final Floatf<AugmentModule> stat;
        final float cap;

        Bonus(Floatf<AugmentModule> stat, float cap){
            this.stat = stat;
            this.cap = cap;
        }
    }

    /** Per bonus, the values of the modules being combined. */
    static final FloatSeq[] values = new FloatSeq[Bonus.all.length];
    static final ObjectMap<String, String> groupOwner = new ObjectMap<>();
    static final ObjectSet<String> uniqueSeen = new ObjectSet<>();

    static{
        for(int i = 0; i < values.length; i++) values[i] = new FloatSeq();
    }

    static void add(Bonus bonus, float value){
        if(value > 0f) values[bonus.ordinal()].add(value);
    }

    /** Recalculates the combined effects for a machine. Called by its lead coupler. */
    public static Effects recalculate(Building target){
        Effects e = effects.get(target, Effects::new);
        e.conflicting.clear();
        for(FloatSeq s : values) s.clear();
        groupOwner.clear();
        uniqueSeen.clear();
        float penalty = 0f;
        //a legendary lifts the cap of its own stat to its own value, so it can beat the best ordinary module
        float legendaryPower = 0f, legendaryYield = 0f;
        boolean analyzer = false, cryoFree = false;

        for(CouplerBuild c : couplers(target)){
            boolean overcharged = c.overchargeActive();
            for(AugmentModule m : c.workingModules()){
                if(m.unique || m.legendary){
                    if(!uniqueSeen.add(m.family)){
                        e.conflicting.add(m);
                        continue;
                    }
                }
                if(m.exclusiveGroup != null){
                    String owner = groupOwner.get(m.exclusiveGroup);
                    if(owner == null){
                        groupOwner.put(m.exclusiveGroup, m.family);
                    }else if(!owner.equals(m.family)){
                        e.conflicting.add(m);
                        continue;
                    }
                }
                for(Bonus b : Bonus.all) add(b, b.stat.get(m));
                if(overcharged) add(Bonus.speed, m.overchargeBonus);
                penalty += m.speedPenalty;
                analyzer |= m.analyzer;
                cryoFree |= m.cryoFree;
                if(m.legendary){
                    legendaryPower = Math.max(legendaryPower, m.powerReduction);
                    legendaryYield = Math.max(legendaryYield, m.yieldBonus);
                }
            }
        }

        e.speed = combine(Bonus.speed) - penalty;
        e.powerReduction = combine(Bonus.power, Math.max(Bonus.power.cap, legendaryPower));
        e.yield = combine(Bonus.yield, Math.max(Bonus.yield.cap, legendaryYield));
        e.inputSaving = combine(Bonus.saving);
        e.recycle = combine(Bonus.recycle);
        e.thermal = combine(Bonus.thermal);
        e.pressure = combine(Bonus.pressure);
        e.catalystLife = combine(Bonus.catalyst);
        e.liquidYield = combine(Bonus.liquid);
        e.wasteRecovery = combine(Bonus.waste);
        e.thermalRecovery = combine(Bonus.recovery);
        e.damage = combine(Bonus.damage);
        e.accuracy = combine(Bonus.accuracy);
        e.projectileSpeed = combine(Bonus.projectile);
        e.cooling = combine(Bonus.cooling);
        e.analyzer = analyzer;
        e.cryoFree = cryoFree;

        if(e.military()){
            armed.add(target);
        }else{
            armed.remove(target);
        }
        return e;
    }

    static float combine(Bonus bonus){
        return combine(bonus, bonus.cap);
    }

    static float combine(Bonus bonus, float cap){
        FloatSeq seq = values[bonus.ordinal()];
        if(seq.isEmpty()) return 0f;
        seq.sort();
        float total = 0f, weight = 1f;
        for(int i = seq.size - 1; i >= 0; i--){
            total += seq.get(i) * weight;
            weight *= diminishing;
        }
        return Math.min(total, cap);
    }

    /**
     * Applies damage / accuracy / projectile speed to each bullet once, right after an augmented turret fires it.
     * Only the turret's own shots are adjusted: fragments, split bullets and mines they release keep their spread and timing.
     * Accuracy and projectile speed only apply to moving projectiles; beams and lasers have nothing to speed up or aim.
     */
    static void updateBullets(){
        if(armed.isEmpty() || !state.isPlaying()) return;

        Groups.bullet.each(b -> {
            if(!(b.owner instanceof TurretBuild t) || !armed.contains(t) || !firedBy(t, b.type)) return;
            alive.add(b.id);
            if(!adjusted.add(b.id)) return;
            adjustedBullets.increment(t.id);
            Effects e = effects(t);
            if(e.damage > 0f) b.damage *= 1f + e.damage;
            if(b.type.speed <= 0.01f) return;
            if(e.accuracy > 0f){
                float angle = b.vel.angle();
                b.vel.setAngle(Angles.moveToward(angle, t.rotation, Angles.angleDist(angle, t.rotation) * e.accuracy));
            }
            if(e.projectileSpeed > 0f){
                b.vel.scl(1f + e.projectileSpeed);
                b.lifetime /= 1f + e.projectileSpeed;
            }
        });

        IntSet swap = adjusted;
        adjusted = alive;
        alive = swap;
        alive.clear();
    }

    /** Whether a bullet type is one of the turret's own shots (an ammo type or its fixed shot), not a fragment or mine. */
    static boolean firedBy(TurretBuild t, BulletType type){
        if(t.block instanceof ItemTurret it) return it.ammoTypes.containsValue(type, true);
        if(t.block instanceof LiquidTurret lt) return lt.ammoTypes.containsValue(type, true);
        if(t.block instanceof PowerTurret pt) return pt.shootType == type;
        if(t.block instanceof ContinuousTurret ct) return ct.shootType == type;
        return t.peekAmmo() == type;
    }
}
