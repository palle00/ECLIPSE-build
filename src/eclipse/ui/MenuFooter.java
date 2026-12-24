package eclipse.ui;

import arc.*;
import arc.graphics.*;
import arc.scene.*;
import arc.scene.style.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import eclipse.*;
import eclipse.qol.common.*;
import mindustry.gen.*;
import mindustry.mod.Mods.*;
import mindustry.ui.dialogs.*;

import static eclipse.ui.EclipseMenu.*;
import static eclipse.ui.EclipseStyles.*;
import static mindustry.Vars.*;

/** The main menu's news card and footer: a tip, links, the credits and What's New. */
class MenuFooter{
    static @Nullable Label tipLabel;
    static @Nullable BaseDialog whatsNew, credits;

    static void buildNews(){
        news.clear();
        news.background(chamfer(deepGlass, steel, 10f));
        news.margin(18f, 20f, 18f, 20f);
        news.defaults().left();
        news.add(Core.bundle.format("eclipse-menu.news.label", EclipseMod.version())).with(EclipseFonts.crisp(0.7f)).color(accent).row();
        news.add(Core.bundle.get("eclipse-menu.news.title")).with(EclipseFonts.crisp(1f)).wrap().width(384f).padTop(6f).row();
        for(int i = 1; Core.bundle.has("eclipse-menu.news." + i); i++){
            String line = Core.bundle.get("eclipse-menu.news." + i);
            news.table(li -> {
                li.left().top();
                li.image().color(accent).size(7f).padRight(10f).padTop(9f).top();
                li.add(line).with(EclipseFonts.crisp(0.75f)).color(light).wrap().width(364f);
            }).padTop(4f).row();
        }
        //the news card is not part of the keyboard order
        news.table(row -> {
            row.left();
            row.add(action(Icon.book, Core.bundle.get("eclipse-menu.news.read"), MenuFooter::showWhatsNew)).height(40f).padRight(gap);
            row.add(action(Icon.discord, Core.bundle.get("eclipse-menu.discord"), MenuFooter::openDiscord)).height(40f);
        }).padTop(12f);
    }

    static void openDiscord(){
        if(!Core.app.openURI(discord)) ui.showInfoToast(Core.bundle.get("eclipse-menu.discord-failed"), 3f);
    }

    static Seq<String> tips(){
        Seq<String> out = new Seq<>();
        for(int i = 0; Core.bundle.has("eclipse-menu.tip." + i); i++) out.add(Core.bundle.get("eclipse-menu.tip." + i));
        return out;
    }

    /** The window width the footer was last fitted to: it is fitted again when that changes. */
    static float builtWidth = -1f;
    /** The tip's cell, and the least room the tip is shown in (UI units); with less it is left out. */
    static @Nullable Cell<Label> tipCell;
    static final float minTip = 200f;

    /**
     * Builds the footer so it fits on one line at any UI scale: first in full, then without the tip (and its Next
     * link), then also without the build date in the version chip. The links themselves always stay.
     */
    static void buildFooter(){
        float w = Core.graphics.getWidth();
        builtWidth = w;
        for(int level = 0; ; level++){
            build(level >= 1, level >= 2);
            if(level == 2 || EclipseMenu.footer.getPrefWidth() <= w) break;
        }
        //measured with the tip at its least room: give it all the room left, up to 55% of the screen
        if(tipCell != null){
            float room = (w - EclipseMenu.footer.getPrefWidth()) / Scl.scl(1f) + minTip;
            tipCell.maxWidth(Math.min(room, Core.graphics.getWidth() / Scl.scl(1f) * 0.55f));
            EclipseMenu.footer.invalidateHierarchy();
        }
    }

    static void build(boolean noTip, boolean noDate){
        EclipseMenu.footer.clear();
        tipLabel = null;
        tipCell = null;
        EclipseMenu.footer.background(solid(footerFill));
        EclipseMenu.footer.image().color(steel).height(1f).growX().colspan(2).top().row();
        //a tip from the wiki, starting on the logo's left edge (kept in step in the layout)
        Seq<String> tips = tips();
        linksCell = EclipseMenu.footer.table(row -> {
            row.left();
            if(tips.isEmpty() || noTip) return;
            row.add(Core.bundle.get("eclipse-menu.tip")).with(EclipseFonts.crisp(0.75f)).color(accent).padRight(12f);
            tipCell = row.add(tips.get(EclipseMenu.tip % tips.size)).with(EclipseFonts.crisp(0.75f)).color(light).maxWidth(minTip);
            tipLabel = tipCell.get();
            tipLabel.setEllipsis(true);
            link(row, Core.bundle.get("eclipse-menu.tip.next") + " >", null, () -> {
                EclipseMenu.tip = (EclipseMenu.tip + 1) % tips.size;
                if(tipLabel != null) tipLabel.setText(tips.get(EclipseMenu.tip));
            });
        }).growX().padLeft(linksPad >= 0f ? linksPad : 24f);
        EclipseMenu.footer.table(right -> {
            right.right();
            //what the news card holds, when there is no room for it
            if(!newsFits){
                link(right, Core.bundle.get("eclipse-menu.footer.whatsnew"), Icon.book, MenuFooter::showWhatsNew);
                divider(right);
                link(right, Core.bundle.get("eclipse-menu.footer.discord"), Icon.discord, MenuFooter::openDiscord);
                divider(right);
            }
            link(right, Core.bundle.get("eclipse-menu.footer.credits"), Icon.players, MenuFooter::showCredits);
            String date = noDate ? null : buildDate();
            String version = "ECLIPSE v" + EclipseMod.version() + (date == null || date.isEmpty() ? "" : "  [#a1a1aa]" + Core.bundle.format("eclipse-menu.footer.build", date));
            right.table(chamfer(chipFill, steel, 4f), v -> v.add(version).with(EclipseFonts.crisp(0.75f)).color(accent).pad(0f, 12f, 0f, 12f)).height(28f).padLeft(22f);
        }).padRight(24f);
    }

    /** The build date, written into the mod's files at build time; null if missing. */
    static @Nullable String buildDate(){
        LoadedMod mod = EclipseMod.loaded();
        try{
            if(mod != null && mod.root.child("build-date.txt").exists()) return mod.root.child("build-date.txt").readString().trim();
        }catch(Throwable t){
            Log.warn("[ECLIPSE] build date unreadable: @", t.toString());
        }
        return null;
    }

    static @Nullable Cell<Table> linksCell;
    static float linksPad = -1f;

    /** A footer link: a white icon (optional) and label, gold while hovered. No frame. */
    static void link(Table t, String text, @Nullable Drawable icon, Runnable run){
        Button b = new Button(new Button.ButtonStyle());
        Element image = null;
        if(icon != null){
            image = new SizedIcon(icon);
            b.add(image).size(15f).padRight(8f);
        }
        Label label = new Label(text);
        EclipseFonts.crisp(label, 0.75f);
        b.add(label);
        b.clicked(run);
        Element fimage = image;
        b.update(() -> {
            Color c = b.isOver() ? accent : Color.white;
            if(fimage != null) fimage.setColor(c);
            label.setColor(c);
        });
        t.add(b).height(40f).padLeft(18f);
    }

    /** A thin vertical divider between footer links. */
    static void divider(Table t){
        t.image().color(steel).size(1.5f, 14f).padLeft(18f);
    }

    /** The people who helped make ECLIPSE (bundle key eclipse-menu.credits.text, so it can be edited without code). */
    static void showCredits(){
        if(credits == null) credits = textDialog("eclipse-menu.credits");
        credits.show();
    }

    static void showWhatsNew(){
        if(whatsNew == null) whatsNew = textDialog("eclipse-menu.whatsnew");
        whatsNew.show();
    }

    /** A dialog titled by bundle key {@code key} that shows the text under {@code key.text}. */
    static BaseDialog textDialog(String key){
        BaseDialog d = new BaseDialog("@" + key);
        FitDialog.install(d);
        d.addCloseButton();
        d.cont.pane(p -> p.add(Core.bundle.get(key + ".text")).wrap().width(Math.min(Core.graphics.getWidth() / Scl.scl(1f) - 80f, 760f)).left()).grow();
        return d;
    }
}
