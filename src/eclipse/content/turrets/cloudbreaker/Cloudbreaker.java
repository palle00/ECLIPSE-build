package eclipse.content.turrets.cloudbreaker;

import eclipse.content.turrets.*;
import eclipse.content.turrets.minelayer.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.entities.bullet.*;
import mindustry.entities.part.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.turrets.PartMotion.*;
import static eclipse.content.turrets.TurretBullets.*;
import static mindustry.type.ItemStack.*;

public class Cloudbreaker extends BlockDefinition{
    public static Block cloudbreaker;

    public Cloudbreaker(){
        name = "Cloudbreaker";
        description = "Lays floating mines around itself, up to 12 at a time. Each mine waits for up to 20 seconds; when an aircraft comes near, it darts at it and bursts. Air only. Fires blast compound or ammonium nitrate.";
        wiki = """
            A defended airspace instead of a gun. It lays floating mines around itself (up to 12 at a time); armed mines dart at any aircraft that comes close and burst. Mines that find nothing fizzle out after 20 seconds. Place it where aircraft pass on their way to your base. It is a filter for passing formations, not a replacement for normal anti-air, and it never hits ground units.
            """;
    }

    @Override
    public Block create(){
        return cloudbreaker = new LimitedTurret("cloudbreaker"){{
            drawer = new DrawTurret(){{
                parts.add(new RegionPart("-sled"){{ outline = false; y = 2.2f; progress = reloading(0f, 0.9f); moveY = 5.5f; }});
                parts.add(new RegionPart("-mine"){{
                    outline = false;
                    y = 4.2f;
                    progress = reloading(0.05f, 0.85f);
                    moveY = -3.5f;
                    growProgress = gone(0.85f);
                    growX = growY = -1f;
                }});
                //six mines: one step of the drum for every shot
                parts.add(new RegionPart("-drum"){{ outline = false; y = -3.5f; progress = reloading(0f, 1f); moveRot = 60f; }});
            }};
            requirements(Category.turret, with(Items.titanium, 100, Items.plastanium, 40, aluminium, 80, carbonComposite, 15, microchip, 8, industrialBearing, 6));
            size = 3;
            health = 1600;
            range = 200f;
            reload = 30f;
            maxActive = 12;
            targetGround = false;
            rotateSpeed = 5f;
            inaccuracy = 35f;
            velocityRnd = 0.4f;
            shootY = 8f;
            shootSound = Sounds.shootArtillerySmall;
            ammo(
                Items.blastCompound, blasted(aerialMine(140f, 30f, 2f)),
                ammoniumNitrate, aerialMine(90f, 24f, 2f)
            );
            shootEffect = Fx.shootSmokeSquare;
            smokeEffect = Fx.shootSmallSmoke;
            ammoUseEffect = Fx.none;
            shake = Math.max(shake, 1f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Minelayer.minelayer;
    }

    @Override
    public Content menuAfter(){
        return Minelayer.minelayer;
    }

    /** Cloudbreaker's floating mine: bursts against aircraft only. */
    static BulletType aerialMine(float dmg, float radius, float ammoPerItem){
        //not "damage": inside {{ }} that would read the bullet's own field (dmg * 0.4)
        return new AerialMineBulletType(dmg * 0.4f){{
            splashDamage = dmg;
            splashDamageRadius = radius;
            ammoMultiplier = ammoPerItem;
        }};
    }
}
