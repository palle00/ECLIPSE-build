package eclipse.systems;

import arc.*;
import eclipse.setup.*;
import eclipse.ui.*;
import mindustry.game.EventType.*;

import static mindustry.Vars.*;

/**
 * The two Gameplay settings that take back a change ECLIPSE makes to the game: vanilla building costs
 * ({@link VanillaCosts}) and vanilla ores that drop metal ({@link Minerals}). Costs and ore drops belong to the content,
 * which all maps share, so they are put in place every time a map loads.
 * Whoever runs the game decides. Their choice goes into the rules as tags, which clients get with the map, so everyone
 * builds and mines the same. A dedicated server has no settings screen: it keeps the choice in the save it loads.
 */
public class VanillaRules{
    public static final String costsTag = "eclipse-vanilla-costs", oresTag = "eclipse-vanilla-ores";
    static boolean costs, ores;

    public static void init(){
        //before the map's blocks are read; the rules of a joined game or a save are there by then
        Events.on(WorldLoadBeginEvent.class, e -> {
            if(net.client() || headless) useTags();
            else useSettings();
        });
        //a new custom game or sector gets its rules only after its map
        Events.on(WorldLoadEndEvent.class, e -> tagRules());
        Events.on(PlayEvent.class, e -> tagRules());
        //leaving another player's game: the Codex in the menu shows this player's choice again
        Events.on(ResetEvent.class, e -> {
            if(!headless) useSettings();
        });
    }

    /** By this player's settings. */
    public static void useSettings(){
        use(EclipseSettings.vanillaCosts.on(), EclipseSettings.vanillaOres.on());
    }

    /** By the loaded rules: the host's choice. */
    static void useTags(){
        use(state.rules.tags.containsKey(costsTag), state.rules.tags.containsKey(oresTag));
    }

    static void use(boolean vanillaCosts, boolean vanillaOres){
        costs = vanillaCosts;
        ores = vanillaOres;
        VanillaCosts.useVanilla(costs);
        Minerals.useVanillaDrops(ores);
    }

    /** Writes the choice in place into the rules, for clients and saves. */
    static void tagRules(){
        if(net.client() || state.rules.editor) return;
        tag(costsTag, costs);
        tag(oresTag, ores);
    }

    static void tag(String key, boolean on){
        if(on) state.rules.tags.put(key, "true");
        else state.rules.tags.remove(key);
    }
}
