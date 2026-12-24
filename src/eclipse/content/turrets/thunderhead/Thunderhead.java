package eclipse.content.turrets.thunderhead;

import arc.graphics.*;
import arc.util.*;
import eclipse.content.turrets.*;
import eclipse.content.turrets.sonar.*;
import eclipse.defs.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.entities.part.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.lead.Lead.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.turrets.PartMotion.*;
import static mindustry.type.ItemStack.*;

public class Thunderhead extends BlockDefinition{
    public static Block thunderhead;

    public Thunderhead(){
        name = "Thunderhead";
        description = "An electrical discharge that hits one aircraft and jumps to up to four more nearby, losing a quarter of its strength with every jump. Every aircraft hit is Jammed briefly. Short range, needs a lot of power; air only.";
        wiki = """
            Anti-air against groups. One discharge can hit five aircraft, each jump dealing less damage, and every aircraft hit is Jammed for a moment. It shines against the Swarm's wasp flocks and loses value against a single heavily armoured aircraft. It has a short range and draws a lot of power, so give it a strong grid.
            """;
    }

    @Override
    public Block create(){
        return thunderhead = new PowerTurret("thunderhead"){{
            drawer = new DrawTurret(){{
                parts.add(new RegionPart("-prong"){{ mirror = true; under = true; x = 5.3f; y = 1.2f; progress = opening(); moveX = 2.2f; moveRot = -14f; }});
                //three shapes of lightning between the prongs, one after the other
                for(int i = 0; i < 3; i++){
                    int shape = i;
                    parts.add(new RegionPart("-arc" + i){{
                        drawRegion = false;
                        heatColor = EclipsePal.electric;
                        heatProgress = p -> (int)(Time.time / 4f) % 3 == shape ? p.warmup * (0.55f + 0.45f * p.heat) : 0f;
                    }});
                }
            }};
            requirements(Category.turret, with(Items.titanium, 120, Items.surgeAlloy, 40, leadAcidCell, 12, microchip, 10, superalloyFrame, 4, alnicoMagnet, 8));
            size = 3;
            health = 1800;
            range = 170f;
            reload = 50f;
            targetGround = false;
            rotateSpeed = 4f;
            shootY = 10f;
            heatColor = EclipsePal.electric;
            shootSound = Sounds.shootArc;
            consumePower(5f);
            shootType = new ChainBulletType(9f, 260f){{
                lifetime = 20f;
                width = 7f;
                height = 12f;
                frontColor = Color.white;
                backColor = EclipsePal.electric;
                status = Munitions.jammed;
                statusDuration = 60f;
                hitEffect = Fx.hitLancer;
                shootEffect = Fx.lightningShoot;
            }};
            shootEffect = Fx.lightningShoot;
            smokeEffect = Fx.shootSmallSmoke;
            ammoUseEffect = Fx.none;
            shake = Math.max(shake, 1f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.arc;
    }

    @Override
    public Content menuAfter(){
        return Sonar.sonar;
    }
}
