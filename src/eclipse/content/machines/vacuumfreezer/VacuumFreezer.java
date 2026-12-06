package eclipse.content.machines.vacuumfreezer;

import arc.graphics.*;
import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import eclipse.content.machines.cryogeniccondenser.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.draw.*;

import static eclipse.content.materials.petrochemicals.Petrochemicals.*;
import static eclipse.content.materials.airgases.AirGases.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static eclipse.content.materials.propellants.Propellants.*;
import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.aluminium.Aluminium.*;
import static eclipse.content.materials.electronics.Electronics.*;
import static eclipse.content.materials.glass.Glass.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.superalloy.Superalloy.*;
import static eclipse.content.materials.surgesuperalloy.SurgeSuperalloy.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.content.materials.tungsten.Tungsten.*;
import static mindustry.type.ItemStack.*;

public class VacuumFreezer extends Machine{
    public static Block vacuumFreezer;

    public VacuumFreezer(){
        name = "Vacuum Freezer";
        description = "Cools hot metal and glass from the ECLIPSE furnaces with cryofluid so it can be used. With nothing selected it cools whatever arrives. Titanium, silicon and glass need tier II power, superalloy, tungsten carbide and aluminium tier III, surge superalloy tier V. Also dinitrogen tetroxide and oxyliquit (tier III).";
        kind = Kind.cryo;
        wiki = """
            Midgame and later metals leave their furnace hot and can't be used until they are cooled. The vacuum freezer quenches them in a vacuum chamber with cryofluid, which it uses up. With nothing selected it cools whatever hot material arrives, so one freezer can take a mixed belt; select one to cool only that. Titanium, silicon, metaglass and reinforced glass need tier II power (120/s); superalloy, tungsten carbide and aluminium tier III (480/s); surge superalloy tier V. Vanilla machines' titanium, silicon and metaglass are never hot.

            !tip One freezer, many furnaces|It cools 2 hot superalloy per second, as much as three Blast Furnaces make. With nothing selected it takes a mixed belt of hot metals.

            [accent]Dinitrogen tetroxide[] (nitrogen dioxide cooled with cryofluid) and [accent]oxyliquit[] (petroleum coke soaked in oxygen condensed with liquid nitrogen) (tier III).
            """;
    }

    @Override
    public Block create(){
        //Its cost must not need any of the metals it cools.
        return vacuumFreezer = new RecipeCrafter("vacuum-freezer"){{
            requirements(Category.crafting, with(Items.titanium, 80, Items.lead, 60, Items.metaglass, 40, Items.silicon, 40, pressureCasing, 10, industrialBearing, 5));
            size = 3;
            health = 650;
            itemCapacity = 20;
            liquidCapacity = 30f;
            autoSelect = true; //nothing selected: cools whatever hot metal arrives, so a mixed belt never jams it
            recipe(3, 30f, with(hotSuperalloy, 1), with(superalloy, 1)).liquidsIn(Liquids.cryofluid, 3f / 60f);
            recipe(3, 30f, with(hotTungstenCarbide, 1), with(tungstenCarbide, 1)).liquidsIn(Liquids.cryofluid, 3f / 60f);
            recipe(3, 30f, with(hotAluminium, 1), with(aluminium, 1)).liquidsIn(Liquids.cryofluid, 2f / 60f);
            recipe(5, 60f, with(hotSurgeSuperalloy, 1), with(surgeSuperalloy, 1)).liquidsIn(Liquids.cryofluid, 6f / 60f);
            //tier II: the ECLIPSE routes to vanilla materials
            recipe(2, 30f, with(hotTitanium, 2), with(Items.titanium, 2)).liquidsIn(Liquids.cryofluid, 1f / 60f);
            //2NO2 -> N2O4 when cooled
            recipe(3, 60f, ItemStack.empty, ItemStack.empty).liquidsIn(nitrogenDioxide, 6f / 60f, Liquids.cryofluid, 1f / 60f).liquidsOut(dinitrogenTetroxide, 3f / 60f);
            recipe(3, 60f, with(petroleumCoke, 2), with(oxyliquit, 2)).liquidsIn(oxygen, 6f / 60f, liquidNitrogen, 2f / 60f);
            recipe(2, 30f, with(hotSilicon, 4), with(Items.silicon, 4)).liquidsIn(Liquids.cryofluid, 1f / 60f);
            recipe(2, 30f, with(hotMetaglass, 3), with(Items.metaglass, 3)).liquidsIn(Liquids.cryofluid, 1f / 60f);
            recipe(2, 30f, with(hotReinforcedGlass, 1), with(reinforcedGlass, 1)).liquidsIn(Liquids.cryofluid, 1f / 60f);
            craftEffect = Fx.freezing;
            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawLiquidTile(Liquids.cryofluid, 4f), new DrawDefault(),
                Animations.spin("-pump", 9f, -9f, -9f),
                    new DrawParticles(){{ color = Color.valueOf("e8f6ff"); x = 0f; particles = 8; particleRad = 4.5f; particleSize = 1.3f;
                    particleLife = 90f; alpha = 0.45f; }});
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return Blocks.cryofluidMixer;
    }

    @Override
    public Content menuAfter(){
        return CryogenicCondenser.cryogenicCondenser;
    }
}
