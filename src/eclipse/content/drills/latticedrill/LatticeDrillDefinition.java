package eclipse.content.drills.latticedrill;

import eclipse.content.drills.carbidedrill.*;
import eclipse.defs.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.bromine.Bromine.*;
import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.aetherite.Aetherite.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static mindustry.type.ItemStack.*;

public class LatticeDrillDefinition extends BlockDefinition{
    public static Block latticeDrill;

    public LatticeDrillDefinition(){
        name = "Lattice Drill";
        description = "Place it on an ore patch: once built, it grows a mining lattice over the whole connected patch of that ore (up to 200 tiles, 3 a second), and every covered tile mines into the drill. Building on a covered tile cuts it out. Power use grows with the lattice. Optional coolant (water, cryofluid, liquid nitrogen...) speeds up mining and growth: the colder the coolant, the bigger the boost.";
        wiki = """
            The endgame way to mine a whole ore field with one building. Place the core on the ore you want (it mines the ore most common under it). Once powered, a glowing lattice spreads tile by tile across every connected tile of that ore, up to 200 tiles, and each covered tile mines into the core. A 100-tile copper patch gives about 29 copper per second through one block.
            The lattice only follows the same ore and only free ground: it never crosses to another patch or another ore, and if you build on a covered tile, that tile drops out. Two lattice drills never claim the same tile. Power use grows with the covered area (3 per tile per second on top of the core's base use), so a big patch needs a strong grid.
            Boost it with coolant piped into the core: water gives about 1.6x, cryofluid about 2.35x and liquid nitrogen about 2.65x, on both mining and growth. Corrosive liquids are refused. The drill heads that swing over the patch are just for show; every covered tile mines whether a head is over it or not.

            [accent]Drilling fluid[] from the Chemical Reactor boosts it more than any coolant: 3x.
            """;
    }

    @Override
    public Block create(){
        return latticeDrill = new LatticeDrill("lattice-drill"){{
            requirements(Category.production, with(Items.thorium, 200, Items.phaseFabric, 40, tungstenCarbide, 150, surgeSuperalloy, 120,
                experimentalCore, 6, superconductingMotor, 6));
            size = 3;
            fluids.put(drillingFluid, 3f);
            health = 2200;
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return CarbideDrill.carbideDrill;
    }

    @Override
    public Content menuAfter(){
        return CarbideDrill.carbideDrill;
    }
}
