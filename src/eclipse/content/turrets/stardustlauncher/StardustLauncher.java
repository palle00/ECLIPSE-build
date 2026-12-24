package eclipse.content.turrets.stardustlauncher;

import eclipse.content.turrets.primer.*;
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
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.turrets.PartMotion.*;
import static mindustry.type.ItemStack.*;

public class StardustLauncher extends BlockDefinition{
    public static Block stardustLauncher;

    public StardustLauncher(){
        name = "Stardust Launcher";
        description = "The other half of the Supernova. Rapidly fires small shots of almost any item: sand, scrap, coal, metals, glass, silicon, thorium, spore pods, pyratite, blast compound, plastanium, phase fabric, surge alloy, sulfur or ammonium nitrate. Each shot is weak, but where it lands it leaves a cloud of stardust in the item's colour for 4 seconds, for a Primer to set off.";
        wiki = """
            On its own it barely hurts anything: it is the fuel for a [accent]Primer[]. Every cloud it leaves adds to the Primer's blast, so more Launchers (or faster ones, with coolant) make a far bigger Supernova.
            Cheap items such as sand and scrap make a cheap, wide blast. Expensive ones add strong traits: blast compound for raw damage, pyratite for fire, surge alloy for lightning, plastanium for fragments. Mixing items mixes the traits, and the blast takes on their colours.
            """;
    }

    @Override
    public Block create(){
        //Supernova, part 2: the Primer's marks set off these clouds
        return stardustLauncher = new ItemTurret("stardust-launcher"){{
            drawer = new DrawTurret(){{
                for(int i = 0; i < 3; i++){
                    int tube = i;
                    parts.add(new RegionPart("-tube"){{
                        under = true;
                        x = (tube - 1) * 4.1f;
                        y = tube == 1 ? 5.8f : 5f;
                        recoilIndex = tube;
                        progress = PartProgress.recoil;
                        moveY = -2.6f;
                        heatProgress = PartProgress.recoil.mul(2f).add(-1f);
                    }});
                }
                parts.add(new RegionPart("-stirrer"){{ outline = false; y = -4.75f; progress = reloading(0f, 1f); moveRot = 120f; }});
            }};
            requirements(Category.turret, with(Items.titanium, 120, Items.graphite, 80, Items.lead, 100, titaniumGear, 10, industrialBearing, 6, pressureCasing, 4));
            size = 3;
            health = 1500;
            range = 240f;
            reload = 12f;
            rotateSpeed = 6f;
            inaccuracy = 10f;
            velocityRnd = 0.2f;
            shootY = 9f;
            recoil = 1f;
            recoils = 3; //the tubes kick one after the other
            shootSound = Sounds.shoot;
            coolant = consumeCoolant(0.2f);
            Item[] items = stardustItems();
            Object[] list = new Object[items.length * 2];
            for(int i = 0; i < items.length; i++){
                list[i * 2] = items[i];
                list[i * 2 + 1] = new DebrisShotBulletType(items[i], 8f){{
                    ammoMultiplier = 2f;
                }};
            }
            ammo(list);
            shootEffect = Fx.shootSmokeSquare;
            smokeEffect = Fx.shootSmallSmoke;
            ammoUseEffect = Fx.none;
            shake = Math.max(shake, 0.5f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Primer.primer;
    }

    @Override
    public Content menuAfter(){
        return Primer.primer;
    }

    /** Everything the Stardust Launcher fires: each item's properties set what its cloud adds to the blast. */
    public static Item[] stardustItems(){
        return new Item[]{Items.sand, Items.scrap, Items.coal, Items.copper, Items.lead, Items.graphite, Items.metaglass, Items.titanium, Items.silicon,
            Items.thorium, Items.sporePod, Items.pyratite, Items.blastCompound, Items.plastanium, Items.phaseFabric, Items.surgeAlloy, sulfur, ammoniumNitrate};
    }
}
