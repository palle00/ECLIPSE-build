package eclipse;

import arc.*;
import arc.files.*;
import arc.util.*;
import eclipse.content.augments.*;
import eclipse.content.drills.latticedrill.*;
import eclipse.content.machines.*;
import eclipse.content.materials.*;
import eclipse.content.turrets.*;
import eclipse.content.units.*;
import eclipse.content.units.robots.*;
import eclipse.defs.*;
import eclipse.logic.*;
import eclipse.qol.blocksearch.*;
import eclipse.qol.common.*;
import eclipse.qol.lineupgrader.*;
import eclipse.qol.livemap.*;
import eclipse.qol.production.*;
import eclipse.qol.turretstats.*;
import eclipse.setup.*;
import eclipse.systems.*;
import eclipse.ui.*;
import eclipse.world.*;
import mindustry.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.game.*;
import mindustry.game.EventType.*;
import mindustry.maps.*;
import mindustry.mod.*;
import mindustry.mod.Mods.*;
import mindustry.world.*;

public class EclipseMod extends Mod{

    /** Whether ECLIPSE added this content: Mindustry prefixes the names of a mod's content with the mod's name. */
    public static boolean owns(MappableContent c){
        return c.name.startsWith("eclipse-");
    }

    /** ECLIPSE as the game loaded it (its files and mod.hjson), or null before mods load and in the tests. */
    public static @Nullable LoadedMod loaded(){
        return Vars.mods == null ? null : Vars.mods.getMod(EclipseMod.class);
    }

    /** The version in mod.hjson, or "" when unknown. */
    public static String version(){
        LoadedMod mod = loaded();
        return mod == null ? "" : mod.meta.version;
    }

    public EclipseMod(){
        CrashLog.init(); //first: ECLIPSE context in the game log if the game crashes, from here on
        EclipseLoading.install();
        QolFonts.provider = EclipseFonts.provider; //the shared screens (production panel, screen fit) in ECLIPSE's sharp text
        EclipseLogic.register(); //esensor, econtrol and recipe instructions (servers parse logic too)
        Corrosion.init();
        Augmentation.init();
        TurretStats.init(); //after Augmentation, so its extra laser damage is counted
        //the status bar on ECLIPSE's crafters, and its rules for the production panel's recipe chains
        MachineStatus.barOn = EclipseMod::owns;
        MachineStatus.install(() -> EclipseSettings.machineStatus.on());
        RecipeTree.usable = job -> (!(job.recipe instanceof Recipe r) || r.onThisPlanet())
            //a metal's mineral that can't be mined here is no way to get the metal
            && !job.in.contains(s -> Minerals.isMineral(s.item) && !RecipeTree.canMine(s.item));
        Milestones.init();
        ZeroDischarge.init();
        Minerals.init(); //every metal is mined as its mineral: applied once all mods' content exists, before it is initialized
        VanillaRules.init();
        EclipseEvent.init();
        RobotAI.registerEvents();
        LatticeDrill.registerEvents();
        //Upgrade Section key and hooks (desktop): registered early so the Controls menu lists the key
        UpgradePlanner.init("eclipse");
        PlacementHints.enabled = () -> EclipseSettings.placementHints.on();
        PlacementHints.init();
        LiquidArrows.init();
        EclipseWiki.registerKey();
        ProductionDialog.registerKey("eclipse");
        StallOverlay.registerKey("eclipse");
        //the production panel links to the Codex, leaves upgrade modules out of its list and shows ECLIPSE's machines' uses
        ProductionDialog.pages = new ProductionDialog.Pages(){
            @Override
            public boolean has(UnlockableContent c){
                return EclipseWiki.hasPage(c);
            }

            @Override
            public void open(UnlockableContent c){
                EclipseWiki.openAt(c, "overview", null);
            }

            @Override
            public void openStopped(Block block, MachineStatus.Status status){
                EclipseWiki.openStopped(block, status);
            }

            @Override
            public void openHome(){
                if(EclipseWiki.instance != null) EclipseWiki.instance.show();
            }
        };
        ProductionDialog.listed = i -> !i.isHidden() && !(i instanceof AugmentModule);
        ProductionDialog.chainBlocks = EclipseMod::owns;
        //custom games on premade Serpulo maps get ECLIPSE ores too (before the renderer caches the floor)
        Events.on(WorldLoadEndEvent.class, e -> {
            EclipseSerpuloGenerator.addToCustomMap();
            ErekirSupport.addOres();
            EnemyMining.refineEnemyStock();
        });

        Events.on(ClientLoadEvent.class, e -> {
            Log.info("[ECLIPSE] client loaded");
            //first, so every ECLIPSE menu is built with the chosen font
            CrashLog.optional("font", FontChoice::apply);
            //optional UI extras that hook into vanilla's UI: one that no longer fits a game update stays off (logged), the game runs on
            CrashLog.optional("settings", EclipseSettings::install);
            CrashLog.optional("settings screen", EclipseSettingsDialog::install);
            CrashLog.optional("compact core display", CompactCoreDisplay::install);
            CrashLog.optional("wiki", EclipseWiki::install);
            CrashLog.optional("pause menu", PauseMenu::install);
            CrashLog.optional("production panel", ProductionDialog::install);
            CrashLog.optional("menu backdrop", MenuBackdrop::install);
            CrashLog.optional("deployment intro", DeploymentIntro::install);
            LiveMap.enabled = EclipseSettings.liveMap::on;
            CrashLog.optional("live map", LiveMap::install);
            BlockSearch.enabled = EclipseSettings.blockSearch::on;
            CrashLog.optional("block search", BlockSearch::install);
            CrashLog.optional("chemistry tab", ChemistryTab::install);
            CrashLog.optional("welcome hint", WelcomeHint::install);
        });

        //developer convenience: showcase.ps1 -Open drops this one-shot flag to jump straight into the showcase map
        Events.on(ClientLoadEvent.class, e -> {
            Fi flag = Vars.dataDirectory.child("eclipse-open-showcase");
            if(!flag.exists()) return;
            flag.delete();
            Map map = Vars.maps.all().find(m -> m.name().equals("ECLIPSE Showcase"));
            if(map != null) Vars.control.playMap(map, map.applyRules(Gamemode.sandbox));
        });
    }

    @Override
    public void loadContent(){
        long start = Time.millis();
        CrashLog.contentLoading();
        Languages.load(); //first: content made from here on takes its texts from the translation
        EclipseItems.load();
        Definitions.loadMaterials(); //every item, liquid and ore (src/eclipse/content/materials/), before anything uses them
        Biomes.load(); //before the blocks that use its floor attribute and the planets' terrain that copies it
        VanillaCosts.load();
        CoreRules.patchVanillaCores();
        EnemyMining.patchVanillaDrills();
        Munitions.load();
        Definitions.load(); //everything else defined in its own folder (src/eclipse/content/machines, turrets, augments, units...), once every item, liquid and status effect exists
        AugmentContent.load(); //after the module families: components in every module's recipe
        FactionWaves.init();
        TunnelExcavation.init(); //after the planets: their ruins are walls too, but not rock
        EclipseTechTree.load();
        EclipseItems.mergeIntoVanilla(); //after the planets: vanilla tungsten and carbide shown everywhere ECLIPSE is, old saves aliased
        ErekirSupport.load();
        UnitPolish.load(); //after every unit exists: pulsing accent lights, drone rotors, wasp wings
        Animations.load(); //after every crafter exists: product-coloured glow and turning parts while working
        Polish.load(); //after Animations: working sounds, lights and effects by kind of machine
        Milestones.loadSound();
        Languages.applyContent(); //the translation's names for content that set its own in code
        MenuOrder.load(); //last: places ECLIPSE content next to its vanilla counterparts in the menus

        Planets.serpulo.generator = new EclipseSerpuloGenerator();
        CrashLog.contentLoaded(start);
    }
}
