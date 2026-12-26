package eclipse.content.machines.aluminarefinery;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.electrolyzer.*;
import eclipse.content.machines.lithiumextractor.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class AluminaRefinery extends Machine{
    public static Block aluminaRefinery;

    public AluminaRefinery(){
        name = "Alumina Refinery";
        description = "Digests bauxite in hot sodium hydroxide and precipitates alumina (the Bayer process). The residue leaves as red mud, which must be taken away. Requires heat.";
        kind = Kind.furnace;
        chemistry = true;
        wiki = """
            Digests bauxite in hot sodium hydroxide and precipitates alumina, the Bayer process every real aluminium plant starts with. It needs heat. The residue comes out as red mud: belt it away (an incinerator will do) or the refinery stops; the Electric Furnace can smelt the titanium out of it.
            """;
    }

    @Override
    public Block create(){
        return aluminaRefinery = new HeatCrafter("alumina-refinery"){{
            requirements(Category.crafting, with(Items.lead, 80, Items.titanium, 60, Items.silicon, 40, Items.metaglass, 40, pressureCasing, 10, titaniumGear, 5));
            size = 3;
            health = 650;
            itemCapacity = 20;
            liquidCapacity = 30f;
            craftTime = 60f;
            heatRequirement = 6f;
            maxEfficiency = 2f;
            consumeItem(bauxite, 3);
            consumeLiquid(sodiumHydroxide, 4f / 60f);
            consumePower(0.5f);
            outputItems = with(alumina, 2, redMud, 1);
            craftEffect = Fx.pulverizeSmall;
            //one batch, from red ore to white alumina: 72 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 72; interval = 3f; sine = false; }},
                new DrawHeatInput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Electrolyzer.electrolyzer;
    }

    @Override
    public Content menuAfter(){
        return LithiumExtractor.lithiumExtractor;
    }
}
