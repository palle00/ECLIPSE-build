package eclipse.content.machines.solarfarm;

import arc.graphics.g2d.*;
import arc.util.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.power.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.glass.Glass.*;
import static mindustry.type.ItemStack.*;

public class SolarFarm extends Machine{
    public static Block solarFarm;

    public SolarFarm(){
        name = "Solar Farm";
        description = "A field of high-purity silicon cells: power without fuel, about four large solar panels in a smaller space. Weaker on dark maps.";
        kind = Kind.electronics;
        wiki = """
            180 power/s in full light from high-purity silicon cells, with no fuel. Like vanilla solar panels it follows the map's lighting and solar settings. Good for outposts that are hard to supply.
            """;
    }

    @Override
    public Block create(){
        return solarFarm = new SolarGenerator("solar-farm"){{
            requirements(Category.power, with(highPuritySilicon, 60, reinforcedGlass, 30, aluminiumPlate, 30, copperWire, 40, Items.lead, 60));
            size = 3;
            drawer = new DrawMulti(new DrawDefault(), new DrawFrames(){
                {
                    frames = 96;
                    interval = 8f;
                }

                //a solar generator has no progress: the panels follow the sun by the game's clock, and lie flat in the dark
                @Override
                public void draw(Building build){
                    Draw.rect(regions[build.warmup() > 0f ? (int)(Time.time / interval) % frames : 0], build.x, build.y);
                }
            });
            health = 500;
            powerProduction = 3f; //180/s in full light (more would make the Large Solar Panel pointless)
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.largeSolarPanel;
    }

    @Override
    public Content menuAfter(){
        return Blocks.largeSolarPanel;
    }
}
