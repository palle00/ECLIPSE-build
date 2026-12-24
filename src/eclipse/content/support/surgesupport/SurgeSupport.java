package eclipse.content.support.surgesupport;

import eclipse.content.support.*;
import eclipse.content.support.titaniumsupport.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static mindustry.type.ItemStack.*;

public class SurgeSupport extends BlockDefinition{
    public static Block surgeSupport;

    public SurgeSupport(){
        name = "Surge Support";
        description = "A hydraulic jack that holds up wide tunnels: carries 48 tiles, each at most 7 tiles away. Only stands on tiles dug by a boring machine.";
        wiki = """
            Works like the [accent]Titanium Support[], but carries three times as much and reaches 7 tiles. It takes 3x3 tiles: a 4 wide tunnel has a single tile left beside it, so it belongs in wider tunnels and halls.

            A 10 by 10 room stands on two of them, a hall of 15 by 15 on five.

            !tip In the middle|Put it in the middle of the hall. Along the walls most of its reach goes to waste on tiles that carry themselves.
            """;
    }

    @Override
    public Block create(){
        return surgeSupport = new SupportBlock("surge-support"){{
            requirements(Category.effect, with(Items.surgeAlloy, 35, Items.titanium, 80));
            size = 3;
            health = 3200;
            capacity = 48;
            reach = 7f;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return TitaniumSupport.titaniumSupport;
    }

    @Override
    public Content menuAfter(){
        return TitaniumSupport.titaniumSupport;
    }
}
