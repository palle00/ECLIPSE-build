package eclipse.content.support.titaniumsupport;

import eclipse.content.machines.boringmachine.*;
import eclipse.content.support.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class TitaniumSupport extends BlockDefinition{
    public static Block titaniumSupport;

    public TitaniumSupport(){
        name = "Titanium Support";
        description = "Holds up a tunnel: carries 16 tiles, each at most 5 tiles away. Its four lamps show the stress; above 100% the tunnel caves in. Only stands on tiles dug by a Boring Machine.";
        wiki = """
            Dug tiles next to rock carry themselves; every other one weighs on the nearest support within reach. This one reaches 5 tiles and carries 16.

            [accent]Stress[]
            The lamps show how much of that is used: one green below 50%, two yellow to 75%, three orange to 100%, four blinking red above. Select a support to see which tiles it carries. While you place one, the tiles it would take over are marked and the supports around it show their new stress.

            [accent]Less rock, more load[]
            A support counts how much of the rock within 16 tiles has been dug away. Up to 40% changes nothing; at 60% every tile weighs 1.75 times as much, at 80% 2.5 times and at 100% 5 times. Leave rock standing between large halls.

            [accent]Cave-ins[]
            A support above 100%, or more than 12 connected tiles without any support in reach, starts a 45 second warning with cracks and a mark on the minimap. Put another support there or relieve the overloaded one and the warning stops. Otherwise the rock comes back: the support and every building on those tiles are destroyed and units under it are badly hurt.

            !tip Dig a little, support, dig on|The machines hold the rock near their cutters, so there is time to place supports behind them while they work.
            """;
    }

    @Override
    public Block create(){
        return titaniumSupport = new SupportBlock("titanium-support"){{
            requirements(Category.effect, with(Items.titanium, 40, titaniumRod, 12));
            size = 2;
            health = 1200;
            capacity = 16;
            reach = 5f;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return BoringMachine.boringMachine;
    }

    @Override
    public Content menuAfter(){
        return Blocks.illuminator;
    }
}
