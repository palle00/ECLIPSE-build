package eclipse.content.turrets.sickle;

import arc.graphics.*;
import arc.util.*;
import eclipse.content.turrets.*;
import eclipse.content.turrets.rivet.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.entities.part.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.turrets.PartMotion.*;
import static mindustry.type.ItemStack.*;

public class Sickle extends BlockDefinition{
    public static Block sickle;

    public Sickle(){
        name = "Sickle";
        description = "Throws a spinning sawblade that flies out, turns, and comes back to the turret, cutting through every ground unit on its path both ways. Cannot hit aircraft. Fires titanium blades, or tungsten carbide blades that hit harder and etch armour.";
        wiki = """
            An early-midgame line cutter. Its sawblade flies out about 18 blocks, turns and comes straight back, cutting every ground unit it passes on the way out and again on the way back, so a tight group takes double damage. Point it down a path enemies follow. Titanium blades deal 96 per cut; tungsten carbide blades deal 180 and etch armour. It never hits aircraft or buildings.
            """;
    }

    @Override
    public Block create(){
        return sickle = new ItemTurret("sickle"){{
            drawer = new DrawTurret(){{
                //the blade is away until it is caught again
                parts.add(new RegionPart("-blade"){{
                    outline = false;
                    y = 1.5f;
                    clampProgress = false;
                    progress = p -> p.warmup > 0.02f ? Time.time : 0f;
                    moveRot = 11f;
                    moves.add(new PartMove(reloading(0f, 0.36f), 0f, 4f, 0f));
                    growProgress = gone(0.36f);
                    growX = growY = -1f;
                }});
                parts.add(new RegionPart("-arm"){{ outline = false; progress = PartProgress.recoil; moveY = -2.5f; }});
            }};
            requirements(Category.turret, with(Items.titanium, 70, Items.lead, 50, Items.graphite, 40, titaniumGear, 8, industrialBearing, 4));
            size = 2;
            health = 900;
            range = 150f;
            reload = 95f; //one blade in the air at a time: it is caught before the next is thrown
            targetAir = false;
            rotateSpeed = 4f;
            shootY = 6f;
            recoil = 1.5f;
            shootSound = Sounds.shootBreach;
            coolant = consumeCoolant(0.2f);
            ammo(
                Items.titanium, new BoomerangBulletType(5f, 96f){{
                    lifetime = 64f;
                    ammoMultiplier = 2f;
                }},
                tungstenCarbide, new BoomerangBulletType(5.5f, 180f){{
                    lifetime = 60f;
                    ammoMultiplier = 3f;
                    status = Munitions.etched;
                    statusDuration = 60f * 3f;
                    bladeColor = Color.valueOf("9ea3b5");
                    edgeColor = Color.valueOf("50525e");
                }}
            );
            shootEffect = Fx.sparkShoot;
            smokeEffect = Fx.shootSmallSmoke;
            ammoUseEffect = Fx.none;
            shake = Math.max(shake, 1f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Rivet.rivet;
    }

    @Override
    public Content menuAfter(){
        return Rivet.rivet;
    }
}
