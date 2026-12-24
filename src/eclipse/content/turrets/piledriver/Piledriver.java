package eclipse.content.turrets.piledriver;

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

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static eclipse.content.turrets.PartMotion.*;
import static mindustry.type.ItemStack.*;

public class Piledriver extends BlockDefinition{
    public static Block piledriver;

    public Piledriver(){
        name = "Piledriver";
        description = "A heavy cannon that fires tungsten carbide slugs. Each slug punches through up to three ground units in a line, with no splash. Slow to reload; cannot hit aircraft.";
        wiki = """
            The answer to armoured columns. Its slug passes through up to three ground units in a line, so place it where enemies march in a row toward it: a straight approach or a corridor. It has no splash and a long reload, so it is poor against swarms of small units.
            It works best together with armour-weakening fire: Acid Mortar shells and sulfur shells from Hail or Ripple leave enemies Etched (half armour), and the Piledriver then goes through them.
            """;
    }

    @Override
    public Block create(){
        return piledriver = new ItemTurret("piledriver"){{
            drawer = new DrawTurret(){{
                //hauled back while it reloads, slammed forward by the shot
                parts.add(new RegionPart("-ram"){{ outline = false; y = -7f; progress = reloading(0f, 0.9f); moveY = 5.6f; }});
            }};
            requirements(Category.turret, with(Items.titanium, 160, Items.graphite, 120, tungstenPlate, 40, tungstenCarbide, 60, superalloyFrame, 6, piston, 4));
            size = 3;
            health = 2400;
            range = 240f;
            reload = 100f;
            targetAir = false;
            rotateSpeed = 1.6f;
            recoil = 4f;
            shake = 3f;
            shootY = 14f;
            shootSound = Sounds.shootSpectre;
            coolant = consumeCoolant(0.3f);
            ammo(tungstenCarbide, new BasicBulletType(4.5f, 600f){{
                pierce = true;
                pierceCap = 3;
                pierceBuilding = false;
                collidesAir = false;
                width = 13f;
                height = 24f;
                lifetime = 56f;
                knockback = 2.5f;
                frontColor = Color.valueOf("c8ccd8");
                backColor = Color.valueOf("50525e");
                trailLength = 8;
                trailWidth = 2.6f;
                trailColor = Color.valueOf("50525e");
                hitEffect = Fx.hitBulletBig;
                shootEffect = Fx.shootBig;
                smokeEffect = Fx.shootBigSmoke;
            }});
            shootEffect = Fx.shootBig;
            smokeEffect = Fx.shootBigSmoke;
            ammoUseEffect = Fx.casing3;
            shake = Math.max(shake, 3f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.ripple;
    }

    @Override
    public Content menuAfter(){
        return Blocks.ripple;
    }
}
