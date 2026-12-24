package eclipse.content.support.surgesuperalloysupport;

import eclipse.content.support.*;
import eclipse.content.support.surgesupport.*;
import eclipse.defs.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static mindustry.type.ItemStack.*;

public class SurgeSuperalloySupport extends BlockDefinition{
    public static Block surgeSuperalloySupport;

    public SurgeSuperalloySupport(){
        name = "Surge Superalloy Support";
        description = "Two crossed arches under a keystone hold up whole halls: carries 110 tiles, each at most 9 tiles away. Only stands on tiles dug by a boring machine.";
        wiki = """
            The strongest support: 110 tiles, 9 tiles in every direction, on 3x3 tiles.

            One of them carries a room of 10 by 10, three a hall of 15 by 15 and six a hall of 20 by 20, where rock still stands around it.

            !warn The rock around counts|Dig everything around it away and every tile weighs up to 5 times as much. Leave walls of rock between large halls.
            """;
    }

    @Override
    public Block create(){
        return surgeSuperalloySupport = new SupportBlock("surge-superalloy-support"){{
            requirements(Category.effect, with(surgeSuperalloy, 30, carbonComposite, 40));
            size = 3;
            health = 6000;
            capacity = 110;
            reach = 9f;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return SurgeSupport.surgeSupport;
    }

    @Override
    public Content menuAfter(){
        return SurgeSupport.surgeSupport;
    }
}
