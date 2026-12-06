package eclipse.content.machines.biochemicalfermenter;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.enzymeextractor.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.biochemistry.Biochemistry.*;
import static eclipse.content.materials.biology.Biology.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class BiochemicalFermenter extends Machine{
    public static Block biochemicalFermenter;

    public BiochemicalFermenter(){
        name = "Biochemical Fermenter";
        description = "Ferments biomass into biofuel. Biofuel exits the left side, carbon dioxide exits the right side. Runs twice as fast with enzyme extract, which is slowly used up.";
        kind = Kind.bio;
        wiki = """
            Ferments biomass into biofuel (left) and carbon dioxide (right). Twice as fast with enzyme extract.

            A worn-out enzyme stays in the fermenter as [accent]spent enzyme[], for an unloader or a Catalyst Bank: fertilizer in the Chemical Reactor.
            """;
    }

    @Override
    public Block create(){
        return biochemicalFermenter = new ChemicalReactor("biochemical-fermenter"){{
            requirements(Category.crafting, with(Items.lead, 60, Items.titanium, 40, Items.metaglass, 50, Items.silicon, 30, pressureCasing, 10, titaniumGear, 5));
            size = 3;
            health = 550;
            rotate = true;
            rotateDraw = false;
            liquidCapacity = 40f;
            itemCapacity = 10;
            craftTime = 90f;
            catalyst = enzymeExtract;
            spentCatalyst = spentEnzyme;
            catalystOptional = true;
            catalystBoost = 2f;
            craftsPerCatalyst = 20;
            consumeItem(biomass, 2);
            consumeLiquid(purifiedWater, 4f / 60f);
            consumePower(0.5f);
            outputLiquids = LiquidStack.with(biofuel, 6f / 60f, carbonDioxide, 2f / 60f);
            liquidOutputDirections = new int[]{1, 3};
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(biofuel, 4f),
                new DrawBubbles(Color.valueOf("fff8c8")){{ amount = 14; radius = 1.4f; spread = 4f; timeScl = 35f; }},
                new DrawDefault(), new DrawLiquidOutputs());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return EnzymeExtractor.enzymeExtractor;
    }

    @Override
    public Content menuAfter(){
        return EnzymeExtractor.enzymeExtractor;
    }
}
