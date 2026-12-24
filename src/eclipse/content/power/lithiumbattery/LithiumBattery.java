package eclipse.content.power.lithiumbattery;

import arc.graphics.*;
import eclipse.content.power.industrialbattery.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.power.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.cobalt.Cobalt.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.lithium.Lithium.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static mindustry.type.ItemStack.*;

public class LithiumBattery extends BlockDefinition{
    public static Block lithiumBattery;

    public LithiumBattery(){
        name = "Lithium Battery";
        description = "A high-density lithium battery bank. Stores twice as much power as an industrial battery.";
        wiki = """
            Stores twice as much power as an industrial battery.
            """;
    }

    @Override
    public Block create(){
        return lithiumBattery = new Battery("lithium-battery"){{
            requirements(Category.power, with(lithium, 30, cobalt, 10, Items.graphite, 20, polyethylene, 20, copperFoil, 10, aluminiumFoil, 10));
            size = 2;
            health = 400;
            consumePowerBuffered(50000f);
            baseExplosiveness = 4f;
            drawer = new DrawMulti(new DrawDefault(), new DrawPower(){{ emptyLightColor = Color.valueOf("4f6a5c"); fullLightColor = Color.valueOf("84f490"); }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return IndustrialBattery.industrialBattery;
    }

    @Override
    public Content menuAfter(){
        return IndustrialBattery.industrialBattery;
    }
}
