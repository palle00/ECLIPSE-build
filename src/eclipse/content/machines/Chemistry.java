package eclipse.content.machines;

import arc.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.augments.*;
import eclipse.ui.*;
import mindustry.entities.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.ctype.*;
import mindustry.ui.*;

/**
 * The chemistry mechanics ECLIPSE's machines share ({@link ChemicalReactor}, and {@link RecipeCrafter} recipes that use them):
 * <ul>
 * <li>pressure: built up with power before the reaction runs, lost slowly while idle; Pressure Stabilizer modules speed both;</li>
 * <li>catalyst: an item that must be in the machine, used up once every so many crafts (leaving a spent catalyst, if the
 * recipe names one); Catalyst Optimizer modules make it last;</li>
 * <li>waste recovery: Waste Recovery modules turn part of the waste a machine makes back into the acid it consumes;</li>
 * <li>leaks: a toxic gas vented because nothing takes it shows as coloured puffs at the machine and in its status.</li>
 * </ul>
 */
public class Chemistry{
    /** Gases that show leak feedback when vented (their families add them). */
    public static final ObjectSet<Liquid> toxicGases = new ObjectSet<>();

    /** Puffs of the leaking gas's colour rising from the machine. */
    public static final Effect leakEffect = new Effect(80f, e -> {
        Draw.color(e.color, 0.65f * e.fout());
        Angles.randLenVectors(e.id, 3, 3f + e.fin() * 9f, (x, y) -> Fill.circle(e.x + x, e.y + y + e.fin() * 5f, 0.8f + e.fin() * 2.4f));
        Draw.reset();
    });

    public static void markToxic(Liquid... gases){
        toxicGases.addAll(gases);
    }

    public static boolean toxic(Liquid liquid){
        return toxicGases.contains(liquid);
    }

    /** Wastes and spent catalysts (their families add them): what a recipe takes them to make counts as recovered. */
    public static final ObjectSet<UnlockableContent> wastes = new ObjectSet<>();

    public static void markWaste(UnlockableContent... content){
        wastes.addAll(content);
    }

    public static boolean waste(UnlockableContent c){
        return wastes.contains(c);
    }

    /** A machine is venting a toxic gas this tick: puffs now and then, and a quiet hiss if the Leak sound setting is on. */
    public static void leak(Building b, Liquid gas){
        if(Mathf.chanceDelta(0.08f)) leakEffect.at(b.x + Mathf.range(b.block.size * 3f), b.y + Mathf.range(b.block.size * 3f), gas.color);
        if(EclipseSettings.leakSound.on() && Mathf.chanceDelta(0.004f)) Sounds.loopSteam.at(b.x, b.y, 1f, 0.2f);
    }
    /** A machine type with these mechanics. */
    public interface Machine{
        boolean usesPressure();

        boolean usesCatalyst();

        /** Some reaction makes waste a Waste Recovery module can turn back into its acid. */
        boolean makesWaste();
    }

    /** A machine of that type, running. */
    public interface Build{
        /** Pressure built up (0-1). */
        float pressure();

        /** Pressure the current reaction needs before it runs (0: none). */
        float pressureNeeded();

        /** The catalyst the current reaction needs, or null. */
        @Nullable Item catalyst();

        int craftsPerCatalyst();

        /** Crafts done on the catalyst in use. */
        int catalystUses();

        /** The reaction can't run: its catalyst isn't in the machine. */
        boolean catalystMissing();
    }

    /** Pressure after one update: built up with power while the machine wants to run, otherwise lost. */
    public static float pressure(Building b, float pressure, boolean running, float pressurizeSpeed, float depressurizeSpeed){
        //Pressure Stabilizer modules: faster pressurizing, slower pressure loss
        float stabilizer = 1f + Augmentation.effects(b).pressure;
        float powered = b.power == null ? 1f : b.power.status;
        if(running && powered > 0f) return Math.min(pressure + pressurizeSpeed * stabilizer * powered * b.delta(), 1f);
        return Math.max(pressure - depressurizeSpeed / stabilizer * b.delta(), 0f);
    }

    /**
     * One craft done on the catalyst: the new use count, taking one catalyst out when its life is used up. A worn-out
     * catalyst becomes {@code spent} when the recipe names one: it stays in the machine (for an unloader to take out) up
     * to its item capacity, and beyond that is thrown away, so it never jams the product belt or stops the machine.
     */
    public static int useCatalyst(Building b, Item catalyst, @Nullable Item spent, int uses, int craftsPerCatalyst){
        //Catalyst Optimizer modules: more crafts per catalyst
        int life = Math.round(craftsPerCatalyst * (1f + Augmentation.effects(b).catalystLife));
        if(++uses < life) return uses;
        b.items.remove(catalyst, 1);
        if(spent != null && b.items.get(spent) < b.block.itemCapacity) b.items.add(spent, 1);
        return 0;
    }

    /** Crafts left on the catalysts in the machine (0 without a catalyst). */
    public static int craftsLeft(Building b){
        Build c = (Build)b;
        Item catalyst = c.catalyst();
        return catalyst == null ? 0 : Math.max(b.items.get(catalyst) * c.craftsPerCatalyst() - c.catalystUses(), 0);
    }

    /**
     * Waste Recovery: of {@code amount} of a liquid the machine just made, the part its modules turn back into the acid it
     * consumes (when the liquid is waste). Returns what is left to output.
     */
    public static float recoverWaste(Building b, Liquid liquid, float amount, @Nullable Liquid acid){
        if(acid == null || !AugmentationCoupler.wasteLiquids.contains(liquid)) return amount;
        float fraction = Augmentation.effects(b).wasteRecovery;
        float recovered = Math.min(amount * fraction, b.block.liquidCapacity - b.liquids.get(acid));
        if(recovered <= 0f) return amount;
        b.liquids.add(acid, recovered);
        return amount - recovered;
    }

    public static Bar pressureBar(Building b){
        Build c = (Build)b;
        return new Bar(
            () -> Core.bundle.format("bar.eclipse-pressure", (int)(c.pressure() * 100)),
            () -> c.pressureNeeded() > 0f && c.pressure() >= c.pressureNeeded() ? Pal.accent : Pal.lightOrange,
            c::pressure);
    }

    public static Bar catalystBar(Building b){
        Build c = (Build)b;
        return new Bar(
            () -> c.catalyst() == null ? "" : c.catalyst().localizedName + " " + b.items.get(c.catalyst()),
            () -> Pal.items,
            () -> c.catalyst() == null || !b.items.has(c.catalyst()) ? 0f : 1f - c.catalystUses() / (float)c.craftsPerCatalyst());
    }
}
