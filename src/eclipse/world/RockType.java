package eclipse.world;

import arc.*;
import arc.graphics.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.planets.hive.*;
import eclipse.content.planets.ironhold.*;
import eclipse.content.planets.tide.*;
import mindustry.content.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.fluorine.Fluorine.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.propellants.Propellants.*;
import static eclipse.content.materials.water.Water.*;

/**
 * What a natural wall is made of. Decides which liquids dissolve it for a boring machine, how long that takes compared
 * with ordinary rock, and what is left over.
 */
public enum RockType{
    soluble("8fd3ff", 0.5f), acid("f0915a", 1f), carbon("a88be0", 1f), silicate("d9d2bd", 1.5f), hard("ff7fa8", 2.5f);

    /** Every liquid that dissolves some rock. Boring machines remember theirs by its place in this list: add new ones at the end. */
    public static Liquid[] reagents;

    /** Marks this rock on a planned route. */
    public final Color color;
    /** The time dissolving takes is multiplied by this. */
    public final float time;
    /** Any one of these dissolves it. */
    public Liquid[] dissolvedBy;
    public Liquid waste;
    /** Its natural walls. Whatever is in no list, such as the walls of other mods, is silicate. */
    ObjectSet<Block> walls = new ObjectSet<>();

    RockType(String color, float time){
        this.color = Color.valueOf(color);
        this.time = time;
    }

    /** Call once the materials and the planets' terrain exist. */
    static void load(){
        reagents = new Liquid[]{Liquids.water, brine, hydrochloricAcid, sulfuricAcid, hydrogenPeroxide, nitricAcid, sodiumHydroxide, hydrogenFluoride};

        soluble.set(wastewater, Liquids.water, brine).walls.addAll(Blocks.snowWall, Blocks.iceWall, Blocks.redIceWall, Blocks.saltWall,
            Blocks.shaleWall, Blocks.duneWall, Blocks.sandWall, Blocks.dirtWall, TidePlanet.tideSandstoneWall);
        acid.set(acidicWaste, hydrochloricAcid, sulfuricAcid).walls.addAll(Blocks.ferricStoneWall, Blocks.redStoneWall, Blocks.yellowStoneWall,
            Blocks.regolithWall, TidePlanet.tideCoralWall, IronholdPlanet.ironholdScrapWall);
        carbon.set(wastewater, hydrogenPeroxide, nitricAcid).walls.addAll(Blocks.carbonWall, Blocks.graphiticWall, Blocks.arkyicWall,
            Blocks.sporeWall, HivePlanet.hiveFleshWall, HivePlanet.hiveChitinWall);
        silicate.set(wastewater, sodiumHydroxide);
        hard.set(acidicWaste, hydrogenFluoride).walls.addAll(Blocks.beryllicStoneWall, Blocks.redDiamondWall);
    }

    RockType set(Liquid waste, Liquid... dissolvedBy){
        this.waste = waste;
        this.dissolvedBy = dissolvedBy;
        return this;
    }

    public static RockType of(Block wall){
        for(RockType type : values()) if(type.walls.contains(wall)) return type;
        return silicate;
    }

    /** The rock this liquid dissolves, or null. */
    public static @Nullable RockType dissolvedBy(@Nullable Liquid liquid){
        for(RockType type : values()) if(Structs.contains(type.dissolvedBy, liquid)) return type;
        return null;
    }

    public String localized(){
        return Core.bundle.get("eclipse-rock." + name());
    }
}
