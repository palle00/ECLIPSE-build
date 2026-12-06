package eclipse.content.turrets.orbitalweaponsplatform;

import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.propellants.Propellants.*;
import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static mindustry.type.ItemStack.*;

public class OrbitalWeaponsPlatform extends BlockDefinition{
    public static Block orbitalPlatform;

    public OrbitalWeaponsPlatform(){
        name = "Orbital Weapons Platform";
        description = "Tap it, then tap any spot within 150 blocks to set a target. Charges for two minutes on power with propellant piped in (four without), then spends superconductors, aetherite and blast compound on one strike: a warning marks the target, and three seconds later everything enemy in a 10-block radius takes 3000 damage.";
        wiki = """
            Tap it, then tap a spot within 150 blocks. It charges for two minutes, then spends superconductors, aetherite and blast compound on one strike: a red warning marks the target, and three seconds later all enemies within 10 blocks take 3000 damage. Your own buildings are safe.

            [accent]Propellant[] speeds up the charge. Pipe in one of these and it burns the fastest it has while it charges:
            - [accent]Hydrazine and dinitrogen tetroxide[]: 1.5x (80 seconds).
            - [accent]Hydrogen peroxide[]: 1.25x.
            - [accent]Reformate and oxygen[]: 1x (two minutes).
            Without propellant it still charges, at half speed (four minutes).
            """;
    }

    @Override
    public Block create(){
        return orbitalPlatform = new OrbitalPlatform("orbital-weapons-platform"){{
            requirements(Category.turret, with(Items.phaseFabric, 200, surgeSuperalloy, 300, carbonComposite, 150, experimentalCore, 15, aetherite, 100, emitter, 20));
            size = 5;
            health = 6000;
            consumePower(25f);
            consumeItems(with(superconductor, 10, aetherite, 5, Items.blastCompound, 40));
            propellants.add(
                new Propellant(1.5f, LiquidStack.with(hydrazine, 4f / 60f, dinitrogenTetroxide, 4f / 60f)),
                new Propellant(1.25f, LiquidStack.with(hydrogenPeroxide, 6f / 60f)),
                new Propellant(1f, LiquidStack.with(reformate, 4f / 60f, oxygen, 6f / 60f)));
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.foreshadow;
    }

    @Override
    public Content menuAfter(){
        return Blocks.foreshadow;
    }
}
