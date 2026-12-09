package eclipse.content.logistics.linebalancer;

import eclipse.content.logistics.*;
import eclipse.content.logistics.controlledsplitter.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static mindustry.type.ItemStack.*;

public class LineBalancer extends BlockDefinition{
    public static Block lineBalancer;

    public LineBalancer(){
        name = "Line Balancer";
        description = "Shares one supply fairly across up to four production lines (every building on its left, front and right): evenly, by ratio, or by priority. Input from the back.\nHandles 40 items/s. Needs power.";
        wiki = """
            A 2x2 splitter that shares one supply fairly between up to four buildings on its left, front and right. Needs power.
            """;
    }

    @Override
    public Block create(){
        return lineBalancer = new ControlledSplitter("line-balancer"){{
            requirements(Category.distribution, with(Items.titanium, 30, Items.silicon, 30, microchip, 6, precisionComponent, 2, controlUnit, 1, superalloyGear, 4));
            size = 2;
            health = 400;
            maxBranches = 4;
            perBuilding = true;
            itemsPerSecond = 40f;
            consumePower(0.3f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return ControlledSplitterDefinition.controlledSplitter;
    }

    @Override
    public Content menuAfter(){
        return ControlledSplitterDefinition.controlledSplitter;
    }
}
