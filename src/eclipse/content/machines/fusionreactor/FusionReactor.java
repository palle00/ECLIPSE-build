package eclipse.content.machines.fusionreactor;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.power.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.lithium.Lithium.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.nuclear.Nuclear.*;
import static mindustry.type.ItemStack.*;

public class FusionReactor extends Machine{
    public static Block fusionReactor;

    public FusionReactor(){
        name = "Fusion Reactor";
        description = "A tokamak. Fuses deuterium with tritium bred from lithium, held by superconducting magnets cooled with liquid nitrogen. Needs power to ignite and warms up slowly, then gives an enormous amount of power. Explodes if destroyed while running.";
        kind = Kind.reactor;
        wiki = """
            Fuses deuterium with tritium that its lithium blanket breeds, for 27,000 power/s: 24,000 after what its magnets and plasma heating use. Like the Impact Reactor it needs power to start and warms up slowly; it cools down when deuterium, lithium or the liquid nitrogen for its superconducting magnets runs out. Deuterium comes from heavy water in the Electrolyzer. It explodes if destroyed while hot.
            """;
    }

    @Override
    public Block create(){
        return fusionReactor = new ImpactReactor("fusion-reactor"){{
            requirements(Category.power, with(superconductor, 120, superconductingMotor, 20, experimentalCore, 15, tungstenCarbide, 300,
                Items.surgeAlloy, 300, Items.thorium, 400));
            size = 5;
            health = 4000;
            itemCapacity = 20;
            liquidCapacity = 60f;
            powerProduction = 450f; //27,000/s at full warmup, 24,000/s after its own 3,000/s
            itemDuration = 180f;
            consumePower(50f);
            consumeItem(lithium, 1);
            consumeLiquid(deuterium, 2f / 60f);
            consume(new ConsumeCryogen(liquidNitrogen, 4f / 60f));
            explosionRadius = 26;
            explosionDamage = 2500 * 5;
            ambientSound = Sounds.loopPulse;
            ambientSoundVolume = 0.08f;
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawPlasma(){{ plasma1 = Color.valueOf("ff9ab6"); plasma2 = Color.valueOf("8fd0ff"); }}, new DrawDefault(),
                new DrawGlowRegion(){{ color = Color.valueOf("8ae4ff"); alpha = 0.8f; glowScale = 10f; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.impactReactor;
    }

    @Override
    public Content menuAfter(){
        return Blocks.impactReactor;
    }
}
