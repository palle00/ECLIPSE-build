package eclipse.content.turrets.jammer;

import eclipse.content.turrets.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.gold.Gold.*;
import static mindustry.type.ItemStack.*;

public class JammerDefinition extends BlockDefinition{
    public static Block jammer;

    public JammerDefinition(){
        name = "Jammer";
        description = "Every 3 seconds sends out a pulse that jams enemy units in range: their weapons fire 40% slower for 4 seconds. Bosses shake it off in half the time. Does not affect buildings.";
        wiki = """
            Every 3 seconds, jams enemy units in range: their weapons fire 40% slower for 4 seconds. Bosses recover twice as fast. It does not affect buildings.
            """;
    }

    @Override
    public Block create(){
        return jammer = new Jammer("jammer"){{
            requirements(Category.turret, with(Items.silicon, 80, gold, 8, Items.titanium, 40, circuitBoard, 6, insulatedCable, 10, emitter, 2));
            size = 2;
            health = 600;
            status = Munitions.jammed;
            consumePower(3f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.arc;
    }

    @Override
    public Content menuAfter(){
        return Blocks.arc;
    }
}
