package eclipse.content.augments.wasterecovery;

import eclipse.content.augments.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.content.machines.basicmoduleassembler.*;
import eclipse.defs.*;
import java.util.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static mindustry.type.ItemStack.*;

public class WasteRecovery extends ModuleFamily{
    public static AugmentModule wasteRecovery1, wasteRecovery2;

    public WasteRecovery(){
        text("waste-recovery-1", "Waste Recovery I",
            "Turns 25% of the machine's waste acid back into the acid it consumes.");
        text("waste-recovery-2", "Waste Recovery II",
            "Turns 50% of the machine's waste acid back into the acid it consumes.");
        wiki = """
            Turns part of the machine's waste acid (acidic waste, spent sulfuric acid or spent pickle liquor) back into the acid it consumes: less waste to recover or neutralize, and less acid to make.
            """;
    }

    @Override
    public void create(){
        wasteRecovery1 = chemical("waste-recovery", 1, 0.3f, 360f, with(polyethylene, 15, Items.titanium, 10, Items.silicon, 10), m -> {
            m.wasteRecovery = 0.25f;
            m.fit = wasteProducers;
        });
        wasteRecovery2 = chemical("waste-recovery", 2, 0.6f, 600f, with(microchip, 6, polyethylene, 15, platinum, 3), m -> {
            m.wasteRecovery = 0.50f;
            m.fit = wasteProducers;
        });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, wasteRecovery1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, wasteRecovery2);
    }
}
