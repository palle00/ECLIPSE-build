package eclipse.content.machines;

import arc.*;
import arc.util.*;
import arc.util.io.*;
import eclipse.content.augments.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.blocks.production.*;
import mindustry.world.meta.*;

/**
 * A crafter with two optional chemical-engineering mechanics:
 * <ul>
 * <li>Catalyst: an item held in the inventory that enables the reaction and is only used up
 * once every {@link #craftsPerCatalyst} crafts (deterministic, so it stays in sync in multiplayer).</li>
 * <li>Pressure: the reactor must pressurize to {@link #pressureRequired} using power before it
 * produces anything, and slowly loses pressure while it is idle.</li>
 * </ul>
 */
public class ChemicalReactor extends GenericCrafter implements Chemistry.Machine{
    public static final Stat
        catalystStat = new Stat("eclipse-catalyst", StatCat.crafting),
        pressureStat = new Stat("eclipse-pressure", StatCat.crafting);

    public @Nullable Item catalyst;
    public int craftsPerCatalyst = 10;
    /** What a worn-out catalyst leaves as (null: nothing). */
    public @Nullable Item spentCatalyst;
    /** If true, the reactor also runs without the catalyst; with it, it runs {@link #catalystBoost} times faster. */
    public boolean catalystOptional = false;
    public float catalystBoost = 1f;

    /** Operating pressure as a fraction of maximum; 0 disables the mechanic. */
    public float pressureRequired = 0f;
    /** Pressure gained per tick at full power / lost per tick while idle. */
    public float pressurizeSpeed = 1f / 300f, depressurizeSpeed = 1f / 600f;
    /** The acid it consumes, which Waste Recovery modules give back (set in init). */
    public @Nullable Liquid acid;

    public ChemicalReactor(String name){
        super(name);
    }

    @Override
    public void init(){
        if(catalyst != null) hasItems = true;
        super.init();
        acid = AugmentationCoupler.consumedAcid(this);
    }

    @Override
    public boolean usesPressure(){
        return pressureRequired > 0f;
    }

    @Override
    public boolean usesCatalyst(){
        return catalyst != null;
    }

    @Override
    public boolean makesWaste(){
        return outputLiquids != null && Structs.contains(outputLiquids, s -> AugmentationCoupler.wasteLiquids.contains(s.liquid));
    }

    @Override
    public void setStats(){
        super.setStats();
        if(catalyst != null){
            String extra = catalystOptional ? " " + Core.bundle.format("stat.eclipse-catalyst-optional", Strings.autoFixed(catalystBoost, 1)) : "";
            stats.add(catalystStat, StatValues.string("@ @ [lightgray]" + Core.bundle.format("stat.eclipse-catalyst-life", craftsPerCatalyst) + extra,
                catalyst.emoji(), catalyst.localizedName));
        }
        if(pressureRequired > 0f){
            stats.add(pressureStat, StatValues.string(Core.bundle.format("stat.eclipse-pressure-value",
                (int)(pressureRequired * 100), Strings.autoFixed(pressureRequired / pressurizeSpeed / 60f, 1))));
        }
    }

    @Override
    public void setBars(){
        super.setBars();
        if(usesPressure()) addBar("eclipse-pressure", Chemistry::pressureBar);
        if(usesCatalyst()) addBar("eclipse-catalyst", Chemistry::catalystBar);
    }

    public class ReactorBuild extends GenericCrafterBuild implements Chemistry.Build{
        public float pressure;
        public int catalystUses;

        @Override
        public float pressure(){
            return pressure;
        }

        @Override
        public float pressureNeeded(){
            return pressureRequired;
        }

        @Override
        public @Nullable Item catalyst(){
            return catalyst;
        }

        @Override
        public int craftsPerCatalyst(){
            return craftsPerCatalyst;
        }

        @Override
        public int catalystUses(){
            return catalystUses;
        }

        @Override
        public boolean catalystMissing(){
            return !catalystSatisfied();
        }

        public boolean hasCatalyst(){
            return catalyst == null || items.has(catalyst);
        }

        /** Whether the reaction may run at all; an optional catalyst only changes the speed. */
        public boolean catalystSatisfied(){
            return catalystOptional || hasCatalyst();
        }

        @Override
        public boolean acceptItem(Building source, Item item){
            if(item == catalyst) return items.get(item) < itemCapacity;
            return super.acceptItem(source, item);
        }

        @Override
        public boolean shouldConsume(){
            return super.shouldConsume() && catalystSatisfied();
        }

        @Override
        public void updateTile(){
            if(usesPressure()) pressure = Chemistry.pressure(this, pressure, enabled && shouldConsume(), pressurizeSpeed, depressurizeSpeed);
            super.updateTile();
        }

        @Override
        public float efficiencyScale(){
            if(pressure < pressureRequired) return 0f;
            float boost = catalyst != null && catalystOptional && items.has(catalyst) ? catalystBoost : 1f;
            return super.efficiencyScale() * boost;
        }

        @Override
        public void craft(){
            super.craft();
            if(catalyst != null && items.has(catalyst)) catalystUses = Chemistry.useCatalyst(this, catalyst, spentCatalyst, catalystUses, craftsPerCatalyst);
        }

        @Override
        public void dumpOutputs(){
            super.dumpOutputs();
            if(spentCatalyst != null) dump(spentCatalyst);
        }

        /** Waste Recovery modules: part of each batch of waste is turned back into the acid this reactor consumes. */
        @Override
        public void handleLiquid(Building source, Liquid liquid, float amount){
            if(source == this) amount = Chemistry.recoverWaste(this, liquid, amount, acid);
            super.handleLiquid(source, liquid, amount);
        }

        @Override
        public byte version(){
            return 1;
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.f(pressure);
            write.i(catalystUses);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            if(revision >= 1){
                pressure = read.f();
                catalystUses = read.i();
            }
        }
    }
}
