package eclipse.content.turrets.heatlance;

import arc.graphics.*;
import arc.math.*;
import eclipse.defs.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.entities.bullet.*;
import mindustry.entities.part.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.turrets.PartMotion.*;
import static mindustry.type.ItemStack.*;

public class HeatLance extends BlockDefinition{
    public static Block heatLance;

    public HeatLance(){
        name = "Heat Lance";
        description = "A continuous beam powered by heat instead of electricity. Needs 12 heat to fire; more heat, up to 18, makes the beam 1.5 times as strong. Sets targets melting.";
        wiki = """
            A continuous beam powered by heat instead of power. It needs 12 heat to fire; up to 18 heat makes it 1.5 times as strong. Point a heater (or a heat exchanger) at it.
            """;
    }

    @Override
    public Block create(){
        return heatLance = new HeatBeamTurret("heat-lance"){{
            drawer = new DrawTurret(){{
                parts.add(new RegionPart("-emitter"){{ under = true; y = -2.4f; progress = opening(); moveY = 2.6f; }});
                parts.add(new RegionPart("-core"){{
                    drawRegion = false;
                    heatColor = EclipsePal.heatGlow;
                    heatProgress = p -> p.warmup * (0.55f + Mathf.sin(5f, 0.3f));
                }});
                parts.add(new RegionPart("-wing"){{ mirror = true; x = 4f; y = 0.6f; progress = opening(); moveX = 1.3f; moveY = 0.2f; moveRot = 21f; }});
            }};
            requirements(Category.turret, with(Items.silicon, 120, Items.graphite, 100, Items.titanium, 80, reinforcedGlass, 30, superalloyFrame, 8, precisionComponent, 4));
            size = 3;
            health = 1600;
            range = 170f;
            shootY = 11f; //the emitter lens at the tip of the sprite
            rotateSpeed = 2.5f;
            heatRequirement = 12f;
            //24 damage at the bare 12 heat (about a Fuse), up to 1.5x with 18 heat (HeatBeamTurret: vanilla caps it at 100%)
            maxHeatEfficiency = 1.5f;
            scaleDamageEfficiency = true;
            heatColor = EclipsePal.heatGlow;
            shootSound = Sounds.none;
            loopSound = Sounds.beamMeltdown;
            loopSoundVolume = 1f;
            shootType = new ContinuousLaserBulletType(24f){{
                damageInterval = 15f; //same damage per second as 8 every 5 ticks, in bigger hits that armour blunts less
                length = 180f;
                width = 4f;
                colors = new Color[]{Color.valueOf("ff8a3d55"), Color.valueOf("ff8a3daa"), Color.valueOf("ffd29a"), Color.white};
                status = StatusEffects.melting;
                statusDuration = 90f;
                hitEffect = Fx.hitMeltdown;
                lightColor = EclipsePal.heatGlow;
                buildingDamageMultiplier = 0.4f;
            }};
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.lancer;
    }

    @Override
    public Content menuAfter(){
        return Blocks.lancer;
    }
}
