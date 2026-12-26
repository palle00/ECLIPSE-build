package eclipse.content.machines.gasseparator;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.acidleachingvat.*;
import eclipse.content.machines.industrialheater.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static mindustry.type.ItemStack.*;

public class GasSeparator extends Machine{
    public static Block gasSeparator;

    public GasSeparator(){
        name = "Gas Separator";
        description = "Splits flue gas through selective membranes. Nitrogen exits the left side, carbon dioxide exits the right side. A source of nitrogen without cryofluid.";
        kind = Kind.cryo;
        chemistry = true;
        wiki = """
            Splits flue gas through membranes: nitrogen left, carbon dioxide right. A source of nitrogen without cryofluid, and the source of CO2 for methanol and algae.
            """;
    }

    @Override
    public Block create(){
        return gasSeparator = new GenericCrafter("gas-separator"){{
            requirements(Category.crafting, with(Items.lead, 80, Items.metaglass, 40, Items.titanium, 60, Items.plastanium, 20, pressureCasing, 10, pumpUnit, 2));
            size = 3;
            health = 600;
            rotate = true;
            rotateDraw = false;
            liquidCapacity = 40f;
            consumeLiquid(flueGas, 12f / 60f);
            consumePower(1.5f);
            outputLiquids = LiquidStack.with(Liquids.nitrogen, 8f / 60f, carbonDioxide, 3f / 60f);
            liquidOutputDirections = new int[]{1, 3};
            //both collectors fill and blow down once: 72 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 72; interval = 3f; sine = false; }},
                new DrawLiquidOutputs());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return IndustrialHeater.industrialHeater;
    }

    @Override
    public Content menuAfter(){
        return AcidLeachingVat.acidLeachingVat;
    }
}
