package eclipse.content.machines.modulerecyclingfacility;

import arc.graphics.*;
import eclipse.content.augments.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.aetheritemoduleforge.*;
import eclipse.content.machines.basicmoduleassembler.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class ModuleRecyclingFacility extends Machine{
    public static Block moduleRecycler;

    public ModuleRecyclingFacility(){
        name = "Module Recycling Facility";
        description = "Dismantles unwanted modules and recovers half of the materials used to make them.";
        kind = Kind.assembler;
        wiki = """
            Dismantles unwanted modules and returns half of their materials.
            """;
    }

    @Override
    public Block create(){
        return moduleRecycler = new ModuleRecycler("module-recycling-facility"){{
            requirements(Category.crafting, with(Items.copper, 60, Items.lead, 60, Items.silicon, 40, Items.graphite, 30, copperGear, 20, titaniumGear, 10));
            size = 2;
            //the module rides into the drum once per craft
            drawer = new DrawMulti(new DrawDefault(),
                new DrawModuleWork.Shredded(75, 33f, 17f){{ start = 0.12f; endY = 49f; nip = 35f; }},
                new DrawGlowRegion(){{ color = Color.valueOf("ffc870"); }});
            health = 320;
            consumePower(1f);
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return BasicModuleAssembler.basicModuleAssembler;
    }

    @Override
    public Content menuAfter(){
        return AetheriteModuleForge.aetheriteForge;
    }
}
