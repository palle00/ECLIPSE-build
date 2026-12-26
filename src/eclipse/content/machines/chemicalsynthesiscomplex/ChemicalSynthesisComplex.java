package eclipse.content.machines.chemicalsynthesiscomplex;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.platinumrefinery.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.catalysts.SpentCatalysts.*;
import static eclipse.content.materials.platinum.Platinum.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static mindustry.type.ItemStack.*;

public class ChemicalSynthesisComplex extends Machine{
    public static Block synthesisComplex;

    public ChemicalSynthesisComplex(){
        name = "Chemical Synthesis Complex";
        description = "The peak of the chemical industry. Synthesizes superconductors from copper wire and aetherite in nitric acid, under pressure, over a platinum catalyst that is slowly used up, cooled with liquid nitrogen.";
        kind = Kind.chemical;
        chemistry = true;
        wiki = """
            The peak of chemistry: makes superconductors from copper wire and aetherite in nitric acid. It must be pressurized, holds a platinum catalyst that is slowly used up, and needs liquid nitrogen cooling. Expect to build most of the chemical industry before it.
            """;
    }

    @Override
    public Block create(){
        return synthesisComplex = new ChemicalReactor("chemical-synthesis-complex"){{
            requirements(Category.crafting, with(Items.titanium, 200, Items.silicon, 150, superalloyFrame, 20, pressureCasing, 30, controlUnit, 10, platinum, 40));
            size = 4;
            health = 1600;
            itemCapacity = 20;
            liquidCapacity = 60f;
            craftTime = 120f;
            pressureRequired = 0.8f;
            catalyst = platinum;
            spentCatalyst = spentPlatinum;
            craftsPerCatalyst = 20;
            consumeItems(with(copperWire, 4, aetherite, 1));
            consumeLiquid(nitricAcid, 4f / 60f);
            consume(new ConsumeCryogen(liquidNitrogen, 6f / 60f));
            consumePower(6f);
            outputItem = new ItemStack(superconductor, 2);
            craftEffect = Fx.smeltsmoke;
            //one coil wound and flashed: 108 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 108; interval = 3f; sine = false; }},
                new DrawGlowRegion(){{ color = Color.valueOf("7fe0ff"); }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return PlatinumRefinery.platinumRefinery;
    }

    @Override
    public Content menuAfter(){
        return PlatinumRefinery.platinumRefinery;
    }
}
