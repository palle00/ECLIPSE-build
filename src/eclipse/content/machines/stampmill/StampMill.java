package eclipse.content.machines.stampmill;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.lead.Lead.*;
import static mindustry.type.ItemStack.*;

public class StampMill extends Machine{
    public static Block stampMill;

    public StampMill(){
        name = "Stamp Mill";
        description = "Pounds chalcocite and galena from your drills into copper and lead, one for one. Needs no power. Built from copper alone: the first machine of every game.";
        kind = Kind.grind;
        wiki = """
            Drills mine minerals, not metal: chalcocite from copper ore, galena from lead ore. The Stamp Mill pounds them into copper and lead, one metal per ore, with no power. It takes whatever arrives, so one mill can serve copper and lead drills on the same belt.

            Put it between your first drills and your core. It costs only copper, and every game starts with 100 copper in the core.

            !next Faster, and more metal per ore|The Ore Crusher refines every mineral twice as fast on power; the Flotation Cell gets 1.25 metal per ore. The Ores and Metals guide has the whole ladder.
            """;
    }

    @Override
    public Block create(){
        return stampMill = new RecipeCrafter("stamp-mill"){{
            requirements(Category.crafting, with(Items.copper, 30));
            size = 2;
            health = 160;
            powered = false;
            autoSelect = true;
            alwaysUnlocked = true;
            recipe(0, 40f, with(chalcocite, 1), with(Items.copper, 1));
            recipe(0, 40f, with(galena, 1), with(Items.lead, 1));
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.mechanicalDrill;
    }

    @Override
    public Content menuAfter(){
        return Blocks.graphitePress;
    }
}
