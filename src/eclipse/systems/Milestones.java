package eclipse.systems;

import arc.*;
import arc.audio.*;
import arc.math.*;
import arc.scene.actions.*;
import arc.scene.style.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import eclipse.ui.*;
import mindustry.*;
import mindustry.core.*;
import mindustry.ctype.*;
import mindustry.game.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.ui.fragments.*;

import static mindustry.Vars.*;

/**
 * One-time messages for key firsts in a game ("First superalloy cast!"): reached the first time any building of the
 * player's team holds the material. Reached milestones are stored in the rules, one tag per team ({@link #tag(Team)}), so
 * each save shows each message once, and in PvP one team's milestones never hide another's. A save that predates
 * milestones records what it already has without messages. Sandbox and the editor show none.
 */
public class Milestones{
    public static final String tag = "eclipse-milestones";
    /** Milestone ids (bundle key eclipse-milestone.&lt;id&gt;) with the material that reaches them, in progression order. */
    public static final String[][] list = {
        {"gears", "eclipse-copper-gear"},
        {"titanium-parts", "eclipse-titanium-rod"},
        {"chemistry", "eclipse-sulfuric-acid"},
        {"plastic", "eclipse-polyethylene"},
        {"superalloy", "eclipse-superalloy"},
        {"carbide", "carbide"},
        {"microchip", "eclipse-microchip"},
        {"aetherite", "eclipse-aetherite"},
        {"surge-superalloy", "eclipse-surge-superalloy"},
        {"experimental-core", "eclipse-experimental-core"},
        {"superconductor", "eclipse-superconductor"},
    };

    static float timer;
    /** The milestone chime, sounds/milestone.ogg. */
    static Sound sound;

    /** Call from the mod's loadContent: the game adds ECLIPSE's files to its file tree after the mod's constructor. */
    public static void loadSound(){
        sound = tree.loadSound("milestone");
    }

    public static void init(){
        Events.run(Trigger.update, () -> {
            if(!state.isPlaying() || state.rules.editor || state.rules.infiniteResources || player == null) return;
            timer += Time.delta;
            if(timer < 120f) return;
            timer = 0f;
            for(String id : check(player.team())) announce(id);
        });
    }

    /**
     * Records milestones the team has reached and returns the new ones. The first call on a save without the tag
     * records everything already reached and returns nothing (no burst of messages on older saves).
     */
    public static Seq<String> check(Team team){
        Seq<String> fresh = new Seq<>();
        String tag = tag(team);
        boolean firstLook = !state.rules.tags.containsKey(tag);
        ObjectSet<String> done = ObjectSet.with(state.rules.tags.get(tag, "").split(","));
        ObjectSet<UnlockableContent> held = held(team);
        for(String[] m : list){
            if(done.contains(m[0])) continue;
            UnlockableContent c = content(m[1]);
            if(c == null || !held.contains(c)) continue;
            done.add(m[0]);
            if(!firstLook) fresh.add(m[0]);
        }
        if(firstLook || fresh.any()) state.rules.tags.put(tag, String.join(",", done.toSeq().select(s -> !s.isEmpty())));
        return fresh;
    }

    /** Records a milestone reached some other way than holding an item (see ZeroDischarge). False if the team already had it. */
    public static boolean reach(Team team, String id){
        String tag = tag(team);
        ObjectSet<String> done = ObjectSet.with(state.rules.tags.get(tag, "").split(","));
        if(!done.add(id)) return false;
        state.rules.tags.put(tag, String.join(",", done.toSeq().select(s -> !s.isEmpty())));
        return true;
    }

    public static boolean has(Team team, String id){
        return ObjectSet.with(state.rules.tags.get(tag(team), "").split(",")).contains(id);
    }

    /** The rules tag holding a team's milestones: the plain tag for the default team (as saves before PvP support), suffixed for others. */
    public static String tag(Team team){
        return team == state.rules.defaultTeam ? tag : tag + "-" + team.id;
    }

    /** Every item and liquid held by the team's buildings. */
    static ObjectSet<UnlockableContent> held(Team team){
        ObjectSet<UnlockableContent> out = new ObjectSet<>();
        for(Building b : team.data().buildings){
            if(b.items != null) b.items.each((item, amount) -> out.add(item));
            if(b.liquids != null) b.liquids.each((liquid, amount) -> {
                if(amount > 0.01f) out.add(liquid);
            });
        }
        return out;
    }

    static @Nullable UnlockableContent content(String name){
        Item item = Vars.content.item(name);
        return item != null ? item : Vars.content.liquid(name);
    }

    /**
     * Shows the milestone with the material and how long it took ("Titanium Rod  1:32", this save's game time). In the
     * game's toast queue, so it never covers another toast, but built here: the game's toast plays its own sound.
     */
    public static void announce(String id){
        if(headless || !EclipseSettings.milestones.on()) return;
        UnlockableContent c = null;
        for(String[] m : list) if(m[0].equals(id)) c = content(m[1]);
        Drawable icon = c == null ? Icon.ok : new TextureRegionDrawable(c.uiIcon);
        String text = Core.bundle.get("eclipse-milestone." + id);
        String took = (c == null ? "" : c.localizedName + "  ") + UI.formatTime((float)state.tick);
        Runnable show = () -> toast(icon, text, took);
        try{
            Reflect.invoke(HudFragment.class, ui.hudfrag, "scheduleToast", new Object[]{show}, Runnable.class);
        }catch(Throwable e){
            show.run();
        }
    }

    /** The game's toast (slides down from the top, stays 2.5 s), with a second line and the milestone chime. */
    static void toast(Drawable icon, String text, String took){
        sound.play();
        Table box = new Table(Tex.button);
        box.margin(12f);
        box.image(icon).pad(3f).size(iconMed);
        box.table(t -> {
            t.add(text).wrap().width(280f).get().setAlignment(Align.center);
            t.row();
            t.add(took).color(EclipseStyles.accent).padTop(4f);
        });
        box.pack();
        Table holder = Core.scene.table();
        holder.top().add(box);
        box.update(() -> {
            if(state.isMenu() || !ui.hudfrag.shown()) holder.remove();
        });
        float h = box.getPrefHeight();
        box.setTranslation(0f, h);
        box.actions(Actions.translateBy(0f, -h, 1f, Interp.fade), Actions.delay(2.5f), Actions.translateBy(0f, h, 1f, Interp.fade),
            Actions.run(holder::remove));
    }
}
