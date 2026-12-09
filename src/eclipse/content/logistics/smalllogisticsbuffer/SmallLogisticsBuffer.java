package eclipse.content.logistics.smalllogisticsbuffer;

import eclipse.content.logistics.*;
import eclipse.content.logistics.prioritymerger.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.copper.Copper.*;
import static mindustry.type.ItemStack.*;

public class SmallLogisticsBuffer extends BlockDefinition{
    public static Block smallBuffer;

    public SmallLogisticsBuffer(){
        name = "Small Logistics Buffer";
        description = "Smooths uneven supply: stores up to 60 items from the back and sides and exports them through the front at up to 20 items/s.\nCan keep a reserve of one item.";
        wiki = """
            Stores up to 60 items from its back and sides and exports them through the front. It can keep a minimum of one item type that is never exported.
            """;
    }

    @Override
    public Block create(){
        return smallBuffer = new LogisticsBuffer("small-logistics-buffer"){{
            requirements(Category.distribution, with(Items.titanium, 20, Items.lead, 30, Items.graphite, 10, copperGear, 4));
            size = 2;
            health = 300;
            capacity = 60;
            itemsPerSecond = 20f;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.container;
    }

    @Override
    public Content menuAfter(){
        return PriorityMergerDefinition.priorityMerger;
    }
}
