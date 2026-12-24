package eclipse.content.machines.stampmill;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static mindustry.type.ItemStack.*;

public class StampMill extends Machine{
    public static Block stampMill;

    public StampMill(){
        name = "Stamp Mill";
        description = "Pounds minerals into their metal, one for one (chalcocite into copper, galena into lead...). Free, needs no power, and takes minerals straight out of a core it touches: the first machine of every game.";
        kind = Kind.grind;
        wiki = """
            Drills mine minerals, not metal: chalcocite from copper ore, galena from lead ore, and so on for every ore. The Stamp Mill pounds any of them into its metal, one metal per ore, with no power. A few poor minerals give less and some only chemistry refines: each mineral's page says what crushing gives it. It takes whatever arrives, so one mill can serve several kinds of drills on the same belt.

            It costs nothing, so it can be built from an empty core. Place it against your core: it takes the minerals your core unit mines by hand out of the core, and its metal goes back in. Later, belt your drills through it on the way to the core.

            !next Faster, and more metal per ore|The Ore Crusher refines every mineral twice as fast on power; the Flotation Cell gets 1.25 metal per ore. The Ores and Metals guide has the whole ladder.
            """;
    }

    @Override
    public Block create(){
        return stampMill = new RecipeCrafter("stamp-mill"){{
            //free, so a game that starts with an empty core can still get its first metal
            requirements(Category.crafting, ItemStack.empty);
            feedsFromCore = true;
            size = 2;
            //each stamp drops once per turn of the camshaft: 48 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new Animations.DrawWork(48, 3f),
                new DrawFrames(){{ frames = 48; interval = 3f; sine = false; }});
            health = 160;
            powered = false;
            autoSelect = true;
            alwaysUnlocked = true;
            //every declared mineral, from any mod (see Minerals), so a new ore can be refined from the first minute
            generate = self -> {
                for(Item m : Minerals.crushable()){
                    Recipe r = recipe(0, 80f, with(m, 2), with(Minerals.metalOf(m), Minerals.basicYield(m)));
                    if(Minerals.namedByMineral(m)) r.named(m);
                }
            };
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
