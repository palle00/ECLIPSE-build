package eclipse.content.turrets.eventhorizon;

import arc.graphics.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.entities.part.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.turrets.PartMotion.*;
import static mindustry.type.ItemStack.*;

public class EventHorizon extends BlockDefinition{
    public static Block eventHorizon;

    public EventHorizon(){
        name = "Event Horizon";
        description = "Fires a slow singularity that stops where it was aimed and pulls every enemy around it inward, ground and air, hurting them, until it collapses in a huge blast after 5 seconds. Heavier units are pulled less. Needs power. Fires aetherite, or phase fabric for a weaker singularity.";
        wiki = """
            The endgame turret, made with experimental cores and fired with aetherite. Its singularity drifts to the aimed point and stops there; for 5 seconds it drags every enemy within 9 blocks toward its centre, hurting them, and then collapses in a blast that deals up to 2,700 damage. Swarms and light units are pulled into a tight ball; the heaviest units barely move but still take the damage. Pair it with splash turrets (Ripple, Acid Mortar, Cyclone) that hit the ball. Phase fabric works as a weaker fallback ammunition.
            """;
    }

    @Override
    public Block create(){
        return eventHorizon = new ItemTurret("event-horizon"){{
            requirements(Category.turret, with(Items.thorium, 300, Items.phaseFabric, 200, Items.surgeAlloy, 400, experimentalCore, 12, aetherite, 150, superconductor, 120));
            size = 4;
            health = 5200;
            range = 300f;
            reload = 360f;
            rotateSpeed = 1.5f;
            shootY = 14f;
            heatColor = Color.valueOf("c88fff");
            drawer = new DrawTurret(){{
                //the hole grows in its well until it is thrown
                parts.add(new RegionPart("-disc"){{
                    outline = false;
                    y = -0.5f;
                    clampProgress = false;
                    progress = PartProgress.time;
                    moveRot = -3.2f;
                    growProgress = reloading(0f, 0.92f);
                    growX = growY = -1f;
                }});
                parts.add(new RegionPart("-hole"){{ outline = false; y = -0.5f; growProgress = reloading(0f, 0.92f); growX = growY = -1f; }});
                parts.add(new RegionPart("-claw"){{ mirror = true; x = 9.4f; y = 0.6f; progress = opening(); moveX = 1.8f; moveRot = -13f; }});
            }};
            recoil = 3f;
            shake = 4f;
            predictTarget = false;
            shootSound = Sounds.shootEclipse;
            consumePower(12f);
            coolant = consumeCoolant(0.5f);
            ammo(
                aetherite, new SingularityBulletType(2.2f, 2700f){{
                    tickDamage = 18f;
                }},
                Items.phaseFabric, new SingularityBulletType(2.2f, 1350f){{
                    pullRadius = 56f;
                    tickDamage = 12f;
                    glowColor = Color.valueOf("ffd59e");
                    lightColor = glowColor;
                }}
            );
            shootEffect = Fx.lancerLaserShoot;
            smokeEffect = Fx.shootBigSmoke2;
            ammoUseEffect = Fx.none;
            shake = Math.max(shake, 4f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.meltdown;
    }

    @Override
    public Content menuAfter(){
        return Blocks.meltdown;
    }
}
