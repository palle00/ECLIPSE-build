package eclipse.content.power.aetheritecapacitor;

import arc.graphics.*;
import eclipse.content.power.flowbattery.*;
import eclipse.content.power.lithiumbattery.*;
import eclipse.defs.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.power.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.lithium.Lithium.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static mindustry.type.ItemStack.*;

public class AetheriteCapacitor extends BlockDefinition{
    public static Block aetheriteCapacitor;

    public AetheriteCapacitor(){
        name = "Aetherite Capacitor";
        description = "Stores power in aetherite crystals: more than twice a lithium battery in the same space.";
        wiki = """
            Stores power in aetherite crystals, more than twice a lithium battery in the same space.
            """;
    }

    @Override
    public Block create(){
        return aetheriteCapacitor = new Battery("aetherite-capacitor"){{
            requirements(Category.power, with(aetherite, 30, lithium, 20, capacitor, 10, circuitBoard, 10, precisionComponent, 5));
            size = 2;
            health = 500;
            consumePowerBuffered(120000f);
            baseExplosiveness = 6f;
            drawer = new DrawMulti(new DrawDefault(), new DrawPower(){{ emptyLightColor = Color.valueOf("3b6f8c"); fullLightColor = Color.valueOf("a9f4ff"); }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return LithiumBattery.lithiumBattery;
    }

    @Override
    public Content menuAfter(){
        return FlowBattery.flowBattery;
    }
}
