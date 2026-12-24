package eclipse.content.turrets.bombard;

import arc.graphics.*;
import eclipse.content.turrets.piledriver.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.entities.bullet.*;
import mindustry.entities.part.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.propellants.Propellants.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static eclipse.content.turrets.PartMotion.*;
import static eclipse.content.turrets.TurretBullets.*;
import static mindustry.type.ItemStack.*;

public class BombardDefinition extends BlockDefinition{
    public static Block bombard;

    public BombardDefinition(){
        name = "Bombard";
        description = "A siege mortar with the longest range of any turret: 70 blocks. Its heavy shells fly slowly in a high arc and blow up a wide area; a red ring on the ground shows where each will land. It cannot fire at anything within 15 blocks of itself, and it cannot hit aircraft. Fires graphite, ammonium nitrate or blast compound.";
        wiki = """
            Long-range siege artillery. It outranges Ripple and even Foreshadow, so it can shell enemy bases and spawn points from deep inside your own defences, and its shells do extra damage to buildings. The price is a 15-block blind spot: anything that gets close is safe from it, so always cover it with shorter-range turrets and walls.
            Shells take about three seconds to land and the landing spot is marked, so fast units can get out of the way. Use it on slow, heavy columns and on buildings, and pair it with Etching (Acid Mortar, sulfur shells) for armoured targets.

            [accent]Oxyliquit[] shells: between ammonium nitrate and blast compound.
            """;
    }

    @Override
    public Block create(){
        return bombard = new Bombard.BombardTurret("bombard"){{
            requirements(Category.turret, with(Items.thorium, 200, Items.graphite, 250, Items.titanium, 300, tungstenPlate, 60, superalloyFrame, 10, piston, 8));
            size = 4;
            health = 3600;
            range = 560f;
            minRange = 120f;
            reload = 60f * 7f;
            targetAir = false;
            rotateSpeed = 0.8f;
            recoil = 5f;
            shake = 6f;
            shootY = 18f;
            drawer = new DrawTurret(){{
                //a shell comes up on the tray and is rammed into the open breech
                parts.add(new RegionPart("-shell"){{
                    outline = false;
                    y = -1.7f;
                    progress = reloading(0.3f, 0.58f);
                    moveY = -7.5f;
                    growProgress = reloading(0.66f, 0.8f);
                    growX = growY = -1f;
                }});
                parts.add(new RegionPart("-tube"){{ progress = reloading(0.62f, 1f); moveY = -4.6f; }});
                parts.add(new RegionPart("-breech"){{
                    mirror = true;
                    outline = false;
                    y = -0.6f;
                    progress = reloading(0.12f, 0.28f).add(reloading(0.74f, 0.86f).mul(-1f));
                    moveX = 3.4f;
                }});
            }};
            inaccuracy = 2f;
            velocityRnd = 0.05f;
            shootSound = Sounds.shootArtillerySapBig;
            shootEffect = Fx.shootBig2;
            smokeEffect = Fx.shootBigSmoke2;
            coolant = consumeCoolant(0.4f);
            ammo(
                Items.graphite, siegeShell(450f, 48f, Color.valueOf("bfbfd6"), Color.valueOf("7d7d93")),
                ammoniumNitrate, siegeShell(670f, 60f, Color.valueOf("f2efe4"), Color.valueOf("b9b49c")),
                oxyliquit, siegeShell(860f, 72f, Color.valueOf("c8e0ff"), Color.valueOf("4a5a78")),
                Items.blastCompound, blasted(siegeShell(1050f, 76f, Color.valueOf("ff795e"), Color.valueOf("c4533d")))
            );
            ammoUseEffect = Fx.casing3;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Piledriver.piledriver;
    }

    @Override
    public Content menuAfter(){
        return Piledriver.piledriver;
    }

    /** The Bombard's shell: a slow, high arc (about 3.5 s to full range), a marked landing spot and a big blast. */
    static BulletType siegeShell(float splash, float radius, Color front, Color back){
        return new Bombard.SiegeShellBulletType(2.8f, splash, radius){{
            lifetime = 205f;
            width = height = 20f;
            frontColor = front;
            backColor = back;
            trailEffect = Fx.artilleryTrailSmoke;
            trailInterval = 3f;
            hitEffect = Fx.massiveExplosion;
            despawnEffect = Fx.none;
            hitSound = Sounds.explosionArtilleryShockBig;
            hitShake = 6f;
            buildingDamageMultiplier = 1.5f; //a siege gun: it breaks enemy bases
        }};
    }
}
