package eclipse.content.turrets.kestrel;

import arc.graphics.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.entities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.part.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.turrets.PartMotion.*;
import static eclipse.content.turrets.TurretBullets.*;
import static mindustry.type.ItemStack.*;

public class Kestrel extends BlockDefinition{
    public static Block kestrel;

    public Kestrel(){
        name = "Kestrel";
        description = "Launches one guided interceptor at a time at the strongest aircraft in range. Very accurate, long range; weak against swarms. Fires ammonium nitrate or blast compound.";
        wiki = """
            Precision anti-air. It always aims at the strongest aircraft in range, so it removes the dangerous units (gunships, bombers, command platforms) first. Each missile follows its target. Against a large swarm of small flyers it is wasted: pair it with a Cloudbreaker or a Thunderhead.
            """;
    }

    @Override
    public Block create(){
        return kestrel = new ItemTurret("kestrel"){{
            drawer = new DrawTurret(){{
                //the next missile slides out of the magazine
                parts.add(new RegionPart("-missile"){{ under = true; progress = reloading(0f, 0.6f); moveY = -7f; }});
                parts.add(new RegionPart("-radar"){{ outline = false; y = -3.5f; clampProgress = false; progress = PartProgress.time; moveRot = 2.5f; }});
            }};
            requirements(Category.turret, with(Items.titanium, 50, Items.silicon, 70, aluminium, 60, microchip, 6, titaniumGear, 6, precisionComponent, 2));
            size = 2;
            health = 900;
            range = 300f;
            reload = 70f;
            targetGround = false;
            unitSort = UnitSorts.strongest;
            rotateSpeed = 6f;
            shootY = 6f;
            shootSound = Sounds.shootMissile;
            ammo(
                ammoniumNitrate, interceptor(150f, 18f, 1.5f),
                Items.blastCompound, blasted(interceptor(210f, 26f, 1f))
            );
            shootEffect = Fx.shootBig;
            smokeEffect = Fx.shootBigSmoke;
            ammoUseEffect = Fx.casing2;
            shake = Math.max(shake, 1.5f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.scatter;
    }

    @Override
    public Content menuAfter(){
        return Blocks.scatter;
    }

    /** Kestrel's interceptor: a fast homing missile for aircraft only, with a small blast. */
    static BulletType interceptor(float damage, float radius, float ammoPerItem){
        return new MissileBulletType(5.5f, damage){{
            collidesGround = false;
            homingPower = 0.25f;
            homingRange = 120f;
            lifetime = 62f;
            splashDamage = damage * 0.3f;
            splashDamageRadius = radius;
            width = 7f;
            height = 13f;
            ammoMultiplier = ammoPerItem;
            frontColor = Color.white;
            backColor = Color.valueOf("8fd8ff");
            trailColor = Color.valueOf("8fd8ff");
        }};
    }
}
