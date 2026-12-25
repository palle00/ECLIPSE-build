package eclipse.content.turrets.orbitalweaponsplatform;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.math.geom.*;
import arc.struct.*;
import arc.util.*;
import arc.util.io.*;
import eclipse.setup.*;
import mindustry.entities.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.logic.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.meta.*;

import static mindustry.Vars.*;

/**
 * Orbital Weapons Platform. Tap it, then tap any spot within range to set a target.
 * It charges for a long time on power, then spends its strike charge (items) and calls down one strike:
 * a visible warning at the target, and after a few seconds heavy damage to enemy units and buildings in a large radius.
 * Bounded on purpose: one strike per charge, long charge time, items per strike, fixed range.
 * Propellant piped in speeds the charge up: the fastest set it holds is burned while it charges; without any it charges
 * at {@link #noPropellantSpeed}.
 */
public class OrbitalPlatform extends Block{
    public float range = 150f * tilesize, chargeTime = 60f * 120f, strikeDelay = 180f, strikeRadius = 10f * tilesize, strikeDamage = 3000f;
    public Color color = EclipsePal.heatGlow;
    static final Color chargeGlow = Color.valueOf("8ae4ff");
    /** The lamp at the top of the ring; as many light up as twelfths of the charge are done. */
    public TextureRegion dishRegion, glowRegion, lampRegion;
    /** Liquids burned together while charging and the charge speed they give, fastest first. */
    public Seq<Propellant> propellants = new Seq<>();
    public float noPropellantSpeed = 0.5f;

    /** Liquids per tick at full charge speed, and the speed. */
    public record Propellant(float speed, LiquidStack[] liquids){}

    public boolean burns(Liquid liquid){
        return propellants.contains(p -> Structs.contains(p.liquids, s -> s.liquid == liquid));
    }

    public static final Effect warning = new Effect(40f, 2000f, e -> {
        Draw.color(Color.scarlet, e.fout());
        Lines.stroke(2f);
        Lines.circle(e.x, e.y, e.rotation);
        Lines.circle(e.x, e.y, e.rotation * e.fin());
        Lines.line(e.x - e.rotation, e.y, e.x + e.rotation, e.y);
        Lines.line(e.x, e.y - e.rotation, e.x, e.y + e.rotation);
    });

    public static final Effect blast = new Effect(90f, 2000f, e -> {
        Draw.color(Color.white, EclipsePal.heatGlow, e.fin());
        Lines.stroke(10f * e.fout());
        Lines.circle(e.x, e.y, e.rotation * e.fin(Interp.pow3Out));
        Fill.circle(e.x, e.y, e.rotation * 0.5f * e.fout());
    });

    public OrbitalPlatform(String name){
        super(name);
        update = true;
        solid = true;
        configurable = true;
        hasPower = true;
        hasItems = true;
        itemCapacity = 100;
        hasLiquids = true;
        liquidCapacity = 60f;
        group = BlockGroup.turrets;
        config(Integer.class, (OrbitalBuild b, Integer v) -> b.target = v);
        //copies (schematics, copy/paste) carry the target relative to the platform
        config(Point2.class, (OrbitalBuild b, Point2 p) -> b.target = Point2.pack(b.tile.x + p.x, b.tile.y + p.y));
        configClear((OrbitalBuild b) -> b.target = -1);
    }

    @Override
    public boolean outputsItems(){
        return false;
    }

    @Override
    public void load(){
        super.load();
        dishRegion = Core.atlas.find(name + "-dish");
        glowRegion = Core.atlas.find(name + "-glow");
        lampRegion = Core.atlas.find(name + "-lamp");
    }

    @Override
    public void setStats(){
        super.setStats();
        stats.add(Stat.range, range / tilesize, StatUnit.blocks);
        stats.add(Stat.reload, chargeTime / 60f, StatUnit.seconds);
        stats.add(Stat.damage, strikeDamage);
    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid){
        super.drawPlace(x, y, rotation, valid);
        Drawf.dashCircle(x * tilesize + offset, y * tilesize + offset, range, color);
    }

    @Override
    protected TextureRegion[] icons(){
        return new TextureRegion[]{region, dishRegion};
    }

    public class OrbitalBuild extends Building implements Ranged{
        /** Packed tile position of the target, or -1. */
        public int target = -1;
        public float charge, aim = 90f, strikeTimer = -1f, strikeX, strikeY;

        /** The fastest propellant there is enough of for this tick, or null. */
        public @Nullable Propellant propellant(){
            for(Propellant p : propellants){
                if(!Structs.contains(p.liquids, s -> liquids.get(s.liquid) < Math.max(s.amount * delta(), 0.001f))) return p;
            }
            return null;
        }

        @Override
        public boolean acceptLiquid(Building source, Liquid liquid){
            return burns(liquid) && liquids.get(liquid) < liquidCapacity;
        }

        public boolean validTarget(){
            if(target < 0) return false;
            Tile t = world.tile(target);
            return t != null && within(t.worldx(), t.worldy(), range);
        }

        /** Logic radar from the platform scans its whole strike range. */
        @Override
        public float range(){
            return range;
        }

        public float chargeFraction(){
            return charge / chargeTime;
        }

        @Override
        public void updateTile(){
            if(validTarget()){
                Tile t = world.tile(target);
                aim = Angles.moveToward(aim, angleTo(t.worldx(), t.worldy()), delta());
            }
            if(strikeTimer >= 0f){
                strikeTimer -= delta();
                if(timer(timerDump, 30f)) warning.at(strikeX, strikeY, strikeRadius);
                if(strikeTimer < 0f){
                    Damage.damage(team, strikeX, strikeY, strikeRadius, strikeDamage, true, true, true);
                    blast.at(strikeX, strikeY, strikeRadius);
                    Effect.shake(8f, 80f, strikeX, strikeY);
                }
                return;
            }
            if(!validTarget() || efficiency <= 0f) return;
            Propellant p = propellant();
            charge += delta() * efficiency * (p == null ? noPropellantSpeed : p.speed);
            if(p != null) for(LiquidStack s : p.liquids) liquids.remove(s.liquid, s.amount * delta() * efficiency);
            if(charge >= chargeTime){
                charge = 0f;
                consume();
                Tile t = world.tile(target);
                strikeX = t.worldx();
                strikeY = t.worldy();
                strikeTimer = strikeDelay;
            }
        }

        /** Fires the charged strike now (tests): the same path as a full charge. */
        public void forceCharge(){
            charge = chargeTime;
        }

        @Override
        public boolean shouldConsume(){
            return validTarget() && strikeTimer < 0f;
        }

        @Override
        public boolean onConfigureTapped(float x, float y){
            Tile t = world.tileWorld(x, y);
            if(t == null || !within(x, y, range) || t.build == this) return false;
            configure(t.pos());
            return true;
        }

        @Override
        public boolean onConfigureBuildTapped(Building other){
            if(other == this){
                //tapping it again closes it and keeps the target
                deselect();
                return false;
            }
            if(!within(other, range)) return true;
            configure(other.tile.pos());
            return false;
        }

        @Override
        public void drawConfigure(){
            Drawf.dashCircle(x, y, range, color);
            if(validTarget()){
                Tile t = world.tile(target);
                Drawf.dashCircle(t.worldx(), t.worldy(), strikeRadius, Color.scarlet);
                Drawf.dashLine(color, x, y, t.worldx(), t.worldy());
            }
        }

        @Override
        public void draw(){
            Draw.rect(block.region, x, y);
            if(charge > 0f){
                Draw.z(Layer.blockAdditive);
                Draw.blend(Blending.additive);
                Draw.color(chargeGlow, chargeFraction() * (0.65f + Mathf.absin(Time.time, 8f, 0.3f)));
                Draw.rect(glowRegion, x, y);
                Draw.color(chargeGlow);
                for(int i = 0; i < (int)(chargeFraction() * 12f); i++) Draw.rect(lampRegion, x, y, -30f * i);
                Draw.blend();
                Draw.reset();
                Draw.z(Layer.block);
            }
            Draw.rect(dishRegion, x, y, aim - 90f);
            if(charge > 0f){
                Draw.z(Layer.effect);
                Draw.color(color, chargeFraction() * 0.8f);
                Fill.circle(x + Angles.trnsx(aim, 6f), y + Angles.trnsy(aim, 6f), 3f * chargeFraction());
                Draw.reset();
            }
        }

        //logic: "control shoot platform x y 1" aims it at that spot (world units, as vanilla turrets); shoot 0 changes nothing
        @Override
        public void control(LAccess type, double p1, double p2, double p3, double p4){
            if(type == LAccess.shoot && p3 != 0){
                Tile t = world.tileWorld((float)p1, (float)p2);
                if(t != null && within(t.worldx(), t.worldy(), range) && t.pos() != target) configureAny(t.pos());
                return;
            }
            super.control(type, p1, p2, p3, p4);
        }

        @Override
        public Object config(){
            return target < 0 ? null : Point2.unpack(target).sub(tile.x, tile.y);
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.i(target);
            write.f(charge);
            write.f(strikeTimer);
            write.f(strikeX);
            write.f(strikeY);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            target = read.i();
            charge = read.f();
            strikeTimer = read.f();
            strikeX = read.f();
            strikeY = read.f();
        }
    }
}
