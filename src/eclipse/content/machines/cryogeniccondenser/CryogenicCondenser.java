package eclipse.content.machines.cryogeniccondenser;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.airseparationunit.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static mindustry.type.ItemStack.*;

public class CryogenicCondenser extends Machine{
    public static Block cryogenicCondenser;

    public CryogenicCondenser(){
        name = "Cryogenic Condenser";
        description = "Condenses nitrogen gas into liquid nitrogen using cryofluid refrigeration.";
        kind = Kind.cryo;
        chemistry = true;
        wiki = """
            Condenses nitrogen into liquid nitrogen using cryofluid. Runs faster on ice and snow.
            """;
    }

    @Override
    public Block create(){
        return cryogenicCondenser = new AttributeCrafter("cryogenic-condenser"){{
            attribute = Biomes.cold;
            baseEfficiency = 1f;
            boostScale = 0.15f;
            maxBoost = 0.5f;
            requirements(Category.crafting, with(Items.lead, 60, Items.titanium, 40, Items.silicon, 30, reinforcedGlass, 20, industrialBearing, 5, pressureCasing, 5));
            size = 2;
            health = 320;
            liquidCapacity = 30f;
            consumeLiquids(LiquidStack.with(Liquids.nitrogen, 6f / 60f, Liquids.cryofluid, 1f / 60f));
            consumePower(2f);
            outputLiquid = new LiquidStack(liquidNitrogen, 4f / 60f);
            //the well fills and empties once: 60 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 60; interval = 3f; sine = false; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return AirSeparationUnit.airSeparationUnit;
    }

    @Override
    public Content menuAfter(){
        return AirSeparationUnit.airSeparationUnit;
    }
}
