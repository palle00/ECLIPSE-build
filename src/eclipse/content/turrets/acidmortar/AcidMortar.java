package eclipse.content.turrets.acidmortar;

import arc.math.*;
import eclipse.content.turrets.*;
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

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class AcidMortar extends BlockDefinition{
    public static Block acidMortar;

    public AcidMortar(){
        name = "Acid Mortar";
        description = "Lobs shells of acid over long range. The blast etches armour, and the acid pools where it lands, corroding every ground unit that wades through. Chemical-grade lining: its own acid does not corrode it. Ground targets only.";
        wiki = """
            Lobs acid shells over long range at ground targets. The blast etches armor, and the acid pools where it lands, corroding units that wade through. Feed it an acid through polymer conduits.
            """;
    }

    @Override
    public Block create(){
        return acidMortar = new LiquidTurret("acid-mortar"){{
            drawer = new DrawTurret(){{
                parts.add(new RegionPart("-tube"){{ progress = PartProgress.recoil.curve(Interp.smooth); moveY = -3.2f; }});
            }};
            requirements(Category.turret, with(Items.titanium, 60, Items.metaglass, 40, Items.graphite, 40, polyethylene, 20, pressureCasing, 6, titaniumGear, 6));
            size = 2;
            health = 900;
            range = 260f;
            minRange = 40f;
            reload = 90f;
            targetAir = false;
            rotateSpeed = 2.5f;
            recoil = 2f;
            shootY = 10f;
            liquidCapacity = 40f;
            inaccuracy = 3f;
            velocityRnd = 0.15f;
            shootSound = Sounds.shootArtillerySap;
            ammo(
                acidicWaste, acidShell(acidicWaste, 15f, 1), //the leaching byproducts: weaker, but free
                spentPickleLiquor, acidShell(spentPickleLiquor, 16f, 1),
                spentSulfuricAcid, acidShell(spentSulfuricAcid, 18f, 1),
                hydrochloricAcid, acidShell(hydrochloricAcid, 22f, 1),
                sulfuricAcid, acidShell(sulfuricAcid, 26f, 1),
                nitricAcid, acidShell(nitricAcid, 30f, 1),
                aquaRegia, acidShell(aquaRegia, 41f, 2)
            );
            shootEffect = Fx.shootSmokeSquare;
            smokeEffect = Fx.shootBigSmoke;
            ammoUseEffect = Fx.none;
            shake = Math.max(shake, 2f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.wave;
    }

    @Override
    public Content menuAfter(){
        return Blocks.wave;
    }

    /** Artillery shell full of acid: its blast etches armour, and it leaves corrosive pools (the acid's own status) where it lands. */
    static BulletType acidShell(Liquid acid, float splash, int pool){
        return new ArtilleryBulletType(2.6f, 0f){{
            splashDamage = splash;
            splashDamageRadius = 24f;
            lifetime = 100f;
            width = height = 12f;
            frontColor = acid.color;
            backColor = acid.color.cpy().mul(0.7f);
            status = Munitions.etched;
            statusDuration = 60f * 6f;
            hitEffect = Fx.sapExplosion;
            ammoMultiplier = 0.1f; //10 units of acid per shell
            puddleLiquid = acid;
            puddles = pool == 1 ? 6 : 10;
            puddleRange = pool == 1 ? 14f : 20f;
            puddleAmount = 30f;
        }};
    }
}
