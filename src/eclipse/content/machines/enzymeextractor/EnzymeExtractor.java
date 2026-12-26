package eclipse.content.machines.enzymeextractor;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.biomasscultivator.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.biology.Biology.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class EnzymeExtractor extends Machine{
    public static Block enzymeExtractor;

    public EnzymeExtractor(){
        name = "Enzyme Extractor";
        description = "Extracts enzymes from biomass and spore pods.";
        kind = Kind.bio;
        chemistry = true;
        wiki = """
            Extracts enzymes from biomass and spore pods. The enzymes double the fermenter's speed.
            """;
    }

    @Override
    public Block create(){
        return enzymeExtractor = new GenericCrafter("enzyme-extractor"){{
            requirements(Category.crafting, with(Items.lead, 50, Items.silicon, 40, Items.metaglass, 30, Items.titanium, 20, copperGear, 10, titaniumGear, 5));
            size = 2;
            health = 280;
            itemCapacity = 10;
            craftTime = 120f;
            consumeItems(with(biomass, 2, Items.sporePod, 1));
            consumePower(0.8f);
            outputItem = new ItemStack(enzymeExtract, 1);
            craftEffect = Fx.pulverizeSmall;
            //one run of the centrifuge: 90 frames x 2 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 90; interval = 2f; sine = false; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return BiomassCultivator.biomassCultivator;
    }

    @Override
    public Content menuAfter(){
        return Blocks.sporePress;
    }
}
