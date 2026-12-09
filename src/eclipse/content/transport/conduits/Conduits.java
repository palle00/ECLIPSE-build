package eclipse.content.transport.conduits;

import eclipse.defs.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.distribution.*;
import mindustry.world.blocks.liquid.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.chromium.Chromium.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static mindustry.type.ItemStack.*;

/**
 * Fast conduit tiers after the vanilla plated conduit, one per material, and two tiers of bridge conduit and phase conduit
 * to go with them: chromium (4800/s) for the chromium and superalloy conduits, carbide (6000/s) for the carbide and surge
 * ones. The vanilla liquid junction holds no liquid and passes it straight on, so it already keeps up with any conduit.
 */
public class Conduits extends ContentFamily{
    public static Block aluminiumConduit, chromiumConduit, superalloyConduit, carbideConduit, surgeConduit;
    public static Block chromiumBridgeConduit, carbideBridgeConduit, chromiumPhaseConduit, carbidePhaseConduit;

    public Conduits(){
        text("aluminium-conduit", "Aluminium Conduit",
            "A wide-bore conduit. Carries 3600 liquid per second (plated conduit: 3000). Corrosion-resistant.", """
            A wide conduit, 3600 liquid per second, and corrosion-resistant.
            """);
        text("chromium-conduit", "Chromium Conduit",
            "Carries 4200 liquid per second. Corrosion-resistant.", """
            4200 liquid per second, corrosion-resistant.
            """);
        text("superalloy-conduit", "Superalloy Conduit",
            "Carries 4800 liquid per second. Corrosion-resistant.", """
            4800 liquid per second, corrosion-resistant.
            """);
        text("carbide-conduit", "Carbide Conduit",
            "Carries 5400 liquid per second. Corrosion-resistant.", """
            5400 liquid per second, corrosion-resistant.
            """);
        text("surge-conduit", "Surge Conduit",
            "The highest-capacity conduit. Carries 6000 liquid per second. Corrosion-resistant.", """
            The highest-capacity conduit, 6000 liquid per second, corrosion-resistant.
            """);
        text("chromium-bridge-conduit", "Chromium Bridge Conduit",
            "A bridge conduit for 4800 liquid per second. Range 4.", """
            A bridge for the chromium and superalloy conduits: 4800 liquid per second over up to 3 tiles. The vanilla bridge conduit carries 3000.
            """);
        text("carbide-bridge-conduit", "Carbide Bridge Conduit",
            "A bridge conduit for 6000 liquid per second. Range 4.", """
            A bridge for the carbide and surge conduits: 6000 liquid per second over up to 3 tiles.
            """);
        text("chromium-phase-conduit", "Chromium Phase Conduit",
            "A phase conduit for 4800 liquid per second. Range 12. Needs power.", """
            A long-range bridge for 4800 liquid per second over up to 11 tiles. Needs power. The vanilla phase conduit carries 3000.
            """);
        text("carbide-phase-conduit", "Carbide Phase Conduit",
            "A phase conduit for 6000 liquid per second. Range 12. Needs power.", """
            A long-range bridge for 6000 liquid per second over up to 11 tiles. Needs power.
            """);
    }

    @Override
    public void create(){
        aluminiumConduit = conduit("aluminium-conduit", 3600f, 90, with(aluminium, 1, Items.metaglass, 1));

        chromiumConduit = conduit("chromium-conduit", 4200f, 110, with(chromium, 1, reinforcedGlass, 1));

        superalloyConduit = conduit("superalloy-conduit", 4800f, 140, with(superalloy, 1, reinforcedGlass, 1));

        carbideConduit = conduit("carbide-conduit", 5400f, 170, with(tungstenCarbide, 1, reinforcedGlass, 1));

        surgeConduit = conduit("surge-conduit", 6000f, 200, with(surgeSuperalloy, 1, reinforcedGlass, 1));

        chromiumBridgeConduit = bridge("chromium-bridge-conduit", 4800f, with(chromium, 4, reinforcedGlass, 8));
        carbideBridgeConduit = bridge("carbide-bridge-conduit", 6000f, with(tungstenCarbide, 4, reinforcedGlass, 8));
        chromiumPhaseConduit = phase("chromium-phase-conduit", 4800f, with(Items.phaseFabric, 5, Items.silicon, 7, reinforcedGlass, 20, chromium, 10));
        carbidePhaseConduit = phase("carbide-phase-conduit", 6000f, with(Items.phaseFabric, 5, Items.silicon, 7, reinforcedGlass, 20, tungstenCarbide, 10));
        ((Conduit)chromiumConduit).bridgeReplacement = ((Conduit)superalloyConduit).bridgeReplacement = chromiumBridgeConduit;
        ((Conduit)carbideConduit).bridgeReplacement = ((Conduit)surgeConduit).bridgeReplacement = carbideBridgeConduit;

        //in this game version both carry 6000/s, the most of any conduit; bring them down to the plated conduit's 3000/s
        Blocks.bridgeConduit.liquidCapacity = 3000f / 60f;
        Blocks.phaseConduit.liquidCapacity = 3000f / 60f;
    }

    @Override
    public void research(Research r){
        r.after(Blocks.platedConduit, aluminiumConduit);
        r.after(aluminiumConduit, chromiumConduit);
        r.after(chromiumConduit, superalloyConduit);
        r.after(superalloyConduit, carbideConduit);
        r.after(carbideConduit, surgeConduit);

        r.after(chromiumConduit, chromiumBridgeConduit);
        r.after(carbideConduit, carbideBridgeConduit);
        r.after(Blocks.phaseConduit, chromiumPhaseConduit);
        r.after(chromiumPhaseConduit, carbidePhaseConduit);
    }

    @Override
    public void menu(Menu m){
        m.after(Blocks.platedConduit, aluminiumConduit);
        m.after(aluminiumConduit, chromiumConduit);
        m.after(chromiumConduit, superalloyConduit);
        m.after(superalloyConduit, carbideConduit);
        m.after(carbideConduit, surgeConduit);

        m.after(Blocks.bridgeConduit, chromiumBridgeConduit, carbideBridgeConduit);
        m.after(Blocks.phaseConduit, chromiumPhaseConduit, carbidePhaseConduit);
    }

    /** Measured: a conduit moves up to its liquid capacity every tick, so flow/s = capacity * 60. */
    static Block conduit(String name, float perSecond, int hp, ItemStack[] cost){
        return new Conduit(name){{
            requirements(Category.liquid, cost);
            health = hp;
            liquidCapacity = perSecond / 60f;
            liquidPressure = 1.025f;
        }};
    }

    /** A liquid bridge moves up to its liquid capacity every tick, like a conduit. */
    static Block bridge(String name, float perSecond, ItemStack[] cost){
        ItemBridge vanilla = (ItemBridge)Blocks.bridgeConduit;
        return new LiquidBridge(name){{
            requirements(Category.liquid, cost);
            range = vanilla.range;
            fadeIn = moveArrows = false;
            arrowSpacing = vanilla.arrowSpacing;
            hasPower = false;
            liquidCapacity = perSecond / 60f;
        }};
    }

    static Block phase(String name, float perSecond, ItemStack[] cost){
        ItemBridge vanilla = (ItemBridge)Blocks.phaseConduit;
        return new LiquidBridge(name){{
            requirements(Category.liquid, cost);
            range = vanilla.range;
            arrowPeriod = vanilla.arrowPeriod;
            arrowTimeScl = vanilla.arrowTimeScl;
            pulse = true;
            canOverdrive = false;
            hasPower = true;
            consumePower(0.3f); //as the vanilla phase conduit
            liquidCapacity = perSecond / 60f;
        }};
    }
}
