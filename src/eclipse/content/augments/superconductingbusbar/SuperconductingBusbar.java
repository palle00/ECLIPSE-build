package eclipse.content.augments.superconductingbusbar;

import arc.util.*;
import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.experimentalaugmentationfacility.*;
import eclipse.content.machines.*;
import eclipse.defs.*;
import mindustry.world.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.gold.Gold.*;
import static eclipse.content.materials.preciousmetals.PreciousMetals.*;
import static mindustry.type.ItemStack.*;

public class SuperconductingBusbar extends ModuleFamily{
    public static AugmentModule superconductingBusbar;

    /** Machines with a liquid nitrogen (cryogen) input: fixed machines through ConsumeCryogen, universal machines through a recipe. */
    public static final Fit cryogenic = new Fit("cryogenic", (Block b) -> b instanceof RecipeCrafter rc ? rc.recipes.contains(r -> r.usesLiquid(liquidNitrogen))
        : Structs.contains(b.consumers, c -> c instanceof ConsumeCryogen));

    public SuperconductingBusbar(){
        text("superconducting-busbar", "Superconducting Busbar",
            "[purple]Legendary.[] A room-temperature superconductor: the machine needs no liquid nitrogen and draws 20% less power. One per machine.");
        wiki = """
            Legendary: gold, iridium and aetherite around superconductor, a busbar that superconducts without cooling. Coupled to the Fusion Reactor, the Chemical Synthesis Complex or an Assembler making superconducting motors, the machine needs no liquid nitrogen at all, and it draws 20% less power. The whole cryogenic line behind it can go.
            """;
    }

    @Override
    public void create(){
        superconductingBusbar = module("superconducting-busbar", ModuleCategory.legendary, 4, 2f, 3600f,
            with(gold, 20, iridium, 10, aetherite, 15, superconductor, 20),
            m -> { m.cryoFree = true; m.powerReduction = 0.2f; m.legendary = true; m.fit = cryogenic; });
    }

    @Override
    public void research(Research r){
        r.after(ExperimentalAugmentationFacility.experimentalFacility, superconductingBusbar);
    }
}
