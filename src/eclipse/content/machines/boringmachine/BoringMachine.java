package eclipse.content.machines.boringmachine;

import eclipse.content.machines.*;
import eclipse.content.machines.Polish.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;

import static eclipse.content.materials.EclipseItems.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.nitrogenchemistry.NitrogenChemistry.*;
import static mindustry.type.ItemStack.*;

public class BoringMachine extends Machine{
    public static Block boringMachine;

    public BoringMachine(){
        name = "Boring Machine";
        description = "Digs tunnels through natural rock. Place two on opposite sides, facing each other, link them and start: they blast their way towards each other, or dissolve the rock with a liquid that suits it. Tunnels wider than 2 tiles need supports.";
        kind = Kind.grind;
        wiki = """
            Two of them dig a tunnel through natural rock, up to 30 tiles long and 2 or 4 wide. The tunnel is permanent: build in it, run belts through it, or dig on from it. The rock itself is lost; it gives no ore.

            1. Place a machine against the rock, with both front tiles touching it, and a second one on the other side facing the first.
            2. Tap one, then the other, to link them.
            3. Set the [accent]width[] and how to dig. The menu shows the tiles, the time and what it takes.
            4. Supply [accent]both[] machines and press Start.

            If one machine runs out of anything, both wait and keep their progress. When a machine is destroyed, put a new one in the same place and the job goes on.

            [accent]Blasting[]
            Works on all rock. Each tile takes 5 seconds, 1 ANFO, 15 cryofluid and 3,000 power units; every fourth tile takes a Blast Compound to set off the ANFO.

            [accent]Dissolving[]
            Pump in a liquid that dissolves the rock and the machines need no explosives, half the power and wear half as much. Each tile takes 20 of the liquid and leaves 20 waste, which has to be led away.
            - [accent]Soluble rock[] (snow, ice, salt, shale, sand, dirt): water or brine, 4 seconds a tile, leaves wastewater.
            - [accent]Acid-soluble rock[] (ferric, red and yellow stone, regolith): hydrochloric or sulfuric acid, 8 seconds, leaves acidic waste.
            - [accent]Carbonaceous rock[] (carbon, graphitic, arkyic and spore walls): hydrogen peroxide or nitric acid, 8 seconds, leaves wastewater.
            - [accent]Silicate rock[] (stone, dacite, rhyolite and most others): sodium hydroxide, 12 seconds, leaves wastewater.
            - [accent]Hard rock[] (beryllic stone, red diamond): hydrogen fluoride, 20 seconds, leaves acidic waste.

            The colours on the route show which rock is where. Rock that the chosen liquid can't dissolve is blasted, so a mixed route still needs explosives.

            [accent]Wear[]
            Every tile wears both machines: 0.4% when blasting, 0.2% when dissolving. From 60% they smoke and work a quarter slower, at 100% they stop. Menders don't help. Deliver [accent]Surge Alloy[], each takes 10% away, or set an [accent]Emergency Repair Dispatch Bay[] to the machine.

            [accent]Supports[]
            Dug tiles next to rock carry themselves. Every other tile needs a [accent]support[] near it, so a tunnel 2 tiles wide needs none and a 4 wide one needs a Titanium Support every few tiles. The machines hold the rock within 8 tiles of their cutters and let go a minute after they finish.

            [accent]Where it can't dig[]
            The dark band along the edge of the map, near enemy cores and in enemy drop zones. A route needs at least 3 rows of rock, unless it only removes an outcrop: a formation of up to 60 tiles can be cleared completely and never caves in. Trees and metal ruins are not rock.

            !warn A tunnel is a way in|Ground enemies take a tunnel when it is the shorter way to your core. Wall it off or defend it.

            !tip Halls|Dig several routes side by side. To turn a corner, place a machine inside the first tunnel, facing its wall. To widen a tunnel, link the same two machines again with a larger width.
            """;
    }

    @Override
    public Block create(){
        return boringMachine = new BoringMachineBlock("boring-machine"){{
            requirements(Category.production, with(Items.surgeAlloy, 60, Items.titanium, 120, tungstenCarbide, 40, industrialBearing, 10, permanentMagnetMotor, 6));
            health = 900;
            itemCapacity = 20;
            liquidCapacity = 30f;
            explosives = consumeItems(with(anfo, 4, Items.blastCompound, 1));
        }};
    }

    @Override
    public UnlockableContent researchAfter(){
        return anfo;
    }

    @Override
    public Content menuAfter(){
        return Blocks.blastDrill;
    }
}
