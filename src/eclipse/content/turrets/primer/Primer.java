package eclipse.content.turrets.primer;

import eclipse.content.turrets.apiary.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.entities.bullet.*;
import mindustry.entities.part.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static mindustry.type.ItemStack.*;

public class Primer extends BlockDefinition{
    public static Block primer;

    public Primer(){
        name = "Primer";
        description = "One half of the Supernova. Fires a weak shot that leaves a ticking mark. After 2.5 seconds the mark detonates, pulls in every friendly stardust cloud within 11 blocks and explodes. Alone it only makes a small bang; with Stardust Launchers around it the blast grows with every cloud. Needs power.";
        wiki = """
            The detonator of the Supernova pair. Place it together with one or more [accent]Stardust Launchers[] aimed at the same approach: the Launchers fill the area with stardust, and the Primer's mark gathers up to 60 clouds into one explosion. Its size and damage grow with every cloud, and every item adds its own trait:
            - explosive items (blast compound, ammonium nitrate, pyratite) add the most damage;
            - flammable items (coal, spore pods, pyratite, sulfur) start fires;
            - charged surge alloy throws lightning;
            - radioactive items (thorium, phase fabric) add damage;
            - plastanium bursts into fragments;
            - spore pods slow whatever survives.
            Clouds last only 4 seconds, so the Launchers must keep firing while the fuse runs down. The dashed circle around the mark shows how far it reaches.
            """;
    }

    @Override
    public Block create(){
        //Supernova, part 1: its marks set off the Stardust Launcher's clouds
        return primer = new PowerTurret("primer"){{
            drawer = new DrawTurret(){{
                //the charge climbs the fuse until it is ready
                parts.add(new RegionPart("-fuse"){{ outline = false; y = -2.5f; growProgress = PartProgress.reload; growY = -1f; }});
                parts.add(new RegionPart("-ring"){{ outline = false; progress = PartProgress.recoil; moveY = -4f; }});
                parts.add(new RegionPart("-hood"){{ outline = false; }});
            }};
            requirements(Category.turret, with(Items.silicon, 150, Items.titanium, 120, Items.plastanium, 50, reinforcedGlass, 20, microchip, 10, precisionComponent, 4));
            size = 3;
            health = 1800;
            range = 240f;
            reload = 60f * 5f;
            rotateSpeed = 3f;
            shootY = 10f;
            recoil = 2f;
            shootSound = Sounds.shootLancer;
            consumePower(5f);
            shootType = new PrimerBulletType(4f, 15f, new FuseBulletType(60f * 2.5f){{
                fragment = new BasicBulletType(2.5f, 22f){{
                    width = 10f;
                    height = 12f;
                    lifetime = 30f;
                    frontColor = Pal.plastaniumFront;
                    backColor = Pal.plastaniumBack;
                    despawnEffect = Fx.plasticExplosion;
                }};
            }}){{
                lifetime = 60f;
            }};
            shootEffect = Fx.sparkShoot;
            smokeEffect = Fx.shootSmallSmoke;
            ammoUseEffect = Fx.none;
            shake = Math.max(shake, 1.5f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.cyclone;
    }

    @Override
    public Content menuAfter(){
        return Apiary.apiary;
    }
}
