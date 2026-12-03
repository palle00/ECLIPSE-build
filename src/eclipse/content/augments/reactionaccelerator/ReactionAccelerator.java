package eclipse.content.augments.reactionaccelerator;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.content.machines.basicmoduleassembler.*;
import eclipse.content.machines.experimentalaugmentationfacility.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.preciousmetals.PreciousMetals.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static mindustry.type.ItemStack.*;

public class ReactionAccelerator extends ModuleFamily{
    public static AugmentModule reactionAccelerator1, reactionAccelerator2, reactionAccelerator3, reactionAccelerator4;

    public ReactionAccelerator(){
        text("reaction-accelerator-1", "Reaction Accelerator I",
            "Chemical machines work 15% faster. Needs coolant in the coupler; colder coolants last longer.");
        text("reaction-accelerator-2", "Reaction Accelerator II",
            "Chemical machines work 30% faster. Needs coolant in the coupler; colder coolants last longer.");
        text("reaction-accelerator-3", "Reaction Accelerator III",
            "Chemical machines work 50% faster. Needs coolant in the coupler; colder coolants last longer.");
        text("reaction-accelerator-4", "Reaction Accelerator IV",
            "Experimental. Chemical machines work 70% faster. Needs a lot of coolant.");
        wiki = """
            Makes chemical machines work faster. It needs coolant in the coupler; colder coolants (chilled water, cryofluid, liquid nitrogen) last longer. Best in a Chemical Augmentation Interface with its big coolant tank.
            """;
    }

    @Override
    public void create(){
        reactionAccelerator1 = chemical("reaction-accelerator", 1, 0.3f, 360f, with(polyethylene, 10, Items.silicon, 15, Items.metaglass, 10), m -> {
            m.speedBonus = 0.15f;
            m.coolantUse = 3f / 60f;
            m.fit = chemicalMachines;
        });
        reactionAccelerator2 = chemical("reaction-accelerator", 2, 0.6f, 600f, with(microchip, 6, reinforcedGlass, 8, polyethylene, 10), m -> {
            m.speedBonus = 0.30f;
            m.coolantUse = 6f / 60f;
            m.fit = chemicalMachines;
        });
        reactionAccelerator3 = chemical("reaction-accelerator", 3, 1f, 900f, with(microchip, 10, platinum, 5, superalloy, 8), m -> {
            m.speedBonus = 0.50f;
            m.coolantUse = 9f / 60f;
            m.fit = chemicalMachines;
        });
        reactionAccelerator4 = module("reaction-accelerator-4", ModuleCategory.chemical, 4, 1.5f, 1200f, with(microchip, 20, Items.phaseFabric, 10, platinum, 10, palladium, 5),
            m -> { m.speedBonus = 0.7f; m.coolantUse = 12f / 60f; m.fit = chemicalMachines; });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, reactionAccelerator1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, reactionAccelerator2);
        r.after(reactionAccelerator2, reactionAccelerator3);
        r.after(ExperimentalAugmentationFacility.experimentalFacility, reactionAccelerator4);
    }
}
