package eclipse.content.machines.steamcracker;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.industrialheater.*;
import eclipse.content.power.thermalstorage.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.acids.Acids.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.polymers.Polymers.*;
import static eclipse.content.materials.water.Water.*;
import static mindustry.type.ItemStack.*;

public class SteamCracker extends Machine{
    public static Block steamCracker;

    public SteamCracker(){
        name = "Steam Cracker";
        description = "Cracks naphtha into ethylene with steam, or ethylene and chlorine into vinyl chloride for PVC. Requires heat from adjacent heaters.";
        kind = Kind.steam;
        wiki = """
            Tap it to pick a recipe. Both need heat: point an Industrial Heater or Electric Heater at it.
            - [accent]Ethylene[]: naphtha cracked with steam (10 heat; more heat runs it faster, up to twice as fast at 20). Hydrotreated naphtha gives 20% more.
            - [accent]Vinyl chloride[]: ethylene and chlorine, cracked into vinyl chloride out of the left and hydrogen chloride (as hydrochloric acid) out of the right (8 heat, tier III). The Chemical Reactor's oxychlorination uses that hydrochloric acid to make more vinyl chloride.
            """;
    }

    @Override
    public Block create(){
        return steamCracker = new RecipeCrafter("steam-cracker"){{
            requirements(Category.crafting, with(Items.lead, 80, Items.metaglass, 40, Items.titanium, 80, Items.silicon, 60, pressureCasing, 10, industrialBearing, 5));
            size = 3;
            health = 700;
            liquidCapacity = 40f;
            //the 1.1 cracker's only recipe stays first: crackers in old saves keep making it
            recipe(1, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(naphtha, 6f / 60f, purifiedWater, 2f / 60f).liquidsOut(ethylene, 5f / 60f).heat(10f, 2f);
            recipe(1, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(hydrotreatedNaphtha, 6f / 60f, purifiedWater, 2f / 60f).liquidsOut(ethylene, 6f / 60f)
                .heat(10f, 2f).named(hydrotreatedNaphtha);
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(ethylene, 3f / 60f, chlorine, 3f / 60f)
                .liquidsOut(vinylChloride, 3f / 60f, hydrochloricAcid, 3f / 60f).sides(1, 3).heat(8f);
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(naphtha, 4f),
                new DrawBubbles(Color.valueOf("f3e0b8")){{ amount = 14; radius = 1.4f; spread = 5f; timeScl = 25f; }},
                new DrawDefault(), new DrawGlowRegion("-flame"){{ color = EclipsePal.heatGlow; alpha = 0.9f; glowScale = 2.5f; glowIntensity = 0.6f; }},
                new DrawHeatInput());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return IndustrialHeater.industrialHeater;
    }

    @Override
    public Content menuAfter(){
        return ThermalStorageDefinition.thermalStorage;
    }
}
