package eclipse.systems;

import arc.*;
import arc.files.*;
import arc.struct.*;
import eclipse.content.materials.tungsten.*;
import eclipse.qol.production.*;
import eclipse.setup.*;
import eclipse.test.*;
import eclipse.ui.*;
import mindustry.content.*;
import mindustry.content.TechTree.*;
import mindustry.ctype.*;
import mindustry.game.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.io.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.*;
import mindustry.world.blocks.ConstructBlock.*;
import mindustry.world.blocks.environment.*;
import mindustry.world.blocks.storage.CoreBlock.*;
import org.junit.jupiter.api.*;

import static eclipse.content.materials.copper.Copper.*;
import static eclipse.content.materials.machineparts.MachineParts.*;
import static eclipse.content.materials.titanium.Titanium.*;
import static eclipse.test.TestGame.*;
import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * The settings for vanilla building costs and vanilla ores: off by default, decided by the host, put in place when a map
 * loads and taken back by the next one. The tests run headless, as a dedicated server does, so a map's tags decide.
 */
class VanillaRulesTest{
    static Block[] costly;

    @BeforeAll
    static void boot(){
        TestGame.boot();
        costly = new Block[]{Blocks.blastDrill, Blocks.thoriumReactor, Blocks.impactReactor, Blocks.largeSolarPanel};
    }

    @AfterEach
    void eclipsesOwnRulesAgain(){
        Core.settings.put(EclipseSettings.vanillaCosts.key, false);
        Core.settings.put(EclipseSettings.vanillaOres.key, false);
        VanillaRules.use(false, false);
    }

    @Test
    void aNewGameHasEclipsesCostsAndMinerals(){
        assertFalse(EclipseSettings.vanillaCosts.on() || EclipseSettings.vanillaOres.on(), "a vanilla setting is on by default");
        world(10, 10);
        for(Block b : costly) assertTrue(partsIn(b).any(), () -> b.name + " has no ECLIPSE part in its cost");
        assertSame(chalcocite, Blocks.oreCopper.itemDrop, "copper ore");
        assertFalse(state.rules.tags.containsKey(VanillaRules.costsTag) || state.rules.tags.containsKey(VanillaRules.oresTag), "tagged with the settings off");
    }

    @Test
    void vanillaCostsHaveNoEclipsePartsAndComeBackExactly(){
        ObjectMap<Block, ItemStack[]> costs = new ObjectMap<>();
        ObjectFloatMap<Block> times = new ObjectFloatMap<>();
        for(Block b : costly){
            costs.put(b, b.requirements);
            times.put(b, b.buildTime);
        }
        float heater = Blocks.electricHeater.consPower.usage;

        VanillaRules.use(true, false);
        for(Block b : costly){
            assertTrue(partsIn(b).isEmpty(), () -> b.name + " still costs " + partsIn(b));
            assertTrue(b.requirements.length > 0 && b.buildTime > 0f && b.buildTime < times.get(b, 0f), () -> b.name + " takes " + b.buildTime + " ticks to build");
        }
        assertEquals(100f / 60f, Blocks.electricHeater.consPower.usage, 0.0001f, "the Electric Heater's own power use");
        assertSame(chalcocite, Blocks.oreCopper.itemDrop, "the cost setting changed the ores");

        VanillaRules.use(false, false);
        for(Block b : costly){
            assertSame(costs.get(b), b.requirements, () -> b.name + "'s cost didn't come back");
            assertEquals(times.get(b, 0f), b.buildTime, 0.001f, () -> b.name + "'s build time didn't come back");
        }
        assertEquals(heater, Blocks.electricHeater.consPower.usage, "the Electric Heater's power use didn't come back");
    }

    @Test
    void vanillaOresDropMetalAndEclipsesOwnStillDropMinerals(){
        ObjectMap<Block, Item> drops = drops();
        ObjectMap<Block, String> names = new ObjectMap<>();
        for(Block b : drops.keys()) names.put(b, b.localizedName);

        VanillaRules.use(false, true);
        assertSame(Items.copper, Blocks.oreCopper.itemDrop, "copper ore");
        assertSame(Items.titanium, Blocks.oreTitanium.itemDrop, "titanium ore");
        assertSame(Items.beryllium, Blocks.wallOreBeryllium.itemDrop, "beryllium ore wall");
        assertSame(Tungsten.wolframite, Tungsten.oreTungsten.itemDrop, "ECLIPSE's tungsten ore");
        assertSame(DependentMod.zincblende, DependentMod.oreZinc.itemDrop, "another mod's ore");
        assertEquals(Items.copper.localizedName, Blocks.oreCopper.localizedName, "copper ore's name");
        for(Block b : content.blocks()){
            if(b.minfo.mod == null && b.itemDrop != null) assertFalse(Minerals.isMineral(b.itemDrop), () -> b.name + " still drops " + b.itemDrop.name);
        }
        //the Codex doesn't claim otherwise
        assertNull(WikiTexts.mineralFacts(Items.copper), "copper's page still says it is mined as a mineral");
        assertTrue(WikiTexts.mineralFacts(chalcocite).contains(Items.copper.localizedName), "chalcocite's page doesn't explain why nothing drops it");

        VanillaRules.use(false, false);
        assertEquals(drops, drops(), "the ores' drops didn't come back");
        for(var e : names) assertEquals(e.value, e.key.localizedName, () -> e.key.name + "'s name didn't come back");
    }

    @Test
    void theHostsChoiceReachesClientsAndSavesThroughTheRules(){
        world(20, 20);
        Core.settings.put(EclipseSettings.vanillaCosts.key, true);
        Core.settings.put(EclipseSettings.vanillaOres.key, true);
        VanillaRules.useSettings();
        //a new game: its rules come after its map
        state.rules = new Rules();
        Events.fire(new PlayEvent());
        assertTrue(state.rules.tags.containsKey(VanillaRules.costsTag) && state.rules.tags.containsKey(VanillaRules.oresTag), () -> "tags: " + state.rules.tags);

        for(int x = 9; x < 13; x++) for(int y = 9; y < 13; y++) world.tile(x, y).setOverlay(Blocks.oreCopper);
        place(Blocks.mechanicalDrill, 10, 10);
        Fi file = Fi.tempFile("eclipse-vanilla-rules");
        SaveIO.write(file);

        world(10, 10); //a game without them in between
        assertSame(chalcocite, Blocks.oreCopper.itemDrop, "the next map kept the last one's ores");
        assertTrue(partsIn(Blocks.blastDrill).any(), "the next map kept the last one's costs");

        //a client and a dedicated server go by the tags, whatever their own settings are
        Core.settings.put(EclipseSettings.vanillaCosts.key, false);
        Core.settings.put(EclipseSettings.vanillaOres.key, false);
        SaveIO.load(file);
        assertTrue(partsIn(Blocks.blastDrill).isEmpty(), "the loaded map has ECLIPSE's costs");
        state.set(mindustry.core.GameState.State.playing);
        Building drill = world.build(10, 10);
        step(1200);
        assertTrue(drill.items.get(Items.copper) > 0, () -> "the drill holds " + drill.items);
        assertEquals(0, drill.items.get(chalcocite), "the drill mined the mineral");
    }

    @Test
    void aHalfBuiltBlockIsFinishedAtTheNewCost(){
        for(boolean vanilla : new boolean[]{true, false}){
            world(30, 30);
            VanillaRules.use(!vanilla, false);
            CoreBuild core = (CoreBuild)place(Blocks.coreNucleus, 20, 20);
            for(ItemStack s : with(Blocks.blastDrill.requirements, ItemStack.with(industrialBearing, 20, titaniumGear, 20))) core.items.set(s.item, 2000);
            Tile site = world.tile(6, 6);
            site.setBlock(ConstructBlock.get(Blocks.blastDrill.size), Team.sharded, 0);
            ConstructBuild build = (ConstructBuild)site.build;
            build.setConstruct(Blocks.air, Blocks.blastDrill);
            Unit builder = UnitTypes.alpha.create(Team.sharded);
            for(int i = 0; i < 5; i++) build.construct(builder, core, 0.1f, null);

            VanillaRules.use(vanilla, false);
            for(int i = 0; i < 40 && site.build == build; i++) build.construct(builder, core, 0.1f, null);
            assertSame(Blocks.blastDrill, site.block(), () -> "not finished with vanilla costs " + vanilla + ": " + build.progress);
        }
    }

    @Test
    void whatAMapsOwnPatchChangedStays(){
        ItemStack[] ours = Blocks.blastDrill.requirements, patched = ItemStack.with(Items.copper, 1);
        Blocks.blastDrill.requirements = patched;
        Blocks.oreCopper.itemDrop = Items.scrap;
        try{
            VanillaRules.use(true, true);
            assertSame(patched, Blocks.blastDrill.requirements, "a patched cost was replaced");
            assertSame(Items.scrap, Blocks.oreCopper.itemDrop, "a patched ore was replaced");
        }finally{
            Blocks.blastDrill.requirements = ours;
            Blocks.oreCopper.itemDrop = chalcocite;
        }
    }

    @Test
    void nothingToResearchOrBuildWithIsOutOfReachWithVanillaOres(){
        ObjectSet<UnlockableContent> normally = obtainable();
        VanillaRules.use(true, true);
        ObjectSet<UnlockableContent> vanilla = obtainable();

        ObjectSet<UnlockableContent> needed = new ObjectSet<>();
        for(TechNode node : TechTree.all) if(node.content instanceof Item || node.content instanceof Liquid) needed.add(node.content);
        for(Block b : content.blocks()) if(b.isVisible()) for(ItemStack s : b.requirements) needed.add(s.item);
        assertTrue(normally.contains(Items.copper) && normally.size > 100, () -> "only " + normally.size + " materials are obtainable: the check is broken");
        Seq<String> lost = needed.toSeq().select(c -> normally.contains(c) && !vanilla.contains(c)).map(c -> c.name);
        assertTrue(lost.isEmpty(), () -> "out of reach with vanilla ores: " + lost);
    }

    /** Everything that can be mined, pumped or made from that, on all maps together. */
    static ObjectSet<UnlockableContent> obtainable(){
        ObjectSet<UnlockableContent> have = new ObjectSet<>();
        for(Block b : content.blocks()){
            if((b instanceof Floor || b instanceof StaticWall) && b.itemDrop != null) have.add(b.itemDrop);
            if(b instanceof Floor f && f.liquidDrop != null) have.add(f.liquidDrop);
        }
        for(int size = -1; size != have.size; ){
            size = have.size;
            for(Block b : content.blocks()){
                if(!b.isVisible()) continue;
                for(MachineIO job : MachineIO.jobs(b)){
                    if(job.in.contains(s -> !have.contains(s.item)) || job.liqIn.contains(l -> !have.contains(l.liquid))) continue;
                    if(job.catalyst != null && !have.contains(job.catalyst)) continue;
                    job.out.each(s -> have.add(s.item));
                    job.liqOut.each(l -> have.add(l.liquid));
                    if(job.spentCatalyst != null) have.add(job.spentCatalyst);
                }
            }
        }
        return have;
    }

    static Seq<Item> partsIn(Block b){
        return Seq.with(b.requirements).map(s -> s.item).select(i -> i.minfo.mod != null);
    }

    static ObjectMap<Block, Item> drops(){
        ObjectMap<Block, Item> drops = new ObjectMap<>();
        for(Block b : content.blocks()) if(b.itemDrop != null) drops.put(b, b.itemDrop);
        return drops;
    }

    static ItemStack[] with(ItemStack[] a, ItemStack[] b){
        return new Seq<>(a).addAll(b).toArray(ItemStack.class);
    }
}
