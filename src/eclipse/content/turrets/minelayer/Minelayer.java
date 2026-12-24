package eclipse.content.turrets.minelayer;

import arc.graphics.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.entities.bullet.*;
import mindustry.entities.part.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.turrets.PartMotion.*;
import static eclipse.content.turrets.TurretBullets.*;
import static mindustry.type.ItemStack.*;

public class Minelayer extends BlockDefinition{
    public static Block minelayer;

    public Minelayer(){
        name = "Minelayer";
        description = "Lobs mines onto the enemy's path. Each mine waits on the ground for up to 30 seconds and goes off under the first ground unit to cross it. Fires ammonium nitrate, ANFO or blast compound.";
        wiki = """
            Lobs mines onto the enemy's path. Each mine waits up to 30 seconds and goes off under the first ground unit that crosses it. Fires ammonium nitrate, ANFO or blast compound, each stronger than the one before.
            """;
    }

    @Override
    public Block create(){
        return minelayer = new ItemTurret("minelayer"){{
            drawer = new DrawTurret(){{
                parts.add(new RegionPart("-mine"){{ outline = false; progress = reloading(0f, 0.6f); moveY = -6.5f; }});
                parts.add(new RegionPart("-pusher"){{
                    outline = false;
                    progress = reloading(0f, 0.6f);
                    moveY = -5f;
                    moves.add(new PartMove(reloading(0.6f, 0.9f), 0f, 8.5f, 0f));
                }});
                parts.add(new RegionPart("-hood"){{ outline = false; }});
            }};
            requirements(Category.turret, with(Items.copper, 80, Items.graphite, 50, Items.titanium, 40, copperGear, 10, industrialBearing, 4));
            size = 2;
            health = 800;
            range = 200f;
            minRange = 24f;
            reload = 100f;
            targetAir = false;
            rotateSpeed = 3f;
            inaccuracy = 14f;
            velocityRnd = 0.25f;
            shoot.shots = 2;
            shoot.shotDelay = 8f;
            shootSound = Sounds.shootArtillerySmall;
            coolant = consumeCoolant(0.2f);
            ammo(
                ammoniumNitrate, mineShell(48f, 26f, Color.valueOf("f2efe4"), 2f),
                anfo, mineShell(60f, 29f, Color.valueOf("f0a878"), 2f),
                Items.blastCompound, blasted(mineShell(70f, 32f, Color.valueOf("ff795e"), 3f))
            );
            shootEffect = Fx.shootSmokeSquare;
            smokeEffect = Fx.shootSmallSmoke;
            ammoUseEffect = Fx.none;
            shake = Math.max(shake, 1f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.hail;
    }

    @Override
    public Content menuAfter(){
        return Blocks.hail;
    }

    /** A lobbed shell that drops a mine where it lands. */
    static BulletType mineShell(float splash, float radius, Color color, float ammoPerItem){
        BasicBulletType mine = mine(splash, radius, 0f);
        return new ArtilleryBulletType(2.4f, 0f){{
            lifetime = 85f;
            width = height = 10f;
            frontColor = color;
            backColor = color.cpy().mul(0.7f);
            fragBullets = 1;
            fragBullet = mine;
            fragVelocityMin = fragVelocityMax = 0f;
            fragRandomSpread = 0f;
            hitEffect = Fx.none;
            despawnEffect = Fx.none;
            ammoMultiplier = ammoPerItem;
        }};
    }
}
