package eclipse.content.machines.acidleachingvat;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.chemicalreactor.*;
import eclipse.content.machines.vacuumfreezer.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class AcidLeachingVat extends Machine{
    public static Block acidLeachingVat;

    public AcidLeachingVat(){
        name = "Acid Leaching Vat";
        description = "Dissolves scrap in hydrochloric acid and recovers titanium, copper and lead. The dissolved iron leaves as spent pickle liquor, which must be removed.";
        kind = Kind.chemical;
        wiki = """
            Dissolves scrap in hydrochloric acid and recovers titanium, copper and lead. Scrap is mostly iron: it leaves dissolved, as spent pickle liquor, and must be removed. Spray-roast it in the Blast Furnace and most of the hydrochloric acid comes back, with iron oxide. A good use for scrap walls and sand-mining waste.
            """;
    }

    @Override
    public Block create(){
        return acidLeachingVat = new ChemicalReactor("acid-leaching-vat"){{
            requirements(Category.crafting, with(Items.lead, 60, Items.titanium, 60, Items.silicon, 50, Items.metaglass, 50, pressureCasing, 10, titaniumGear, 5));
            size = 3;
            health = 600;
            itemCapacity = 12;
            liquidCapacity = 30f;
            craftTime = 90f;
            consumeItems(with(Items.scrap, 3));
            consumeLiquid(hydrochloricAcid, 6f / 60f);
            consumePower(1f);
            outputItems = with(Items.titanium, 1, Items.copper, 1, Items.lead, 1);
            outputLiquid = new LiquidStack(spentPickleLiquor, 3f / 60f);
            craftEffect = Fx.smeltsmoke;
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(hydrochloricAcid, 4f),
                new DrawBubbles(Color.valueOf("f4f7c8")){{ amount = 14; radius = 1.5f; spread = 4.5f; timeScl = 30f; }},
                new DrawDefault());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return ChemicalReactorDefinition.chemicalReactor;
    }

    @Override
    public Content menuAfter(){
        return VacuumFreezer.vacuumFreezer;
    }
}
