package eclipse.content.machines.airseparationunit;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.electrolyzer.*;
import eclipse.content.machines.pressurereactor.*;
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

public class AirSeparationUnit extends Machine{
    public static Block airSeparationUnit;

    public AirSeparationUnit(){
        name = "Air Separation Unit";
        description = "Liquefies air with cryogenic cooling and separates it into nitrogen, oxygen and argon.\nNitrogen exits the left side, oxygen the right side, argon the front.";
        kind = Kind.cryo;
        chemistry = true;
        wiki = """
            Liquefies air and separates it into nitrogen (left), oxygen (right) and a little argon (front). It needs cryofluid for cooling. For nitrogen without cryofluid, use the Gas Separator on flue gas.
            """;
    }

    @Override
    public Block create(){
        return airSeparationUnit = new GenericCrafter("air-separation-unit"){{
            requirements(Category.crafting, with(Items.lead, 100, Items.titanium, 80, Items.silicon, 60, reinforcedGlass, 30, pressureCasing, 10, pumpUnit, 4));
            size = 3;
            health = 700;
            rotate = true;
            rotateDraw = false;
            liquidCapacity = 40f;
            consumeLiquid(Liquids.cryofluid, 1f / 60f);
            consumePower(3f);
            outputLiquids = LiquidStack.with(Liquids.nitrogen, 8f / 60f, oxygen, 2f / 60f, argon, 0.5f / 60f);
            liquidOutputDirections = new int[]{1, 3, 0};
            //every dome fills and blows off once: 72 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 72; interval = 3f; sine = false; }},
                new DrawLiquidOutputs());
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Electrolyzer.electrolyzer;
    }

    @Override
    public Content menuAfter(){
        return PressureReactor.pressureReactor;
    }
}
