package eclipse.content.machines.orecrusher;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.ironoxide.IronOxide.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.oreprocessing.OreProcessing.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class OreCrusher extends Machine{
    public static Block oreCrusher;

    public OreCrusher(){
        name = "Ore Crusher";
        description = "Crushes scrap into crushed ore and sand, and crushes and sorts ore minerals into their metal (1 metal per ore, the simplest route).";
        kind = Kind.grind;
        wiki = """
            Two jobs. Scrap: crushed into crushed ore (for the Ore Washer) and sand, on any map (tier I). Ore minerals from the ECLIPSE veins: crushed and sorted into their metal, 1 metal per ore, with no byproducts (tier II). For more metal per ore, use the Flotation Cell (1.5) or leach in the Electrolyzer (2). Of the platinum ores it takes only native platinum, which is already metal; from gold-bearing quartz it frees only the coarse gold (1 gold per 2 ore). It also sorts red mud into iron oxide and sand (tier I).
            """;
    }

    @Override
    public Block create(){
        return oreCrusher = new RecipeCrafter("ore-crusher"){{
            requirements(Category.crafting, with(Items.copper, 60, Items.lead, 40, Items.graphite, 30, copperGear, 15, titaniumGear, 10));
            size = 2;
            drawer = new DrawMulti(new DrawDefault(), Animations.spin("-roller", 5f, -3.25f, 0f), Animations.spin("-roller", -5f, 3.25f, 0f));
            health = 320;
            itemCapacity = 10;
            recipe(1, 60f, with(Items.scrap, 3), with(crushedOre, 2, Items.sand, 1)); //scrap for the ore washer, on any map
            //every declared mineral, from any mod, crushed into its metal (see Minerals): twice as fast as the Stamp Mill,
            //tier II for hard ores
            generate = self -> {
                for(Item m : Minerals.crushable()){
                    Recipe r = recipe(m.hardness <= 1 ? 1 : 2, 40f, with(m, 2), with(Minerals.metalOf(m), Minerals.basicYield(m)));
                    if(Minerals.namedByMineral(m)) r.named(m);
                }
            };
            recipe(1, 60f, with(redMud, 3), with(ironOxide, 1, Items.sand, 1));
            craftEffect = Fx.pulverize;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.pulverizer;
    }

    @Override
    public Content menuAfter(){
        return Blocks.pulverizer;
    }
}
