package eclipse.content.machines.plasmatorch;

import arc.graphics.*;
import arc.struct.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.flarestack.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.syngas.Syngas.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static mindustry.type.ItemStack.*;

public class PlasmaTorch extends Machine{
    public static Block plasmaTorch;

    public PlasmaTorch(){
        name = "Plasma Torch";
        description = "Breaks any waste or spent catalyst down in a plasma arc into slag (left) and syngas (right). The last resort for what can't be recovered. Tier IV.";
        kind = Kind.electric;
        chemistry = true;
        wiki = """
            An electric arc hotter than any furnace. It takes every waste and spent catalyst there is, from any mod that marks its wastes, and breaks it down: the minerals melt into [accent]slag[] (out of the left), the rest leaves as [accent]syngas[] (out of the right), hydrogen and carbon monoxide.

            Slag goes to the Mineral Separator for its vanadium, chromium and fluorite; syngas becomes methanol in the Pressure Reactor. Nothing is thrown away, so it never resets the zero-discharge milestone: what it makes counts as recovered.

            !warn Last resort|Tier IV power for every recipe. Regenerating a spent catalyst or neutralizing acid is always cheaper; the torch is for what has no better use.
            """;
    }

    @Override
    public Block create(){
        return plasmaTorch = new RecipeCrafter("plasma-torch"){{
            requirements(Category.crafting, with(titaniumPlate, 60, tungstenCarbide, 40, Items.silicon, 60, superalloyFrame, 10, heatingCoil, 12, controlUnit, 4));
            size = 3;
            health = 900;
            itemCapacity = 20;
            liquidCapacity = 40f;
            autoSelect = true;
            //one turn of the tub: 80 frames x 3 ticks
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){{ frames = 80; interval = 3f; sine = false; }},
                new Animations.DrawWarmFrames("-jet", 6, 3f){{ lightRadius = 45f; lightColor = Color.valueOf("8ad8ff"); }});
            //one recipe per waste and spent catalyst, from every mod: made when the block initializes
            generate = self -> {
                Seq<UnlockableContent> wastes = Chemistry.wastes.toSeq().sort(c -> c.id + (c instanceof Liquid ? 10000 : 0));
                for(UnlockableContent c : wastes){
                    Recipe r = c instanceof Item item ? recipe(4, 60f, with(item, 2), ItemStack.empty) : recipe(4, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(c, 6f / 60f);
                    r.liquidsOut(Liquids.slag, 3f / 60f, syngas, 3f / 60f).sides(1, 3).named(c);
                }
            };
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return FlareStack.flareStack;
    }

    @Override
    public Content menuAfter(){
        return FlareStack.flareStack;
    }
}
