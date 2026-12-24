package eclipse.ui;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.input.*;
import arc.math.*;
import arc.scene.*;
import arc.scene.actions.*;
import arc.scene.event.*;
import arc.scene.style.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import eclipse.*;
import eclipse.qol.common.*;
import mindustry.core.GameState.*;
import mindustry.game.EventType.*;
import mindustry.game.Saves.*;
import mindustry.gen.*;
import mindustry.ui.fragments.MenuFragment.*;
import mindustry.world.*;

import static eclipse.ui.EclipseStyles.*;
import static mindustry.Vars.*;

/**
 * The ECLIPSE main menu (desktop, while the ECLIPSE backdrop is on), over the dusk scene and under the ECLIPSE logo:
 * <ul>
 * <li>Continue: the newest save or campaign sector, with a preview, the wave, time played, when, and the next wave
 * that may bring an eclipse. Enter starts it.</li>
 * <li>Play, large; it opens the Play panel ({@link PlayPanel}) beside the column.</li>
 * <li>The other buttons (the ECLIPSE wiki, vanilla's and other mods') in a two-column grid; Settings and Quit share
 * its next slot as two half-width buttons.</li>
 * <li>A What's New card under the eclipse, and a footer with a tip, the credits and the version.</li>
 * </ul>
 * Chamfered industrial frames that turn gold when hovered or chosen with the arrow keys. Every action is vanilla's
 * own (or the wiki); the logo is drawn by {@link MenuBackdrop}, and everything fades in after its intro.
 */
public class EclipseMenu{
    /** The ECLIPSE community server, opened from the news card or the footer. */
    public static final String discord = "https://discord.gg/tbeqDZed2";

    static final float columnWidth = 600f, gap = 8f;
    static final String wikiSeen = "eclipse-menu-wiki-seen";

    /** The sizes a menu button comes in: Play; a grid cell; Settings and Quit; a row in another mod's submenu panel. */
    enum Kind{
        big(80f, 52f, 28f, 16f, 1.3f, true), cell(62f, 34f, 19f, 12f, 0.9f, false), small(62f, 30f, 17f, 12f, 0.8f, false), row(64f, 40f, 22f, 12f, 1f, true);

        /** Button height; icon box and icon size; the gap after the box; title scale. */
        final float height, box, icon, iconGap, title;
        final boolean arrow;

        Kind(float height, float box, float icon, float iconGap, float title, boolean arrow){
            this.height = height;
            this.box = box;
            this.icon = icon;
            this.iconGap = iconGap;
            this.title = title;
            this.arrow = arrow;
        }
    }

    /** A menu button's other spacing: before the icon box, after the text (no arrow), the arrow and its gaps, a tag (NEW). */
    static final float iconPadLeft = 12f, textPadRight = 16f, arrowSize = 16f, arrowPadLeft = 14f, arrowPadRight = 18f, tagWidth = 60f;

    static Table column, panel, footer, news;
    /** The UI scale the column and the open panel are built at, below 1 when they would not fit (see arrange). */
    static float columnScale = 1f, panelScale = 1f;
    static Element scrim;
    /** The button whose panel is open (Play, or another mod's button with a submenu). */
    static @Nullable MenuButton open;
    /** The game Continue resumes. */
    static @Nullable SaveSlot last;
    /** Keyboard navigation: the column's buttons, the open panel's buttons, and the one chosen with the arrow keys. */
    static final Seq<Button> columnNav = new Seq<>(), panelNav = new Seq<>();
    static int focus = -1, quietFrames;
    static boolean customButtonsMissing;
    static boolean newsFits = true;
    static int tip;

    /** Hides vanilla's buttons and adds ours and the footer on top of the menu. Call after the backdrop is installed. */
    static void install(Group menu, MenuBackdrop backdrop){
        if(mobile){
            fadeInVanilla(menu);
            return;
        }
        Element buttons = menu.find("buttons");
        if(buttons == null){
            Log.warn("[ECLIPSE] menu: vanilla buttons not found, keeping them");
            return;
        }
        Element vanillaPanel = buttons;
        while(vanillaPanel.parent != null && vanillaPanel.parent != menu) vanillaPanel = vanillaPanel.parent;
        vanillaPanel.visible(() -> !on());
        //vanilla's big Discord button (Mindustry's server) in the corner: ours is on the news card instead
        Element vanillaDiscord = menu.find("discord");
        if(vanillaDiscord != null) vanillaDiscord.visible(() -> !on() && !ui.consolefrag.shown());

        column = new Table();
        news = new Table();
        footer = new Table();
        panel = new Table();
        //behind an open panel: darkens the scene and closes the panel when clicked
        scrim = new Element(){
            @Override
            public void draw(){
                Draw.color(0.024f, 0.027f, 0.035f, 0.62f * parentAlpha);
                Fill.crect(x, y, width, height);
                Draw.reset();
            }
        };
        scrim.clicked(EclipseMenu::close);
        column.visible(EclipseMenu::on);
        news.visible(() -> on() && newsFits && open == null);
        footer.visible(EclipseMenu::on);
        scrim.visible(() -> on() && open != null);
        panel.visible(() -> on() && open != null);
        menu.addChild(column);
        menu.addChild(news);
        menu.addChild(footer);
        menu.addChild(scrim);
        menu.addChild(panel);
        Seq<String> tips = MenuFooter.tips();
        tip = tips.isEmpty() ? 0 : Mathf.random(tips.size - 1);
        rebuild();
        MenuFooter.buildNews();
        MenuFooter.buildFooter();

        Element logo = new Element(){
            @Override
            public void draw(){
                backdrop.drawLogo(MenuBackdrop.logoAlpha());
            }

            @Override
            public void act(float delta){
                super.act(delta);
                arrange(backdrop);
                keys();
            }
        };
        logo.touchable = Touchable.disabled;
        logo.visible(EclipseMenu::on);
        menu.addChild(logo);
        //vanilla rebuilds its list on resize; follow it. Back in the menu, Continue may have a newer game
        Events.on(ResizeEvent.class, e -> Core.app.post(EclipseMenu::rebuild));
        Events.on(StateChangeEvent.class, e -> {
            if(e.to == State.menu) Core.app.post(EclipseMenu::rebuild);
        });
    }

    /** Phones keep vanilla's menu buttons: like ours on desktop, hidden during the intro and fading in at its end, with no taps until then. */
    static void fadeInVanilla(Group menu){
        Seq<Element> panels = new Seq<>();
        for(String name : new String[]{"buttons", "discord", "info"}){
            Element e = menu.find(name);
            while(e != null && e.parent != menu) e = e.parent;
            if(e != null) panels.add(e);
        }
        Seq<Touchable> wasTouchable = panels.map(e -> e.touchable);
        Element fader = new Element(){
            @Override
            public void act(float delta){
                super.act(delta);
                for(int i = 0; i < panels.size; i++){
                    panels.get(i).color.a = MenuBackdrop.uiAlpha();
                    panels.get(i).touchable = MenuBackdrop.introPlaying() ? Touchable.disabled : wasTouchable.get(i);
                }
            }
        };
        fader.touchable = Touchable.disabled;
        menu.addChild(fader);
    }

    /** ECLIPSE blocks in the tech tree, or only the researched ones: research is shared between planets. */
    static int research(boolean researched){
        int n = 0;
        for(Block b : content.blocks()) if(EclipseMod.owns(b) && b.techNode != null && (!researched || b.unlocked())) n++;
        return n;
    }

    static boolean on(){
        return EclipseSettings.menuBackdrop.on();
    }

    /** Places the column under the logo, the news card bottom right, an open panel beside the column; fades all in after the intro. */
    static void arrange(MenuBackdrop backdrop){
        float w = Core.graphics.getWidth(), h = Core.graphics.getHeight(), footH = Scl.scl(44f);
        footer.setBounds(0f, 0f, w, footH);
        if(MenuFooter.linksCell != null){
            //the footer is fitted to its width with the tip on the logo's left edge: fit it again when either moves
            float pad = backdrop.logoLeftScreen() / Scl.scl(1f);
            if(Math.abs(MenuFooter.linksPad - pad) > 0.5f || w != MenuFooter.builtWidth){
                MenuFooter.linksPad = pad;
                MenuFooter.buildFooter();
            }
        }
        //the column starts right under the logo's version line; if it would reach the footer it is built again smaller
        //(not scaled down, which blurs its text)
        float left = backdrop.logoLeftScreen(), top = backdrop.logoBottomScreen() - Scl.scl(20f), floor = footH + Scl.scl(20f);
        column.pack();
        float s = fitScale(columnScale, column.getHeight(), top - floor);
        if(s != columnScale){
            columnScale = s;
            rebuild();
            column.pack();
        }
        column.setPosition((int)left, (int)(top - column.getHeight()));
        float columnRight = left + column.getWidth();

        news.pack();
        float nx = w - news.getWidth() - Scl.scl(72f), ny = footH + Scl.scl(48f);
        boolean fits = nx > columnRight + Scl.scl(48f);
        news.setPosition((int)nx, (int)ny);
        if(fits != newsFits){
            newsFits = fits;
            MenuFooter.buildFooter();
        }

        if(open != null){
            panel.pack();
            float pw = panel.getWidth(), ph = panel.getHeight(), px = columnRight + Scl.scl(32f), availW = w - px - Scl.scl(48f);
            //not enough room beside the column: over it
            boolean over = availW < pw / panelScale * 0.8f;
            if(over){
                px = left;
                availW = w - px - Scl.scl(48f);
            }
            //too big: built again smaller, like the column
            float ps = Math.min(fitScale(panelScale, pw, availW), fitScale(panelScale, ph, top - floor));
            if(ps != panelScale){
                panelScale = ps;
                MenuButton b = open;
                open = null;
                toggle(b);
                panel.pack();
                ph = panel.getHeight();
            }
            panel.setPosition((int)px, (int)(top - ph));
            scrim.setBounds(over ? 0f : columnRight + Scl.scl(16f), footH, w, h - footH);
        }

        //hidden during the intro, fading in at its end; no clicks until it is visible
        float alpha = MenuBackdrop.uiAlpha();
        Touchable touch = MenuBackdrop.introPlaying() ? Touchable.disabled : Touchable.childrenOnly;
        for(Table t : new Table[]{column, news, footer}){
            t.color.a = alpha;
            t.touchable = touch;
        }
    }

    /** Up and down choose a button, Enter presses it (or Continue, if none is chosen), Escape closes the panel. */
    static void keys(){
        //a few quiet frames first: not the key that closed a dialog or skipped the intro
        if(!on() || Core.scene.hasDialog() || MenuBackdrop.introPlaying() || Core.scene.getKeyboardFocus() instanceof TextField || !state.isMenu()){
            quietFrames = 0;
            return;
        }
        if(++quietFrames < 10) return;
        if(Core.input.deltaX() != 0f || Core.input.deltaY() != 0f) focus = -1;
        Seq<Button> nav = open != null ? panelNav : columnNav;
        if(Core.input.keyTap(KeyCode.down) || Core.input.keyTap(KeyCode.up)){
            if(nav.isEmpty()) return;
            int step = Core.input.keyTap(KeyCode.down) ? 1 : -1;
            focus = focus < 0 ? (step > 0 ? 0 : nav.size - 1) : (focus + step + nav.size) % nav.size;
        }else if(Core.input.keyTap(KeyCode.enter)){
            if(focus >= 0 && focus < nav.size){
                nav.get(focus).fireClick();
            }else if(open == null && last != null){
                MenuSaves.resume(last);
            }
        }else if(Core.input.keyTap(KeyCode.escape) && open != null){
            close();
        }
    }

    static boolean focused(Button b){
        Seq<Button> nav = open != null ? panelNav : columnNav;
        return focus >= 0 && focus < nav.size && nav.get(focus) == b;
    }

    /** All main menu buttons: vanilla's, then those other mods added, then Quit. */
    static Seq<MenuButton> buttons(){
        Seq<MenuButton> all = new Seq<>();
        if(ui.menufrag.desktopButtons != null) all.addAll(ui.menufrag.desktopButtons);
        try{
            Seq<MenuButton> custom = Reflect.get(ui.menufrag, "customButtons");
            if(custom != null) all.addAll(custom);
        }catch(Throwable t){
            //a game update renamed the list: other mods' buttons are missing from the menu, ours still work
            if(!customButtonsMissing) Log.warn("[ECLIPSE] menu: other mods' buttons not found (@)", t.toString());
            customButtonsMissing = true;
        }
        all.add(new MenuButton("@quit", Icon.exit, Core.app::exit));
        //vanilla leaves a null in its list where a button doesn't apply (Workshop outside Steam)
        all.removeAll(b -> b == null);
        return all;
    }

    /**
     * The UI scale to build something at that is {@code size} now, built at {@code scale}, to fit in {@code room}: smaller
     * as soon as it doesn't fit, larger again only with room for two steps more, so it never flips between two sizes.
     */
    static float fitScale(float scale, float size, float room){
        float want = Math.min(1f, EclipseFonts.step(scale * room / size));
        return want < scale || want >= scale + 2f * EclipseFonts.stepSize || want == 1f ? want : scale;
    }

    static void rebuild(){
        EclipseFonts.scaled(columnScale, EclipseMenu::buildColumn);
    }

    static void buildColumn(){
        if(column == null) return;
        column.clear();
        columnNav.clear();
        close();
        column.defaults().left();
        last = MenuSaves.newestSave();
        if(last != null) column.add(MenuSaves.continueCard(last)).size(columnWidth, 136f).padBottom(16f).row();

        Seq<MenuButton> all = buttons();
        MenuButton play = all.find(b -> "play".equals(key(b)));
        if(play != null) column.add(button(play, Kind.big, columnWidth, null)).size(columnWidth, Kind.big.height).padBottom(16f).row();

        //the rest two by two: the wiki first, then vanilla's and other mods' buttons in their order
        Seq<MenuButton> cells = new Seq<>();
        if(EclipseWiki.instance != null) cells.add(new MenuButton("@eclipse-menu.wiki", Icon.book, () -> {
            Core.settings.put(wikiSeen, true);
            EclipseWiki.instance.show();
        }));
        for(MenuButton b : all){
            String k = key(b);
            if(b != play && !"settings".equals(k) && !"quit".equals(k)) cells.add(b);
        }
        float cellWidth = (columnWidth - gap) / 2f;
        Table grid = new Table();
        for(int i = 0; i < cells.size; i++){
            MenuButton b = cells.get(i);
            String tag = "eclipse-menu.wiki".equals(key(b)) && !Core.settings.getBool(wikiSeen, false) ? Core.bundle.get("eclipse-menu.new") : null;
            grid.add(button(b, Kind.cell, cellWidth, tag)).size(cellWidth, Kind.cell.height).padRight(i % 2 == 0 ? gap : 0f).padBottom(gap);
            if(i % 2 == 1) grid.row();
        }
        //Settings and Quit: half a button each in the last row's free slot, or (when the row is full, as without
        //Steam's Workshop button) a full slot each on a row of their own
        boolean share = cells.size % 2 == 1;
        Table util = new Table();
        float halfWidth = (cellWidth - gap) / 2f;
        int placed = 0;
        for(MenuButton b : all){
            String k = key(b);
            //Settings opens ECLIPSE's settings screen, the same one the pause menu opens
            if("settings".equals(k) && EclipseSettingsDialog.instance != null) b = new MenuButton(b.text, b.icon, () -> EclipseSettingsDialog.instance.show());
            if(!"settings".equals(k) && !"quit".equals(k)) continue;
            //the gap goes after the first of the two
            boolean first = placed++ == 0;
            if(share){
                util.add(button(b, Kind.small, halfWidth, null)).size(halfWidth, Kind.small.height).padRight(first ? gap : 0f);
            }else{
                grid.add(button(b, Kind.cell, cellWidth, null)).size(cellWidth, Kind.cell.height).padRight(first ? gap : 0f).padBottom(gap);
            }
        }
        if(util.hasChildren()) grid.add(util).size(cellWidth, Kind.cell.height).padBottom(gap).left();
        column.add(grid).left().padBottom(16f - gap).row();

        column.add(Core.bundle.get("eclipse-menu.keys")).with(EclipseFonts.crisp(0.65f)).color(dim).left();
    }

    /** Vanilla's bundle key of a button ("play" for "@play", "database" for "@database.button", "wiki" for ours), or null for a plain text (another mod's). */
    static final String[] knownKeys = {"play", "campaign", "customgame", "loadgame", "joingame", "tutorial", "database", "schematics", "editor",
        "workshop", "mods", "settings", "about", "quit", "be"};

    public static @Nullable String key(MenuButton b){
        if(b.text == null) return null;
        if(b.text.startsWith("@")){
            String k = b.text.substring(1);
            return k.endsWith(".button") ? k.substring(0, k.length() - 7) : k;
        }
        for(String k : knownKeys) if(Core.bundle.has(k) && Core.bundle.get(k).equals(b.text)) return k;
        return null;
    }

    static String text(MenuButton b){
        return b.text.startsWith("@") ? Core.bundle.get(b.text.substring(1)) : b.text;
    }

    public static @Nullable String subtitle(MenuButton b){
        String k = key(b);
        if(k == null) return null;
        if(k.startsWith("eclipse-menu.")) k = k.substring(13);
        return Core.bundle.has("eclipse-menu.sub." + k) ? Core.bundle.get("eclipse-menu.sub." + k) : null;
    }

    /** A menu button of a kind, at a width (or as wide as its text, below 0), with an optional tag after its title (NEW). */
    static Button button(MenuButton b, Kind kind, float width, @Nullable String tag){
        boolean panelOpener = b.submenu != null && b.submenu.any() && kind != Kind.row;
        Button.ButtonStyle style = LitButton.style(chamfer(fill, steel, 10f), chamfer(fillLit, accent, 10f));
        style.checked = style.over;
        LitButton button = new LitButton(style, me -> panelOpener && open == b || focused(me));
        button.left();
        Table icon = new Table(chamfer(iconFill, steel, 5f));
        Element image = icon.add(new SizedIcon(b.icon)).size(kind.icon).get();
        button.add(icon).size(kind.box).padLeft(iconPadLeft).padRight(kind.iconGap);
        Label title = texts(button, b, kind, width, tag);
        Element arrow = kind.arrow ? button.add(new SizedIcon(Icon.rightOpen)).size(arrowSize).padLeft(arrowPadLeft).padRight(arrowPadRight).get() : null;
        button.update(() -> {
            boolean lit = button.lit();
            button.setChecked(panelOpener && open == b);
            if(arrow != null){
                //only the arrow slides out; the button stays put
                arrow.translation.x = Mathf.lerpDelta(arrow.translation.x, lit ? Scl.scl(6f) : 0f, 0.3f);
                arrow.setColor(lit ? accent : muted);
            }
            title.setColor(lit ? accent : Color.white);
            image.setColor(lit || kind == Kind.big ? accent : Color.white);
        });
        button.clicked(() -> {
            if(panelOpener){
                toggle(b);
            }else{
                close();
                if(b.runnable != null) b.runnable.run();
            }
        });
        (kind == Kind.row ? panelNav : columnNav).add(button);
        return button;
    }

    /** The title (fitted to the width, with its tag) over the subtitle; returns the title, which lights up with the button. */
    static Label texts(Button button, MenuButton b, Kind kind, float width, @Nullable String tag){
        String subtitle = kind == Kind.small ? null : subtitle(b);
        Label title = new Label(text(b).toUpperCase());
        EclipseFonts.crisp(title, kind.title);
        float textWidth = width < 0f ? -1f : width - iconPadLeft - kind.box - kind.iconGap
            - (kind.arrow ? arrowPadLeft + arrowSize + arrowPadRight : textPadRight) - (tag != null ? tagWidth : 0f);
        //a half-width button: shrink a long title (or a long translation) to fit before cutting it off
        if(kind == Kind.small && textWidth > 0f){
            for(float scale = kind.title; title.getPrefWidth() > Scl.scl(textWidth) && scale > 0.55f; scale -= 0.05f) EclipseFonts.crisp(title, scale - 0.05f);
        }
        if(textWidth > 0f && tag == null) title.setEllipsis(true);
        button.table(texts -> {
            texts.left();
            texts.table(head -> {
                head.left();
                Cell<Label> c = head.add(title).left();
                if(textWidth > 0f && tag == null) c.width(textWidth);
                if(tag != null) tag(head, tag).padLeft(10f);
            }).left().row();
            if(subtitle != null){
                Label s = texts.add(subtitle).with(EclipseFonts.crisp(kind == Kind.cell ? 0.65f : 0.75f)).color(muted).left().get();
                if(textWidth > 0f){
                    texts.getCell(s).width(textWidth + (tag != null ? tagWidth : 0f));
                    s.setEllipsis(true);
                }
            }
        }).left().padRight(kind.arrow ? 0f : textPadRight);
        return title;
    }

    static void toggle(MenuButton b){
        if(open == b){
            close();
            return;
        }
        open = b;
        panel.clear();
        panelNav.clear();
        focus = -1;
        EclipseFonts.scaled(panelScale, () -> {
            if("play".equals(key(b))){
                PlayPanel.build(panel, b);
            }else{
                PlayPanel.generic(panel, b);
            }
        });
        panel.color.a = 0f;
        panel.actions(Actions.alpha(1f, 0.15f));
    }

    static void close(){
        if(open == null) return;
        open = null;
        panel.clear();
        panelNav.clear();
        focus = -1;
    }

    /** A small chamfered action button: icon (optional) and text; gold when hovered or chosen with the keys. */
    static Button action(@Nullable Drawable icon, String text, Runnable run, @Nullable Seq<Button> nav){
        LitButton b = new LitButton(LitButton.style(chamfer(fill, steel, 6f), chamfer(fillLit, accent, 6f)), EclipseMenu::focused);
        Element image = icon == null ? null : b.add(new SizedIcon(icon)).size(16f).padLeft(14f).padRight(8f).get();
        Label label = b.add(text).with(EclipseFonts.crisp(0.75f)).padLeft(icon == null ? 14f : 0f).padRight(14f).get();
        b.update(() -> {
            label.setColor(b.lit() ? accent : Color.white);
            if(image != null) image.setColor(b.lit() ? accent : Color.white);
        });
        b.clicked(run);
        if(nav != null) nav.add(b);
        return b;
    }

    /** An action button outside the keyboard order. */
    static Button action(@Nullable Drawable icon, String text, Runnable run){
        return action(icon, text, run, null);
    }

}
