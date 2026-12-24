package eclipse.content.turrets.tremor;

import eclipse.content.turrets.heatlance.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.entities.part.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.turrets.PartMotion.*;
import static mindustry.type.ItemStack.*;

public class Tremor extends BlockDefinition{
    public static Block tremor;

    public Tremor(){
        name = "Tremor";
        description = "Slams the ground: a shockwave spreads from the turret to its full range, hitting every enemy ground unit it passes, throwing it back and slowing it. Aircraft and buildings are unaffected. Needs only power.";
        wiki = """
            Crowd control for the ground. Every two seconds a shockwave spreads from the turret out to 15 blocks, dealing 260 damage to each enemy ground unit it passes, throwing it back and slowing it for 2 seconds. Light units are thrown about two blocks, heavy ones barely move. It never misses and needs no ammunition, only power, but it cannot hit aircraft. Put it at a choke point so the wave catches many units at once, behind walls so the knockback keeps them off the walls.
            """;
    }

    @Override
    public Block create(){
        return tremor = new PowerTurret("tremor"){{
            drawer = new DrawTurret(){{
                parts.add(new RegionPart("-jack"){{ mirror = true; under = true; progress = reloading(0.45f, 1f); moveX = 2.2f; }});
                //lifted towards the viewer while it reloads, dropped by the shot
                parts.add(new RegionPart("-hammer"){{ outline = false; growProgress = reloading(0f, 0.85f); growX = growY = -0.26f; }});
            }};
            requirements(Category.turret, with(Items.titanium, 120, Items.silicon, 60, Items.lead, 80, Items.thorium, 40, piston, 4, pressureCasing, 4));
            size = 3;
            health = 1900;
            range = 120f;
            reload = 110f;
            targetAir = false;
            rotateSpeed = 30f;
            shootY = 0f;
            recoil = 0f;
            shake = 2f;
            shootCone = 360f;
            predictTarget = false;
            shootSound = Sounds.shockwaveTower;
            consumePower(4f);
            shootType = new ShockwaveBulletType(260f){{
                radius = 120f;
            }};
            shootEffect = Fx.shootSmokeSquareBig;
            smokeEffect = Fx.none;
            ammoUseEffect = Fx.none;
            shake = Math.max(shake, 2f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.lancer;
    }

    @Override
    public Content menuAfter(){
        return HeatLance.heatLance;
    }
}
