package eclipse.content.support.worldengine;

import eclipse.content.machines.fusionreactor.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.gold.Gold.*;
import static eclipse.content.materials.lithium.Lithium.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.nuclear.Nuclear.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.preciousmetals.PreciousMetals.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static mindustry.type.ItemStack.*;

public class WorldEngineDefinition extends BlockDefinition{
    public static Block worldEngine;

    public WorldEngineDefinition(){
        name = "World Engine";
        description = "The ultimate ECLIPSE project. After the frame is built, complete it in six stages (Foundation, Energy Core, Chemistry, Control, Confinement, Activation), each fed with a different industry's output. It only accepts what the current stage needs. Once online it gives 300,000 power/s, stores 5,000,000 power, adds 15% of your other generators' power and overdrives everything within 40 blocks.";
        wiki = """
            The ultimate ECLIPSE project. Build the frame, then complete it in six stages (Foundation, Energy Core, Chemistry, Control, Confinement, Activation). Each stage needs large deliveries from a different industry and only accepts what the stage still needs; Chemistry needs the 1.2 chemistry's PVC, gold and palladium; Confinement needs the fusion industry's deuterium. Tap it to see what is missing. Once online:
            - [accent]300,000 power/s[].
            - [accent]A store of 5,000,000 power[]: it keeps what the grid doesn't use and gives it back when the grid runs short, before the grid's own batteries.
            - [accent]Uplink[]: it also makes 15% of everything your other generators on the map produce. That power comes out of the World Engine, so link your grids to it. Only one World Engine per team gives it.
            - [accent]Overdrive field[]: buildings within 40 blocks work 50% faster, like an overdrive projector (boosts don't stack).
            """;
    }

    @Override
    public Block create(){
        return worldEngine = new WorldEngine("world-engine"){{
            requirements(Category.power, with(Items.titanium, 4000, Items.silicon, 3000, superalloyFrame, 200, superconductor, 100, Items.thorium, 2000, Items.surgeAlloy, 500));
            size = 6;
            health = 24000;
            powerProduction = 5000f; //300,000 power per second once online
            stages = new Stage[]{
                new Stage("foundation", with(superalloyFrame, 600, pressureCasing, 800, carbonComposite, 800, Items.titanium, 8000)),
                new Stage("energy", with(aetherite, 600, superconductor, 400, lithium, 1200), new LiquidStack(liquidNitrogen, 4000f)),
                new Stage("chemistry", with(pvc, 2000, epoxyResin, 1000, gold, 400, palladium, 100), new LiquidStack(sulfuricAcid, 4000f)),
                new Stage("control", with(controlUnit, 300, precisionComponent, 600, microchip, 1600, circuitBoard, 1200)),
                new Stage("confinement", with(superconductingMotor, 120, tungstenCarbide, 1500, superconductor, 400), new LiquidStack(deuterium, 6000f)),
                new Stage("activation", with(experimentalCore, 100, surgeSuperalloy, 800, Items.phaseFabric, 1200, superconductor, 400))
            };
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return FusionReactor.fusionReactor;
    }

    @Override
    public Content menuAfter(){
        return FusionReactor.fusionReactor;
    }
}
