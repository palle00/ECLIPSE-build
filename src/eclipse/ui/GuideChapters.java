package eclipse.ui;

import arc.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.planets.hive.*;
import eclipse.content.planets.ironhold.*;
import eclipse.content.planets.tide.*;
import eclipse.setup.*;
import mindustry.content.*;
import mindustry.game.*;
import mindustry.type.*;
import mindustry.world.*;

import static mindustry.Vars.*;

/**
 * Plain data behind the wiki's guides and unit pages, kept out of the UI so the tests can check it:
 * - guide texts split into chapters at lines starting with "## " (the text before the first one is the first chapter);
 * - each paragraph's kind: a callout ("!tip Title|text", "!warn ...", "!next ..."), a heading line, or plain text;
 * - a chapter's checklist ("!check" lines), which ticks itself from the player's base;
 * - code blocks (lines between two ``` lines): logic programs the wiki copies when tapped;
 * - when each enemy unit comes, read from the faction wave lists.
 */
public class GuideChapters{
    public static class Chapter{
        public String title, body;
        /** Checklist rows, from the chapter's "!check" lines: a block name, then optionally "What to do|Why". */
        public final Seq<String> checks = new Seq<>();
    }

    public static Seq<Chapter> parse(String title, String text){
        Seq<Chapter> out = new Seq<>();
        Chapter cur = new Chapter();
        cur.title = title;
        StringBuilder body = new StringBuilder();
        boolean code = false;
        for(String line : text.split("\n", -1)){
            if(isFence(line)) code = !code;
            if(!code && line.startsWith("## ")){
                cur.body = body.toString().trim();
                if(!cur.body.isEmpty() || out.any()) out.add(cur);
                cur = new Chapter();
                cur.title = line.substring(3).trim();
                body.setLength(0);
                continue;
            }
            if(!code && line.startsWith("!check ")){
                cur.checks.add(line.substring(7).trim());
                continue;
            }
            body.append(line).append('\n');
        }
        cur.body = body.toString().trim();
        out.add(cur);
        return out;
    }

    /** Text split at its code blocks: even entries are text, odd ones the code between two ``` lines. */
    public static Seq<String> splitCode(String text){
        Seq<String> parts = new Seq<>();
        StringBuilder part = new StringBuilder();
        for(String line : text.split("\n", -1)){
            if(isFence(line)){
                parts.add(part.toString());
                part.setLength(0);
            }else{
                if(part.length() > 0) part.append('\n');
                part.append(line);
            }
        }
        parts.add(part.toString());
        return parts;
    }

    static boolean isFence(String line){
        return line.trim().startsWith("```");
    }

    /** A paragraph of guide or page text: 0 plain, 1 tip, 2 warning, 3 what comes next. */
    public static int calloutKind(String paragraph){
        if(paragraph.startsWith("!tip ")) return 1;
        if(paragraph.startsWith("!warn ")) return 2;
        if(paragraph.startsWith("!next ")) return 3;
        return 0;
    }

    /** A callout's title and text ("!tip Title|text"), or a checklist row's ("What to do|Why"). */
    public static class Callout{
        public final String title, text;

        public Callout(String title, String text){
            this.title = title;
            this.text = text;
        }
    }

    /** Title and text of a callout paragraph ("!tip Title|text"), or of a checklist row after its block name. */
    public static Callout callout(String paragraph){
        String rest = paragraph.substring(paragraph.indexOf(' ') + 1);
        int bar = rest.indexOf('|');
        return bar < 0 ? new Callout("", rest) : new Callout(rest.substring(0, bar), rest.substring(bar + 1));
    }

    /** The block a checklist row asks for. */
    public static @Nullable Block checkBlock(String check){
        int space = check.indexOf(' ');
        return content.block(space < 0 ? check : check.substring(0, space));
    }

    /** How many of this block the player's team has (-1 outside a game). */
    public static int built(Block b){
        if(!state.isGame() || player == null) return -1;
        return player.team().data().getBuildings(b).size;
    }

    /** "Custom games and Erekir: from wave 40, every 20 waves (boss)" lines for a faction unit; empty for others. */
    public static Seq<String> schedule(UnitType u){
        Seq<String> out = new Seq<>();
        add(out, Core.bundle.get("eclipse-wiki.waves.custom"), u, FactionWaves.swarmWaves(), FactionWaves.dominionWaves(), FactionWaves.tideWaves());
        add(out, Core.bundle.get("eclipse-wiki.waves.serpulo"), u, FactionWaves.campaignWaves());
        add(out, Core.bundle.get("eclipse-wiki.waves.sea"), u, FactionWaves.subGroups());
        add(out, HivePlanet.hive.localizedName, u, FactionWaves.swarmWorldWaves());
        add(out, IronholdPlanet.ironhold.localizedName, u, FactionWaves.dominionWorldWaves());
        add(out, TidePlanet.tide.localizedName, u, FactionWaves.tideWorldWaves(), FactionWaves.subWorldGroups());
        return out;
    }

    @SafeVarargs
    static void add(Seq<String> out, String where, UnitType u, Seq<SpawnGroup>... lists){
        for(Seq<SpawnGroup> list : lists){
            for(SpawnGroup g : list){
                if(g.type != u) continue;
                String every = g.spacing <= 1 ? Core.bundle.get("eclipse-wiki.waves.each") : Core.bundle.format("eclipse-wiki.waves.every", g.spacing);
                out.add(Core.bundle.format("eclipse-wiki.waves.line", where, g.begin + 1, every)
                    + (g.effect == StatusEffects.boss ? " " + Core.bundle.get("eclipse-wiki.waves.boss") : ""));
                return;
            }
        }
    }
}
