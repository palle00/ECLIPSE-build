package eclipse.content.turrets.rivet;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.struct.*;
import arc.util.*;
import arc.util.io.*;
import mindustry.graphics.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.meta.*;

/**
 * An item turret that spins up: while it keeps firing, its fire rate climbs to {@link #maxSpeedup} times the base
 * over {@link #spinUpTime} ticks; with nothing to shoot it winds down again over {@link #spinDownTime}.
 */
public class SpinTurret extends ItemTurret{
    public static final Stat spinStat = new Stat("eclipse-spin");

    public float maxSpeedup = 3f, spinUpTime = 180f, spinDownTime = 120f;
    /** How far the three barrels swing out to each side as they turn, and their turn in degrees per tick at full speed. */
    public float barrelSpread = 1.05f, barrelSpeed = 12f;
    public TextureRegion barrelRegion, barrelOutlineRegion;

    public SpinTurret(String name){
        super(name);
    }

    @Override
    public void load(){
        super.load();
        barrelRegion = Core.atlas.find(name + "-barrel");
        barrelOutlineRegion = Core.atlas.find(name + "-barrel-outline", barrelRegion);
    }

    @Override
    public void getRegionsToOutline(Seq<TextureRegion> out){
        super.getRegionsToOutline(out);
        out.add(barrelRegion);
    }

    @Override
    public void setStats(){
        super.setStats();
        stats.add(spinStat, Core.bundle.format("stat.eclipse-spin-value", Strings.autoFixed(maxSpeedup, 1), Strings.autoFixed(spinUpTime / 60f, 1)));
    }

    public class SpinTurretBuild extends ItemTurretBuild{
        /** 0 = idle, 1 = full speed. */
        public float spin;
        float barrelAngle;

        @Override
        public void updateTile(){
            boolean firing = isShooting() && hasAmmo() && efficiency > 0f;
            spin = firing ? Math.min(spin + delta() / spinUpTime, 1f) : Math.max(spin - delta() / spinDownTime, 0f);
            barrelAngle += spin * barrelSpeed * delta();
            super.updateTile();
        }

        @Override
        protected float baseReloadSpeed(){
            return super.baseReloadSpeed() * (1f + spin * (maxSpeedup - 1f));
        }

        @Override
        public void draw(){
            //under the body, over its outline
            Draw.z(Layer.turret - 0.005f);
            for(int i = 0; i < 3; i++) drawBarrel(barrelOutlineRegion, i);
            //the barrels on the far side first
            for(int i = 0; i < 3; i++) if(Mathf.cosDeg(barrelAngle + i * 120f) < 0f) drawBarrel(barrelRegion, i);
            for(int i = 0; i < 3; i++) if(Mathf.cosDeg(barrelAngle + i * 120f) >= 0f) drawBarrel(barrelRegion, i);
            if(spin > 0.05f){
                Draw.blend(Blending.additive);
                Draw.color(Pal.turretHeat, spin);
                for(int i = 0; i < 3; i++) drawBarrel(barrelRegion, i);
                Draw.blend();
                Draw.reset();
            }
            Draw.z(Layer.block);
            super.draw();
        }

        void drawBarrel(TextureRegion region, int i){
            Tmp.v1.trns(drawrot(), Mathf.sinDeg(barrelAngle + i * 120f) * barrelSpread).add(recoilOffset);
            Draw.rect(region, x + Tmp.v1.x, y + Tmp.v1.y, drawrot());
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.f(spin);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            if(revision >= 3) spin = read.f();
        }

        @Override
        public byte version(){
            return 3;
        }
    }
}
