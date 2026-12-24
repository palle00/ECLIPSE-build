package eclipse.content.turrets.apiary;

import arc.graphics.*;
import eclipse.content.turrets.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.entities.bullet.*;
import mindustry.entities.part.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;
import mindustry.world.meta.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.turrets.PartMotion.*;
import static mindustry.type.ItemStack.*;

public class Apiary extends BlockDefinition{
    public static Block apiary;

    public Apiary(){
        name = "Apiary";
        description = "Launches drones, up to 6 at a time. Each drone flies to the enemy, circles above it for 10 seconds and fires laser bolts at whatever enemy is nearest, ground or air, moving on when its target dies. Drones cannot be shot down. Fires silicon drones, or microchip drones that hit harder and fire faster.";
        wiki = """
            A late-game drone launcher that covers ground and air at once. Each drone circles above its target for 10 seconds and fires laser bolts at the nearest enemy; when that target dies it looks for another. Up to 6 drones fly at once, so it is strongest against long, spread-out waves. Silicon drones fire every half second; microchip drones fire faster and give two drones per chip.
            """;
    }

    @Override
    public Block create(){
        return apiary = new LimitedTurret("apiary"){{
            drawer = new DrawTurret(){{
                //the next drone comes up on the pad while the turret reloads
                parts.add(new RegionPart("-drone"){{
                    outline = false;
                    growProgress = reloading(0.05f, 0.8f).mul(0.6f).add(gone(0.8f).mul(0.4f));
                    growX = growY = -1f;
                }});
                parts.add(new RegionPart("-bay"){{ mirror = true; outline = false; progress = opening(); moveX = 4.2f; }});
            }};
            requirements(Category.turret, with(Items.titanium, 100, Items.silicon, 150, Items.plastanium, 60, microchip, 20, industrialBearing, 6, precisionComponent, 6));
            size = 3;
            health = 1700;
            range = 240f;
            reload = 70f;
            maxActive = 6;
            activeStat = new Stat("eclipse-drones");
            rotateSpeed = 4f;
            shootY = 8f;
            inaccuracy = 20f;
            shootSound = Sounds.shootMissileSmall;
            coolant = consumeCoolant(0.3f);
            ammo(
                Items.silicon, drone(14f, 30f, 1f),
                microchip, drone(14f, 22f, 2f) //kept below a Spectre's damage
            );
            shootEffect = Fx.shootSmokeSquare;
            smokeEffect = Fx.none;
            ammoUseEffect = Fx.none;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.cyclone;
    }

    @Override
    public Content menuAfter(){
        return Blocks.cyclone;
    }

    /** Apiary's drone, firing small laser bolts every fireEvery ticks. */
    static BulletType drone(float boltDamage, float fireEvery, float perItem){
        return new DroneBulletType(new LaserBoltBulletType(5.2f, boltDamage){{
            lifetime = 20f;
            healPercent = 0f;
            collidesTeam = false;
            backColor = Color.valueOf("f8c166");
            frontColor = Color.white;
        }}){{
            fireInterval = fireEvery;
            ammoMultiplier = perItem;
        }};
    }
}
