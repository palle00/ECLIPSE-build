package eclipse.content.turrets;

import arc.graphics.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.entities.bullet.*;
import mindustry.entities.units.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.turrets.*;

import static eclipse.content.materials.propellants.Propellants.*;
import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.ironoxide.IronOxide.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;

/**
 * ECLIPSE materials as ammunition for vanilla turrets. Each adds an effect vanilla ammo lacks,
 * rather than more damage:
 * - tungsten carbide armour-piercing rounds (Duo, Fuse, Salvo, Spectre) ignore armour;
 * - sulfur caustic shells (Hail, Ripple) splash Etched, which halves armour so every other turret hits harder;
 * - lead-acid cell EMP shells (Hail, Ripple) Jam everything in the blast: the Jammer's effect at artillery range;
 * - thermite incendiary shells (Hail, Ripple) set the target melting (softer armour) and the ground burning.
 */
public class Munitions{
    public static StatusEffect etched, jammed;

    static final Color carbideFront = Color.valueOf("c8ccd8"), carbideBack = Color.valueOf("50525e");
    static final Color sulfurFront = Color.valueOf("f2e27a"), sulfurBack = Color.valueOf("b8a032");

    public static void load(){
        etched = new StatusEffect("etched"){{
            color = Color.valueOf("e8d44d");
            dynamic = true; //lets update() set the armour override on its own status entry
            effect = Fx.sapped;
            effectChance = 0.08f;
        }

            @Override
            public void update(Unit unit, StatusEntry entry){
                super.update(unit, entry);
                entry.damageMultiplier = entry.healthMultiplier = entry.speedMultiplier = entry.reloadMultiplier = 1f;
                entry.buildSpeedMultiplier = entry.dragMultiplier = 1f;
                entry.armorOverride = unit.armor * 0.5f;
            }
        };

        //Jammer: enemy weapons cycle slower while it lasts
        jammed = new StatusEffect("jammed"){{
            color = EclipsePal.jamming;
            reloadMultiplier = 0.6f;
            effect = Fx.overclocked;
            effectChance = 0.05f;
        }};

        armourPiercing((ItemTurret)Blocks.duo, new BasicBulletType(3.5f, 15){{
            width = 8f;
            height = 11f;
            ammoMultiplier = 3f;
            reloadMultiplier = 0.9f;
            lifetime = 52f;
        }});
        armourPiercing((ItemTurret)Blocks.salvo, new BasicBulletType(3.8f, 24){{
            width = 8f;
            height = 12f;
            ammoMultiplier = 4f;
            lifetime = 55f;
        }});
        armourPiercing((ItemTurret)Blocks.spectre, new BasicBulletType(7.5f, 85){{ //+40%: at 60 it lost to graphite even against armour
            width = 15f;
            height = 22f;
            ammoMultiplier = 3f;
            pierceCap = 2;
            pierceBuilding = true;
            lifetime = 37f;
        }});
        ShrapnelBulletType fuseAp = new ShrapnelBulletType(){{
            length = 100f;
            damage = 112f; //+40%: at 80 it lost to thorium even against armour
            ammoMultiplier = 4f;
            reloadMultiplier = 1.1f;
            toColor = carbideFront;
            shootEffect = smokeEffect = Fx.thoriumShoot;
        }};
        fuseAp.pierceArmor = true;
        ((ItemTurret)Blocks.fuse).ammoTypes.put(tungstenCarbide, fuseAp);

        caustic((ItemTurret)Blocks.hail, new ArtilleryBulletType(3f, 15){{
            splashDamage = 24f;
            splashDamageRadius = 22f;
            ammoMultiplier = 3f;
            width = height = 11f;
            lifetime = 80f;
        }});
        caustic((ItemTurret)Blocks.ripple, new ArtilleryBulletType(3f, 30){{
            splashDamage = 50f;
            splashDamageRadius = 26f;
            ammoMultiplier = 3f;
            width = 12f;
            height = 14f;
            lifetime = 80f;
        }});

        incendiary((ItemTurret)Blocks.hail, new ArtilleryBulletType(3f, 18){{
            splashDamage = 20f;
            splashDamageRadius = 20f;
            ammoMultiplier = 3f;
            width = height = 11f;
            lifetime = 80f;
        }});
        incendiary((ItemTurret)Blocks.ripple, new ArtilleryBulletType(3f, 32){{
            splashDamage = 42f;
            splashDamageRadius = 24f;
            ammoMultiplier = 3f;
            width = 12f;
            height = 14f;
            lifetime = 80f;
        }});

        //oxyliquit: a wide blast, no status
        ((ItemTurret)Blocks.ripple).ammoTypes.put(oxyliquit, new ArtilleryBulletType(3f, 30){{
            splashDamage = 58f;
            splashDamageRadius = 34f;
            ammoMultiplier = 3f;
            width = 12f;
            height = 14f;
            lifetime = 80f;
            frontColor = Color.valueOf("c8e0ff");
            backColor = Color.valueOf("4a5a78");
            hitEffect = Fx.blastExplosion;
        }});

        emp((ItemTurret)Blocks.hail, new ArtilleryBulletType(3f, 10){{
            splashDamage = 14f;
            splashDamageRadius = 26f;
            ammoMultiplier = 2f;
            width = height = 11f;
            lifetime = 80f;
        }});
        emp((ItemTurret)Blocks.ripple, new ArtilleryBulletType(3f, 18){{
            splashDamage = 26f;
            splashDamageRadius = 32f;
            ammoMultiplier = 2f;
            width = 12f;
            height = 14f;
            lifetime = 80f;
        }});
    }

    /** EMP shells from lead-acid cells: little damage, but everything in the blast is Jammed (weapons 40% slower) for 4 s. */
    static void emp(ItemTurret turret, ArtilleryBulletType b){
        b.status = jammed;
        b.statusDuration = 60f * 4f;
        b.frontColor = Color.white;
        b.backColor = EclipsePal.electric;
        b.hitEffect = Fx.hitLancer;
        b.lightning = 2;
        b.lightningDamage = 6f;
        b.lightningLength = 5;
        b.lightningColor = EclipsePal.electric;
        turret.ammoTypes.put(leadAcidCell, b);
    }

    /** Thermite shells: the target melts (armour softens) and burns, and the blast starts fires. */
    static void incendiary(ItemTurret turret, ArtilleryBulletType b){
        b.status = StatusEffects.melting;
        b.statusDuration = 60f * 4f;
        b.frontColor = Color.valueOf("fff2c0");
        b.backColor = Color.valueOf("e8703a");
        b.hitEffect = Fx.blastExplosion;
        b.makeFire = true;
        b.incendAmount = 3;
        b.incendSpread = 8f;
        b.incendChance = 0.6f;
        turret.ammoTypes.put(thermite, b);
    }

    static void armourPiercing(ItemTurret turret, BasicBulletType b){
        b.pierceArmor = true;
        b.frontColor = carbideFront;
        b.backColor = carbideBack;
        b.hitEffect = Fx.hitBulletBig;
        turret.ammoTypes.put(tungstenCarbide, b);
    }

    static void caustic(ItemTurret turret, ArtilleryBulletType b){
        b.status = etched;
        b.statusDuration = 60f * 6f;
        b.frontColor = sulfurFront;
        b.backColor = sulfurBack;
        b.hitEffect = Fx.sapExplosion;
        b.knockback = 0.8f;
        turret.ammoTypes.put(sulfur, b);
    }

    /** Vanilla turrets that take ECLIPSE ammunition (for tests and the showcase). */
    public static Block[] turrets(){
        return new Block[]{Blocks.duo, Blocks.fuse, Blocks.salvo, Blocks.spectre, Blocks.hail, Blocks.ripple};
    }
}
