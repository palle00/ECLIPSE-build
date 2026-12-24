package eclipse.content.turrets.payloadcatapult;

import eclipse.content.turrets.bombard.*;
import eclipse.content.turrets.casingfabricator.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.entities.part.*;
import mindustry.entities.part.DrawPart.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.turrets.PartMotion.*;
import static mindustry.type.ItemStack.*;

public class PayloadCatapult extends BlockDefinition{
    public static Block payloadCatapult;

    public PayloadCatapult(){
        name = "Payload Catapult";
        description = "Throws whole blocks. Feed it empty containers, vaults, liquid tanks or batteries by payload conveyor, then fill the loaded block from belts, pipes and power. Once nothing more has gone in for 2 seconds it hurls the block up to 52 blocks away, where it explodes just as that block would if destroyed. Cannot hit aircraft; its shots always land at least 8 blocks away. Needs power.";
        wiki = """
            The most expensive shots in the game, and the biggest. Whatever the shell holds decides the blast, by the same rules as when that block is destroyed:
            - a container or vault of [accent]blast compound[] (up to 300 or 1000) is a devastating explosion;
            - [accent]pyratite, coal, spore pods, oil[] and other flammables start fires;
            - a charged [accent]battery[] throws lightning;
            - [accent]slag, oil, cryofluid[] and other liquids splash out as puddles over the target.
            The cheaper options (a tank of oil or slag, a charged battery) are the budget ammunition; a vault full of blast compound is the real thing.
            Setup: a [accent]Casing Fabricator[] builds the empty shells onto a payload conveyor that leads into the catapult; belts and pipes into the catapult fill the shell it holds. It fires when the shell stops filling (full, or the supply ran dry), so a slow supply means a slow but full shot. The blast does not care whose buildings it hits: keep it away from your own.
            """;
    }

    @Override
    public Block create(){
        return payloadCatapult = new CatapultTurret("payload-catapult"){{
            requirements(Category.turret, with(Items.thorium, 400, Items.plastanium, 200, Items.surgeAlloy, 150, superalloyFrame, 20, experimentalCore, 4, piston, 12));
            size = 5;
            health = 6000;
            range = 420f;
            minRange = 64f;
            reload = 60f * 4f;
            targetAir = false;
            rotateSpeed = 0.7f;
            shootCone = 2f; //one expensive shot: aim properly before letting go
            recoil = 6f;
            shake = 7f;
            shootY = 12f;
            drawer = new DrawTurret(){{
                //the sled shoots forward with the block, then the winch hauls it back
                PartProgress back = reloading(0f, 0.94f), haul = p -> p.reload > 0.94f ? (1f - p.reload) / 0.06f : back.get(p);
                parts.add(new RegionPart("-sled"){{ outline = false; progress = haul; moveY = 5.4f; }});
                parts.add(new RegionPart("-winch"){{ outline = false; }});
                parts.add(new RegionPart("-wheel"){{ mirror = true; outline = false; x = 11.6f; y = -16f; progress = haul; moveRot = 400f; }});
            }};
            shootSound = Sounds.shootArtillerySapBig;
            shootEffect = Fx.shootBig2;
            smokeEffect = Fx.shootBigSmoke2;
            consumePower(5f); //runs the arm, and charges battery shells
            shellType = new PayloadShellBulletType(3f, 120f){{
                lifetime = 140f;
            }};
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return CasingFabricator.casingFabricator;
    }

    @Override
    public Content menuAfter(){
        return BombardDefinition.bombard;
    }
}
