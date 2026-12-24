package eclipse.content.machines.advancedboringmachine;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.boringmachine.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static mindustry.type.ItemStack.*;

public class AdvancedBoringMachine extends Machine{
    public static Block advancedBoringMachine;

    public AdvancedBoringMachine(){
        name = "Advanced Boring Machine";
        description = "Digs tunnels up to 60 tiles long and 8 wide, more than twice as fast as the Boring Machine. Works in pairs like it, but takes far more power and coolant.";
        kind = Kind.grind;
        wiki = """
            The larger [accent]Boring Machine[], with a row of saw discs driven by superconducting motors. It digs routes up to 60 tiles long and 2, 4, 6 or 8 wide. It is placed, linked and set the same way, and both machines of a pair have to be advanced ones.

            [accent]Blasting[]
            Each tile takes 2 seconds, 1.5 ANFO, half a Blast Compound, 30 cryofluid and 7,000 power units. While they blast, a pair needs 3,500 power and 15 cryofluid a second.

            [accent]Dissolving[]
            The same liquids suit the same rock, and a tile still takes 20 of the liquid and leaves 20 waste. It takes 3 seconds a tile for acid-soluble and carbonaceous rock, half that for soluble rock, 1.5 times as long for silicate and 2.5 times as long for hard rock, with 3,500 power units a tile.

            [accent]Wear[]
            0.6% a tile when blasting, 0.3% when dissolving. A long, wide route needs a service on the way: keep [accent]Surge Alloy[] on the belts, or an [accent]Emergency Repair Dispatch Bay[] near.

            !warn No help against cave-ins|It digs faster than supports go up. An 8 wide tunnel has 6 tiles in every row that need one: plan Surge Supports or Surge Superalloy Supports behind the machines.
            """;
    }

    @Override
    public Block create(){
        return advancedBoringMachine = new BoringMachineBlock("advanced-boring-machine"){{
            requirements(Category.production, with(surgeSuperalloy, 80, tungstenCarbide, 100, superconductingMotor, 8, controlUnit, 6));
            health = 2000;
            itemCapacity = 30;
            liquidCapacity = 80f;
            discs = true;
            maxLength = 60;
            maxWidth = 8;
            blastTime = 120f;
            blastPower = 7000f;
            blastCoolant = 30f;
            blastWear = 0.006f;
            dissolveTime = 180f;
            dissolvePower = 3500f;
            dissolveWear = 0.003f;
            explosives = consumeItems(with(anfo, 3, Items.blastCompound, 1));
            tilesPerCharge = 2;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return BoringMachine.boringMachine;
    }

    @Override
    public Content menuAfter(){
        return BoringMachine.boringMachine;
    }
}
