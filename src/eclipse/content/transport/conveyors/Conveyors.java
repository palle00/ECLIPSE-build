package eclipse.content.transport.conveyors;

import arc.util.*;
import arc.util.io.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.distribution.*;
import mindustry.world.meta.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.chromium.Chromium.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

/**
 * Fast conveyor tiers after the vanilla armored conveyor, one per material, and two tiers of junction, bridge conveyor and
 * phase conveyor to go with them: chromium (40 items/s) for the chromium and superalloy belts, carbide (60 items/s) for
 * the carbide and surge belts.
 */
public class Conveyors extends ContentFamily{
    public static Block aluminiumConveyor, chromiumConveyor, superalloyConveyor, carbideConveyor, surgeConveyor;
    public static Block chromiumJunction, carbideJunction, chromiumBridgeConveyor, carbideBridgeConveyor, chromiumPhaseConveyor, carbidePhaseConveyor;

    public Conveyors(){
        text("aluminium-conveyor", "Aluminium Conveyor",
            "A light, fast belt. Moves 20 items per second.", """
            A belt for 20 items per second, the first ECLIPSE belt.
            """);
        text("chromium-conveyor", "Chromium Conveyor",
            "A hardened belt. Moves 30 items per second.", """
            A belt for 30 items per second.
            """);
        text("superalloy-conveyor", "Superalloy Conveyor",
            "A high-speed belt. Moves 40 items per second.", """
            A belt for 40 items per second.
            """);
        text("carbide-conveyor", "Carbide Conveyor",
            "A very high-speed belt on tungsten carbide rollers. Moves 50 items per second.", """
            A belt for 50 items per second.
            """);
        text("surge-conveyor", "Surge Conveyor",
            "The fastest belt. Moves 60 items per second.\nVanilla junctions and bridges are slower; use the carbide ones.", """
            The fastest belt, 60 items per second. Vanilla junctions and bridges are slower: cross and bridge it with the Carbide Junction and Carbide Bridge Conveyor.
            """);
        text("chromium-junction", "Chromium Junction",
            "A junction for 40 items per second in each direction.", """
            A junction for the chromium and superalloy belts: 40 items per second each way. The vanilla junction manages 20.
            """);
        text("carbide-junction", "Carbide Junction",
            "A junction for 60 items per second in each direction.", """
            A junction for the carbide and surge belts: 60 items per second each way.
            """);
        text("chromium-bridge-conveyor", "Chromium Bridge Conveyor",
            "A bridge conveyor for 40 items per second. Range 4.", """
            A bridge for the chromium and superalloy belts: 40 items per second over up to 3 tiles. The vanilla bridge conveyor manages 20.
            """);
        text("carbide-bridge-conveyor", "Carbide Bridge Conveyor",
            "A bridge conveyor for 60 items per second. Range 4.", """
            A bridge for the carbide and surge belts: 60 items per second over up to 3 tiles.
            """);
        text("chromium-phase-conveyor", "Chromium Phase Conveyor",
            "A phase conveyor for 40 items per second. Range 12. Needs power.", """
            A long-range bridge for 40 items per second over up to 11 tiles. Needs power. The vanilla phase conveyor manages 30.
            """);
        text("carbide-phase-conveyor", "Carbide Phase Conveyor",
            "A phase conveyor for 60 items per second. Range 12. Needs power.", """
            A long-range bridge for 60 items per second over up to 11 tiles. Needs power.
            """);
    }

    @Override
    public void create(){
        chromiumJunction = junction("chromium-junction", 40f, 60, with(chromium, 2, Items.titanium, 2, Items.copper, 3));
        carbideJunction = junction("carbide-junction", 60f, 80, with(tungstenCarbide, 2, chromium, 2, Items.copper, 3));

        chromiumBridgeConveyor = bridge("chromium-bridge-conveyor", 40f, with(chromium, 6, Items.titanium, 6, Items.lead, 6));
        carbideBridgeConveyor = bridge("carbide-bridge-conveyor", 60f, with(tungstenCarbide, 6, chromium, 6, Items.lead, 6));

        chromiumPhaseConveyor = phase("chromium-phase-conveyor", 40f, with(Items.phaseFabric, 5, Items.silicon, 7, chromium, 10, Items.graphite, 10));
        carbidePhaseConveyor = phase("carbide-phase-conveyor", 60f, with(Items.phaseFabric, 5, Items.silicon, 7, tungstenCarbide, 10, chromium, 10));

        aluminiumConveyor = conveyor("aluminium-conveyor", 20f, 70, with(aluminium, 1, Items.titanium, 1, copperGear, 1), null, null);

        chromiumConveyor = conveyor("chromium-conveyor", 30f, 80, with(chromium, 1, aluminium, 1, Items.titanium, 1, titaniumGear, 1), chromiumJunction, chromiumBridgeConveyor);

        superalloyConveyor = conveyor("superalloy-conveyor", 40f, 95, with(superalloy, 1, aluminium, 1, titaniumGear, 1), chromiumJunction, chromiumBridgeConveyor);

        carbideConveyor = conveyor("carbide-conveyor", 50f, 110, with(tungstenCarbide, 1, superalloy, 1, polyethylene, 1, industrialBearing, 1), carbideJunction, carbideBridgeConveyor);

        surgeConveyor = conveyor("surge-conveyor", 60f, 130, with(surgeSuperalloy, 1, tungstenCarbide, 1, industrialBearing, 1), carbideJunction, carbideBridgeConveyor);

        patchVanilla();
    }

    @Override
    public void research(Research r){
        r.after(Blocks.titaniumConveyor, aluminiumConveyor);
        r.after(aluminiumConveyor, chromiumConveyor);
        r.after(chromiumConveyor, superalloyConveyor);
        r.after(superalloyConveyor, carbideConveyor);
        r.after(carbideConveyor, surgeConveyor);

        r.after(chromiumConveyor, chromiumJunction);
        r.after(chromiumConveyor, chromiumBridgeConveyor);
        r.after(carbideConveyor, carbideJunction);
        r.after(carbideConveyor, carbideBridgeConveyor);
        r.after(Blocks.phaseConveyor, chromiumPhaseConveyor);
        r.after(chromiumPhaseConveyor, carbidePhaseConveyor);
    }

    @Override
    public void menu(Menu m){
        m.after(Blocks.armoredConveyor, aluminiumConveyor);
        m.after(aluminiumConveyor, chromiumConveyor);
        m.after(chromiumConveyor, superalloyConveyor);
        m.after(superalloyConveyor, carbideConveyor);
        m.after(carbideConveyor, surgeConveyor);

        m.after(Blocks.junction, chromiumJunction, carbideJunction);
        m.after(Blocks.itemBridge, chromiumBridgeConveyor, carbideBridgeConveyor);
        m.after(Blocks.phaseConveyor, chromiumPhaseConveyor, carbidePhaseConveyor);
    }

    /** FastConveyor makes throughput exactly proportional to speed. */
    //parameters must not share names with Block fields (requirements, health), or the initializers assign fields to themselves
    static Block conveyor(String name, float itemsPerSecond, int hp, ItemStack[] cost, Block junction, Block bridge){
        return new FastConveyor(name){{
            requirements(Category.distribution, cost);
            health = hp;
            speed = speedFor(itemsPerSecond);
            displayedSpeed = itemsPerSecond;
            //what dragging the belt across another belt or a gap places; null keeps the vanilla junction and bridge
            junctionReplacement = junction;
            bridgeReplacement = bridge;
        }};
    }

    /**
     * A junction holds up to {@code capacity} items per direction and lets at most one through per tick. Measured, each
     * item spends speed + 1 ticks inside (the hand-on takes a tick), so capacity * 60 / (speed + 1) items/s, at most 60.
     */
    static Block junction(String name, float itemsPerSecond, int hp, ItemStack[] cost){
        return new Junction(name){{
            requirements(Category.distribution, cost);
            health = hp;
            speed = 5f;
            capacity = Math.round(itemsPerSecond * (speed + 1f) / 60f);
            displayedSpeed = itemsPerSecond;
            buildCostMultiplier = Blocks.junction.buildCostMultiplier;
        }};
    }

    /** An unbuffered bridge hands on one item every transportTime ticks, counting fractions, so 60 / transportTime items/s. */
    static Block bridge(String name, float itemsPerSecond, ItemStack[] cost){
        ItemBridge vanilla = (ItemBridge)Blocks.itemBridge;
        return new RatedItemBridge(name, itemsPerSecond){{
            requirements(Category.distribution, cost);
            range = vanilla.range;
            fadeIn = moveArrows = false;
            arrowSpacing = vanilla.arrowSpacing;
            hasPower = false;
        }};
    }

    static Block phase(String name, float itemsPerSecond, ItemStack[] cost){
        ItemBridge vanilla = (ItemBridge)Blocks.phaseConveyor;
        return new RatedItemBridge(name, itemsPerSecond){{
            requirements(Category.distribution, cost);
            range = vanilla.range;
            arrowPeriod = vanilla.arrowPeriod;
            arrowTimeScl = vanilla.arrowTimeScl;
            pulse = true;
            envEnabled = vanilla.envEnabled;
            hasPower = true;
            consumePower(0.3f); //as the vanilla phase conveyor, whose consumers are only resolved at init
        }};
    }

    /**
     * The vanilla junction (about 13 items/s) and bridge conveyor (about 11) would choke even the aluminium belt, the first
     * ECLIPSE tier; bring both up to its 20 items/s. Faster belts need the chromium and carbide tiers.
     */
    static void patchVanilla(){
        Junction junction = (Junction)Blocks.junction;
        junction.speed = 60f * junction.capacity / 20f - 1f; //see junction(): an item spends speed + 1 ticks inside
        junction.displayedSpeed = 20f;

        BufferedItemBridge bridge = (BufferedItemBridge)Blocks.itemBridge;
        bridge.speed = 30f; //the buffer alone would pass about 35 items/s, so the timer below sets the rate
        bridge.displayedSpeed = 20f;
        //vanilla hands items on with a fixed 4-tick timer (15/s) that no setting reaches; its transport step reads that
        //timer through the building's time scale, so run just this step a third faster: 4 / 1.34 is just under 3 ticks, 20/s
        bridge.buildType = () -> bridge.new BufferedItemBridgeBuild(){
            @Override
            public void updateTransport(Building other){
                float scale = timeScale;
                timeScale = scale * 1.34f;
                super.updateTransport(other);
                timeScale = scale;
            }

            @Override
            public void read(Reads read, byte revision){
                super.read(read, revision);
                //up to 1.1.1 this bridge held 30 items; the game keeps that count from an old save and crashes past its own capacity
                ItemBuffer buffer = Reflect.get(BufferedItemBridge.BufferedItemBridgeBuild.class, this, "buffer");
                int count = Reflect.get(ItemBuffer.class, buffer, "index");
                if(count > bridge.bufferCapacity) Reflect.set(ItemBuffer.class, buffer, "index", bridge.bufferCapacity);
            }
        };
    }

    static class RatedItemBridge extends ItemBridge{
        final float rate;

        RatedItemBridge(String name, float itemsPerSecond){
            super(name);
            rate = itemsPerSecond;
            transportTime = 60f / itemsPerSecond;
        }

        @Override
        public void setStats(){
            super.setStats();
            stats.add(Stat.itemsMoved, rate, StatUnit.itemsSecond);
        }
    }
}
