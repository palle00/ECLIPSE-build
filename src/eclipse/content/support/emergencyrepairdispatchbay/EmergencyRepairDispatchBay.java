package eclipse.content.support.emergencyrepairdispatchbay;

import eclipse.content.machines.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.ironoxide.IronOxide.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class EmergencyRepairDispatchBay extends BlockDefinition{
    public static Block repairDispatchBay;

    public EmergencyRepairDispatchBay(){
        name = "Emergency Repair Dispatch Bay";
        description = "Repairs one chosen friendly building quickly, using titanium rods as repair stock (or thermite, which welds twice as much per item). Select the bay, then tap the building to service; tap the bay again to clear. It never repairs an area and never builds.";
        wiki = """
            Repairs one chosen building quickly. Select the bay, then tap the building; tap the bay again to clear. Each chunk of repair uses a titanium rod.

            Set to a [accent]Boring Machine[], it renews its worn parts as well.
            """;
    }

    @Override
    public Block create(){
        return repairDispatchBay = new RepairDispatchBay("emergency-repair-dispatch-bay"){{
            requirements(Category.effect, with(Items.titanium, 80, Items.silicon, 50, industrialBearing, 10, circuitBoard, 5, titaniumGear, 10));
            size = 3;
            health = 600;
            stock = titaniumRod;
            strongStock = thermite;
            consumePower(2f);
            drawer = new DrawMulti(new DrawDefault(), new Animations.DrawMove("-arm"){{ slideX = 4f; period = 150f; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.mendProjector;
    }

    @Override
    public Content menuAfter(){
        return Blocks.mendProjector;
    }
}
