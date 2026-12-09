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
        description = "Crushes scrap into crushed ore and sand, and crushes and sorts ore minerals into their metal: the Stamp Mill's 1 metal per ore, twice as fast, on power.";
        kind = Kind.grind;
        wiki = """
            Two jobs. Scrap: crushed into crushed ore (for the Ore Washer) and sand, on any map (tier I). Ore minerals: crushed and sorted into their metal, 1 metal per ore like the Stamp Mill but twice as fast (tier I, tier II for the harder minerals). It takes every mineral crushing can refine, ECLIPSE's and other mods', so the recipe tab is the list; each mineral's page says what crushing gives it. For more metal per ore, go up the refining ladder in the Ores and Metals guide. It also sorts red mud into iron oxide and sand (tier I).
            """;
    }

    @Override
    public Block create(){
        return oreCrusher = new RecipeCrafter("ore-crusher"){{
            requirements(Category.crafting, with(Items.copper, 60, Items.lead, 40, Items.graphite, 30, copperGear, 15, titaniumGear, 10));
            size = 2;
            //the ore's flecks in the metal's colour, the rolls turning in toward the nip, and a ram in each corner
            //pumping toward the centre (slides in world units along its diagonal)
            drawer = new DrawMulti(new DrawDefault(), new Animations.DrawRecipeTint("-ore"),
                new DrawFrames(){{ frames = 4; interval = 3f; sine = false; }},
                new Animations.DrawMove("-ram0"){{ slideX = -0.265f; slideY = -0.265f; period = 30f; }},
                new Animations.DrawMove("-ram1"){{ slideX = -0.265f; slideY = 0.265f; period = 30f; }},
                new Animations.DrawMove("-ram2"){{ slideX = 0.265f; slideY = 0.265f; period = 30f; }},
                new Animations.DrawMove("-ram3"){{ slideX = 0.265f; slideY = -0.265f; period = 30f; }});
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
