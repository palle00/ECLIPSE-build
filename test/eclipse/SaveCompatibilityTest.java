package eclipse;

import arc.files.*;
import arc.struct.*;
import arc.util.io.*;
import eclipse.content.augments.*;
import eclipse.content.machines.*;
import eclipse.content.machines.RecipeCrafter.*;
import eclipse.content.materials.*;
import eclipse.content.planets.hive.*;
import eclipse.content.planets.ironhold.*;
import eclipse.content.planets.tide.*;
import eclipse.setup.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.core.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.io.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.distribution.*;
import mindustry.world.blocks.environment.*;
import mindustry.world.meta.*;
import org.junit.jupiter.api.*;

import java.io.*;

import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** Saves keep working: every building survives a save, and saves and schematics from older ECLIPSE versions still load. */
class SaveCompatibilityTest{
    /** A save and a schematic made with ECLIPSE 1.1, and what each building in the save held (test/fixtures). */
    static final Fi fixtures = new Fi("test/fixtures");

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    @Test
    void everyBuildingComesBackFromASaveExactlyAsItWas() throws IOException{
        //one of every ECLIPSE building, compared byte for byte; state that isn't at its default is what a lost field shows up
        //in, so universal machines get a recipe, an overclock and used-up counters, and module assemblers a module
        Seq<Block> blocks = content.blocks().select(b -> b.name.startsWith("eclipse-") && b.hasBuilding() && b.buildVisibility != BuildVisibility.hidden
            && !(b instanceof Floor) && !(b instanceof StaticWall) && !(b instanceof Prop));
        int spacing = blocks.max(b -> b.size).size + 2, columns = 14;
        world(columns * spacing + 4, (blocks.size / columns + 1) * spacing + 4);
        Seq<Building> placed = new Seq<>();
        for(int i = 0; i < blocks.size; i++){
            Block b = blocks.get(i);
            Building build = place(b, 3 + (i % columns) * spacing, 3 + (i / columns) * spacing);
            if(build instanceof RecipeBuild r && ((RecipeCrafter)b).recipes.any()){
                r.configure(RecipeCrafter.configOf(((RecipeCrafter)b).recipes.first(), 1));
                r.pressure = 0.5f;
                r.catalystUses = 3;
                r.filterUses = 2;
                r.crucibleUses = 1;
            }
            if(build instanceof ModuleAssembler.AssemblerBuild a) a.configure(((ModuleAssembler)b).modules().first());
            placed.add(build);
        }
        step(1);
        ObjectMap<Integer, byte[]> before = new ObjectMap<>();
        for(Building b : placed) before.put(b.pos(), bytes(b));

        Fi file = Fi.tempFile("eclipse-roundtrip");
        SaveIO.write(file);
        SaveIO.load(file);

        Seq<String> changed = new Seq<>();
        for(Building b : placed){
            Building loaded = world.build(b.pos());
            if(loaded == null || loaded.block != b.block) changed.add(b.block.name + " is gone");
            else if(!java.util.Arrays.equals(before.get(b.pos()), bytes(loaded))) changed.add(b.block.name + " (save version " + b.version() + ")");
        }
        assertTrue(changed.isEmpty(), () -> "read back differently from how they were written: " + changed);
    }

    /** A building's save data, as the game writes it into a save. */
    static byte[] bytes(Building b){
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        b.writeAll(new Writes(new DataOutputStream(out)));
        return out.toByteArray();
    }

    @Test
    void aSaveFromEclipse11LoadsWithEveryMachineInPlace(){
        //each line of the expected file: block x y rotation config | items | liquids
        SaveIO.load(fixtures.child("eclipse-1.1.msav"));
        for(String line : fixtures.child("eclipse-1.1-expected.txt").readString().split("\n")){
            if(line.isBlank()) continue;
            String[] parts = line.split("\\|", -1), head = parts[0].trim().split(" ");
            Block block = content.block(head[0]);
            if(block == null) continue; //content removed since: the game drops it
            Tile t = world.tile(Integer.parseInt(head[1]), Integer.parseInt(head[2]));
            String where = head[0] + " at " + head[1] + "," + head[2];
            assertSame(block, t.block(), () -> where + " is now " + t.block().name);
            String config = head[4];
            if(t.build instanceof RecipeBuild r && !config.equals("null")){
                //the same recipe, one whose product changed (an alias), or one that moved (the machine says where)
                boolean same = config.equals(String.valueOf(r.config())) || r.recipe != null && ((RecipeCrafter)r.block).recipeOf(config) == r.recipe;
                assertTrue(same || r.movedTo != null, () -> where + " had " + config + ", now " + r.config());
            }else if(t.build instanceof RecipeBuild r){
                assertTrue(r.recipe != null || ((RecipeCrafter)r.block).autoSelect, () -> where + " became a universal machine but runs no recipe");
            }
            for(String entry : parts[1].trim().split(" ")){
                if(entry.isEmpty()) continue;
                String[] kv = entry.split("=");
                Item item = content.item(kv[0]);
                if(item != null) assertEquals(Integer.parseInt(kv[1]), t.build.items.get(item), () -> where + ": " + kv[0]);
            }
            for(String entry : parts[2].trim().split(" ")){
                if(entry.isEmpty()) continue;
                String[] kv = entry.split("=");
                Liquid liquid = content.liquid(kv[0]);
                if(liquid != null) assertEquals(Float.parseFloat(kv[1]), t.build.liquids.get(liquid), 0.5f, () -> where + ": " + kv[0]);
            }
        }
    }

    @Test
    void aFullBridgeFromEclipse11StillRuns() throws IOException{
        //up to 1.1.1 a bridge conveyor held 30 items instead of the game's 14
        BufferedItemBridge bridge = (BufferedItemBridge)Blocks.itemBridge;
        int capacity = bridge.bufferCapacity;
        Fi file = Fi.tempFile("eclipse-full-bridge");
        bridge.bufferCapacity = 30;
        try{
            world(20, 20);
            itemSource(4, 10, Items.copper);
            Building from = place(bridge, 5, 10), to = place(bridge, 8, 10);
            from.configure(to.pos());
            step(60 * 10); //nothing takes the items at the other end, so the bridge fills up
            SaveIO.write(file);
        }finally{
            bridge.bufferCapacity = capacity;
        }

        SaveIO.load(file);
        state.set(GameState.State.playing);
        Building vault = place(Blocks.vault, 10, 10);
        step(60 * 4);
        assertTrue(vault.items.get(Items.copper) > 40, () -> "the bridge only passed on " + vault.items.get(Items.copper) + " items");
    }

    @Test
    void aSchematicFromEclipse11FindsEveryMachinesRecipe() throws IOException{
        Schematic s = Schematics.read(fixtures.child("eclipse-1.1.msch"));
        for(Schematic.Stile st : s.tiles){
            if(!(st.block instanceof RecipeCrafter rc) || st.config == null) continue;
            assertTrue(rc.recipeOf(st.config) != null || rc.movedTo(st.config) != null, () -> st.block.name + ": " + st.config + " not found");
        }
    }

    @Test
    void savesWithEclipseTungstenAndCarbideLoadThemAsVanillas(){
        //ECLIPSE's own tungsten and carbide became vanilla's: old saves' item names must map onto them
        assertSame(Items.tungsten, EclipseItems.tungsten, "ECLIPSE still has its own tungsten");
        assertSame(Items.carbide, EclipseItems.tungstenCarbide, "ECLIPSE still has its own carbide");
        assertNull(content.item("eclipse-tungsten"), "eclipse-tungsten still exists");
        assertSame(Items.tungsten, content.item(SaveFileReader.mapFallback("eclipse-tungsten")), "what eclipse-tungsten loads as");
        assertSame(Items.carbide, content.item(SaveFileReader.mapFallback("eclipse-tungsten-carbide")), "what eclipse-tungsten-carbide loads as");
        assertTrue(Items.tungsten.isOnPlanet(Planets.serpulo) && Items.carbide.isOnPlanet(IronholdPlanet.ironhold), "the merged items are hidden on Serpulo or the ECLIPSE planets");
    }

    @Test
    void aSaveOnEachEclipsePlanetLoadsBackAsTheSamePlace() throws IOException{
        for(Planet p : new Planet[]{TidePlanet.tide, HivePlanet.hive, IronholdPlanet.ironhold}){
            world(20, 20);
            Sector sector = p.sectors.get(p.startSector);
            world.loadSector(sector);
            FactionWaves.apply(); //as the game's PlayEvent does when a sector starts
            String waves = state.rules.tags.get(FactionWaves.tag);
            int spawns = state.rules.spawns.size, width = world.width(), height = world.height();
            Block floor = world.tile(width / 2, height / 2).floor();
            Fi file = Fi.tempFile("eclipse-planet-save");
            SaveIO.write(file);

            world(20, 20); //somewhere else in between, so nothing can just stay in memory
            SaveIO.load(file);
            String name = p.name;
            assertSame(sector, state.rules.sector, () -> name + ": the save came back on another sector");
            assertSame(p, state.rules.planet, () -> name + ": the save came back on another planet");
            assertTrue(world.width() == width && world.height() == height && world.tile(width / 2, height / 2).floor() == floor, () -> name + ": the map changed");
            assertNotNull(state.rules.defaultTeam.core(), () -> name + ": no core after loading");
            assertEquals(waves, state.rules.tags.get(FactionWaves.tag), () -> name + ": the faction waves changed");
            assertEquals(spawns, state.rules.spawns.size, () -> name + ": the number of wave groups changed");
        }
    }
}
