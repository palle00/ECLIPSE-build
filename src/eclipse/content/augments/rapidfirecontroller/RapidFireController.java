package eclipse.content.augments.rapidfirecontroller;

import eclipse.content.augments.*;
import eclipse.content.augments.AugmentModule.*;
import eclipse.content.machines.advancedmoduleassembler.*;
import eclipse.content.machines.basicmoduleassembler.*;
import eclipse.defs.*;
import mindustry.content.*;

import static eclipse.content.augments.AugmentContent.*;
import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.gold.Gold.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static mindustry.type.ItemStack.*;

public class RapidFireController extends ModuleFamily{
    public static AugmentModule rapidFireController1, rapidFireController2, rapidFireController3;

    public RapidFireController(){
        text("rapid-fire-controller-1", "Rapid Fire Controller I",
            "The turret fires 20% faster but heats up while shooting. An overheated turret slows down until it cools.");
        text("rapid-fire-controller-2", "Rapid Fire Controller II",
            "The turret fires 35% faster but heats up while shooting. An overheated turret slows down until it cools.");
        text("rapid-fire-controller-3", "Rapid Fire Controller III",
            "The turret fires 50% faster but heats up quickly while shooting. Pair it with a cooling system.");
        wiki = """
            The turret fires faster but heats up while shooting; an overheated turret slows down until it cools. Pair the stronger tiers with a Cooling System.
            """;
    }

    @Override
    public void create(){
        rapidFireController1 = module("rapid-fire-controller-1", ModuleCategory.military, 1, 0.3f, 360f, with(Items.silicon, 20, Items.graphite, 15, Items.titanium, 10),
            m -> { m.speedBonus = 0.2f; m.fit = turrets; });
        rapidFireController2 = module("rapid-fire-controller-2", ModuleCategory.military, 2, 0.6f, 600f, with(microchip, 6, superalloy, 6, Items.titanium, 15),
            m -> { m.speedBonus = 0.35f; m.fit = turrets; });
        rapidFireController3 = module("rapid-fire-controller-3", ModuleCategory.military, 3, 1f, 900f, with(microchip, 10, tungstenCarbide, 8, Items.surgeAlloy, 6, gold, 4),
            m -> { m.speedBonus = 0.5f; m.fit = turrets; });
    }

    @Override
    public void research(Research r){
        r.after(BasicModuleAssembler.basicModuleAssembler, rapidFireController1);
        r.after(AdvancedModuleAssembler.advancedModuleAssembler, rapidFireController2);
        r.after(rapidFireController2, rapidFireController3);
    }
}
