package eclipse.ui;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.scene.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.util.*;
import eclipse.qol.common.*;
import eclipse.systems.*;
import mindustry.game.*;
import mindustry.game.Saves.*;
import mindustry.gen.*;
import mindustry.type.*;

import static eclipse.ui.EclipseMenu.*;
import static eclipse.ui.EclipseStyles.*;
import static mindustry.Vars.*;

/** The main menu's Continue card and how a save is described: name, playtime, the next eclipse. */
public class MenuSaves{
    /** The newest game to continue: a save or a campaign sector you still hold, by when it was saved. */
    static @Nullable SaveSlot newestSave(){
        SaveSlot best = null;
        for(SaveSlot s : control.saves.getSaveSlots()){
            try{
                if(s.meta == null || (s.isSector() && (s.getSector() == null || !s.getSector().hasBase()))) continue;
                if(best == null || s.getTimestamp() > best.getTimestamp()) best = s;
            }catch(Throwable t){
                Log.debug("[ECLIPSE] menu: skipped save @ (@)", s.file.name(), t.toString()); //a save made with content that is gone
            }
        }
        return best;
    }

    /** Loads a save, or resumes a campaign sector the way the planet view does. */
    static void resume(SaveSlot s){
        close();
        checkPlay(() -> {
            Sector sector = s.isSector() ? s.getSector() : null;
            if(sector == null){
                ui.load.runLoadSave(s);
            }else if(sector.hasBase()){
                control.playSector(sector);
            }else{
                ui.planet.state.planet = sector.planet;
                ui.planet.show();
            }
        });
    }

    /** As vanilla's menu: no game while a mod has content errors. */
    static void checkPlay(Runnable run){
        if(!mods.hasContentErrors()){
            run.run();
        }else{
            ui.showInfo("@mod.noerrorplay");
        }
    }

    static Button continueCard(SaveSlot s){
        LitButton button = new LitButton(LitButton.style(chamfer(continueFill, continueFrame, 10f), chamfer(continueLit, accent, 10f)), EclipseMenu::focused);
        button.left();
        Table preview = new Table(chamfer(deep, bronze, 4f));
        Texture tex = null;
        try{
            tex = s.previewTexture();
        }catch(Throwable t){
            Log.debug("[ECLIPSE] menu: no preview for @ (@)", s.file.name(), t.toString()); //the icon shows instead
        }
        if(tex != null){
            preview.add(new Image(cropped(tex, 160f / 98f))).size(160f, 98f);
        }else{
            preview.add(new SizedIcon(s.isSector() ? Icon.planet : Icon.map)).size(40f).color(muted);
        }
        button.add(preview).size(168f, 105f).padLeft(14f).padRight(18f);
        float textWidth = columnWidth - 14f - 168f - 18f - 22f - 34f;
        button.table(t -> {
            t.left().defaults().left();
            t.table(head -> {
                head.left();
                head.add(Core.bundle.get("eclipse-menu.continue")).with(EclipseFonts.crisp(0.75f)).color(accent);
                head.table(chamfer(chipFill, frameLit, 3f), k -> k.add(Core.bundle.get("eclipse-menu.enter")).with(EclipseFonts.crisp(0.6f))
                    .color(muted).pad(1f, 6f, 1f, 6f)).padLeft(10f);
            }).row();
            Label name = t.add(saveName(s)).with(EclipseFonts.crisp(1.3f)).width(textWidth).get();
            name.setEllipsis(true);
            t.row();
            t.add(saveMeta(s)).with(EclipseFonts.crisp(0.75f)).color(light).width(textWidth).get().setEllipsis(true);
            String eclipse = eclipseLine(s);
            if(eclipse != null){
                t.row();
                t.table(e -> {
                    e.left();
                    e.add(new EclipseMark()).size(14f).padRight(8f);
                    e.add(eclipse).with(EclipseFonts.crisp(0.7f)).color(orange).width(textWidth - 22f).get().setEllipsis(true);
                });
            }
        }).width(textWidth).left();
        Element arrow = button.add(new SizedIcon(Icon.rightOpen)).size(20f).padLeft(12f).color(accent).get();
        button.update(() -> arrow.translation.x = Mathf.lerpDelta(arrow.translation.x, button.lit() ? Scl.scl(6f) : 0f, 0.3f));
        button.clicked(() -> resume(s));
        columnNav.add(button);
        return button;
    }

    /** The middle of a texture at an aspect ratio (width / height): a map preview filling its box. */
    static TextureRegion cropped(Texture tex, float aspect){
        TextureRegion region = new TextureRegion(tex);
        float own = tex.width / (float)tex.height;
        if(own > aspect){
            float cut = (1f - aspect / own) / 2f;
            region.set(cut, 0f, 1f - cut, 1f);
        }else{
            float cut = (1f - own / aspect) / 2f;
            region.set(0f, cut, 1f, 1f - cut);
        }
        return region;
    }

    /** A tiny eclipse: the black disk with its gold rim and glow, before "may bring an eclipse". */
    static class EclipseMark extends Element{
        @Override
        public void draw(){
            float cx = x + width / 2f, cy = y + height / 2f, r = Math.min(width, height) / 2f - Scl.scl(2f);
            Draw.blend(Blending.additive);
            Fill.light(cx, cy, 24, r * 2.2f, Tmp.c1.set(1f, 0.67f, 0.27f, 0.55f * parentAlpha), Tmp.c2.set(1f, 0.6f, 0.2f, 0f));
            Draw.blend();
            Draw.color(eclipseDisk, parentAlpha);
            Fill.circle(cx, cy, r);
            Draw.color(accent, parentAlpha);
            Lines.stroke(Scl.scl(1.5f));
            Lines.circle(cx, cy, r);
            Draw.reset();
        }
    }

    static String saveName(SaveSlot s){
        Sector sector = s.isSector() ? s.getSector() : null;
        return sector != null ? sector.planet.localizedName + " · " + sector.name() : s.getName();
    }

    /** "Wave 34 · 2 h 10 min played · yesterday" (without the wave where there are none). */
    static String saveMeta(SaveSlot s){
        String time = playtime(s.meta.timePlayed), when = ago(System.currentTimeMillis(), s.getTimestamp());
        return s.meta.rules != null && s.meta.rules.waves ? Core.bundle.format("eclipse-menu.continue.meta", s.getWave(), time, when)
            : Core.bundle.format("eclipse-menu.continue.meta-nowaves", time, when);
    }

    /** The next wave that may bring an eclipse and its chance, where eclipses happen (waves on, not PvP or the editor). */
    static @Nullable String eclipseLine(SaveSlot s){
        Rules r = s.meta.rules;
        if(r == null || !r.waves || r.pvp || r.editor) return null;
        int next = nextEclipseWave(s.getWave());
        return Core.bundle.format("eclipse-menu.continue.eclipse", next, Math.round(EclipseEvent.chance(next) * 100f));
    }

    /** The first wave from this one on (as the HUD counts them) that may bring an eclipse: every 5th, from 5. */
    public static int nextEclipseWave(int wave){
        int every = EclipseEvent.every;
        return Math.max(every, (wave + every - 1) / every * every);
    }

    /** Play time: "2 h 10 min", "45 min". */
    public static String playtime(long millis){
        long minutes = millis / 60000L;
        return minutes >= 60 ? Core.bundle.format("eclipse-menu.time.hm", minutes / 60, minutes % 60) : Core.bundle.format("eclipse-menu.time.m", minutes);
    }

    /** How long ago: "just now", "12 min ago", "3 h ago", "yesterday", "5 days ago". */
    public static String ago(long now, long then){
        long minutes = Math.max(0L, now - then) / 60000L;
        if(minutes < 1) return Core.bundle.get("eclipse-menu.ago.now");
        if(minutes < 60) return Core.bundle.format("eclipse-menu.ago.min", minutes);
        if(minutes < 60 * 24) return Core.bundle.format("eclipse-menu.ago.hours", minutes / 60);
        if(minutes < 60 * 48) return Core.bundle.get("eclipse-menu.ago.yesterday");
        return Core.bundle.format("eclipse-menu.ago.days", minutes / (60 * 24));
    }
}
