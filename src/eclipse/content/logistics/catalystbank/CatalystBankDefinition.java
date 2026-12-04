package eclipse.content.logistics.catalystbank;

import eclipse.content.machines.pressurereactor.*;
import eclipse.content.support.componentdepot.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.copper.Copper.*;
import static mindustry.type.ItemStack.*;

public class CatalystBankDefinition extends BlockDefinition{
    public static Block catalystBank;

    public CatalystBankDefinition(){
        name = "Catalyst Bank";
        description = "Stores catalysts, filters and spent catalysts. Keeps every machine touching it stocked with the catalyst and filter of its recipe, and takes their spent catalyst out.";
        wiki = """
            Catalyst storage for a whole group of machines. Every universal machine touching it is kept stocked with two of the catalyst and the filter its recipe needs, and its spent catalyst is taken out into the bank.

            Feed fresh catalyst in with a belt, and put one unloader on the bank set to the spent catalyst to send it to regeneration or recycling. One bank between several reactors replaces an unloader on every machine.

            !tip Close the loop|Put the machine that regenerates or recycles the catalyst next to the bank too: what it makes goes back into the bank.
            """;
    }

    @Override
    public Block create(){
        return catalystBank = new CatalystBank("catalyst-bank"){{
            requirements(Category.effect, with(Items.titanium, 60, Items.lead, 60, Items.metaglass, 20, copperGear, 10));
            size = 2;
            health = 400;
            itemCapacity = 100;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return PressureReactor.pressureReactor;
    }

    @Override
    public Content menuAfter(){
        return ComponentDepotDefinition.componentDepot;
    }
}
