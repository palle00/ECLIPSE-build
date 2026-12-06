package eclipse.content.power.superconductingnode;

import arc.graphics.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.power.*;

import static eclipse.content.materials.rareearths.RareEarths.*;
import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.gold.Gold.*;
import static mindustry.type.ItemStack.*;

public class SuperconductingNode extends BlockDefinition{
    public static Block superconductingNode;

    public SuperconductingNode(){
        name = "Superconducting Node";
        description = "A power node with gold contacts and a superconducting coil. Links three blocks up to 80 tiles away, twice a Surge Tower's reach.";
        wiki = """
            The long-distance power link: gold-plated contacts on a superconducting coil. It reaches 80 tiles, twice as far as a Surge Tower, and links up to three blocks, so a remote fusion plant or a distant outpost joins the main grid with a few nodes.

            !tip Chain them|Three links are enough for a line of nodes with one branch at each.
            """;
    }

    @Override
    public Block create(){
        return superconductingNode = new PowerNode("superconducting-node"){{
            requirements(Category.power, with(Items.titanium, 40, Items.silicon, 30, Items.surgeAlloy, 10, gold, 30, superconductor, 15, neodymiumMagnet, 10));
            size = 2;
            health = 400;
            maxNodes = 3;
            laserRange = 80f;
            laserColor2 = Color.valueOf("8fd0ff");
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.surgeTower;
    }

    @Override
    public Content menuAfter(){
        return Blocks.surgeTower;
    }
}
