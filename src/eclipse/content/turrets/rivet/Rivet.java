package eclipse.content.turrets.rivet;

import arc.graphics.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.entities.bullet.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.phosphorus.Phosphorus.*;
import static eclipse.content.materials.copper.Copper.*;
import static mindustry.type.ItemStack.*;

public class Rivet extends BlockDefinition{
    public static Block rivet;

    public Rivet(){
        name = "Rivet";
        description = "A small gatling. It starts slow, but the longer it keeps firing, the faster it shoots: up to three times its starting rate after 3 seconds. It winds down when it has nothing to shoot. Fires copper, graphite or silicon (seeking rounds).";
        wiki = """
            The first ECLIPSE turret, buildable in the copper age. A 1x1 gatling that spins up: it opens at 2 shots a second and climbs to 6 a second after 3 seconds of continuous fire, then winds down over 2 seconds once it has nothing to shoot. That makes it weak against a single quick runner but strong against a steady stream of enemies. Spun up on copper it deals about 54 damage per second, twice a Duo; graphite (heavier rounds) and silicon (seeking rounds) reach about 86. It takes copper gears to build, so it is a good first use for your Gear Press.

            [accent]Red phosphorus[] rounds set what they hit burning.
            """;
    }

    @Override
    public Block create(){
        return rivet = new SpinTurret("rivet"){{
            requirements(Category.turret, with(Items.copper, 45, Items.lead, 25, Items.graphite, 15, copperGear, 6));
            size = 1;
            health = 280;
            range = 115f;
            reload = 30f;
            maxSpeedup = 3f;
            spinUpTime = 180f;
            rotateSpeed = 9f;
            inaccuracy = 4f;
            shootY = 4f;
            recoil = 0.6f;
            shootCone = 25f;
            shootSound = Sounds.shootDuo;
            coolant = consumeCoolant(0.1f);
            ammo(
                Items.copper, rivetRound(2.8f, 9f, 2, Color.valueOf("eac2a9"), Color.valueOf("d39169"), 0f, 1f),
                Items.graphite, rivetRound(3.5f, 18f, 4, Color.valueOf("bfbfd6"), Color.valueOf("7d7d93"), 0f, 0.8f),
                Items.silicon, rivetRound(3f, 12f, 5, Color.valueOf("e4e4ea"), Color.valueOf("8a8ba1"), 0.35f, 1.2f),
                phosphorus, incendiary(rivetRound(3f, 8f, 3, Color.valueOf("ffd0a0"), Color.valueOf("c0443a"), 0f, 1f))
            );
            shootEffect = Fx.shootSmall;
            smokeEffect = Fx.shootSmallSmoke;
            ammoUseEffect = Fx.casing1;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.duo;
    }

    @Override
    public Content menuAfter(){
        return Blocks.duo;
    }

    /** Rivet's round: small and quick; homing &gt; 0 makes it seek (silicon). */
    /** Red phosphorus: the round sets what it hits burning, and the ground under it on fire. */
    static BulletType incendiary(BulletType b){
        b.status = StatusEffects.burning;
        b.statusDuration = 60f * 4f;
        b.makeFire = true;
        b.incendAmount = 1;
        b.incendChance = 0.4f;
        return b;
    }

    static BulletType rivetRound(float speed, float damage, int perItem, Color front, Color back, float homing, float reloadMul){
        return new BasicBulletType(speed, damage){{
            width = 6f;
            height = 9f;
            lifetime = 120f / speed;
            ammoMultiplier = perItem;
            frontColor = front;
            backColor = back;
            homingPower = homing;
            reloadMultiplier = reloadMul;
            hitEffect = Fx.hitBulletSmall;
        }};
    }
}
