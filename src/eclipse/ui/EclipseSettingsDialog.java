package eclipse.ui;

import arc.*;
import arc.func.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.input.*;
import arc.math.*;
import arc.scene.*;
import arc.scene.style.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import eclipse.qol.common.*;
import eclipse.qol.lineupgrader.*;
import eclipse.qol.production.*;
import eclipse.setup.*;
import mindustry.gen.*;
import mindustry.ui.*;
import mindustry.ui.dialogs.*;
import mindustry.ui.dialogs.SettingsMenuDialog.SettingsTable.*;

import static eclipse.ui.EclipseMenu.*;
import static eclipse.ui.EclipseStyles.*;
import static mindustry.Vars.*;

/**
 * The settings screen of the ECLIPSE pause menu: a tab rail on the left with the
 * ECLIPSE tab first, then vanilla's own Game, Graphics and Sound tables shown in the ECLIPSE frame (the same tables
 * vanilla's settings dialog shows; it takes them back when it opens), and Controls, Language and Data, which open vanilla's
 * dialogs. The ECLIPSE tab lists {@link EclipseSettings}, a search box filters it.
 */
public class EclipseSettingsDialog extends BaseDialog{
    public static EclipseSettingsDialog instance;

    static final String[] tabs = {"eclipse", "game", "graphics", "sound", "controls", "language", "data", "dev"};

    String tab = "eclipse";
    final Table nav = new Table(), rail = new Table(), content = new Table();
    final Label heading = new Label(""), subheading = new Label("");
    final TextField search = new TextField("");

    public EclipseSettingsDialog(){
        super("");
        titleTable.remove();
        closeOnBack();
        cont.clear();
        cont.background(solid(ground));

        nav.background(solid(background));
        nav.top().left().margin(36f, 36f, 24f, 10f);
        nav.add(Core.bundle.get("eclipse-settings.rail")).with(EclipseFonts.crisp(0.65f)).color(muted).left().padBottom(10f).row();
        //a small screen, or many mods with settings: the tabs scroll and Back stays
        nav.pane(Styles.smallPane, rail).grow().padBottom(8f).get().setScrollingDisabledX(true);
        nav.row();
        nav.add(tabButton(Core.bundle.get("back"), "Esc", false, this::hide)).growX().height(50f).padRight(8f);
        cont.add(nav).width(260f).growY();
        cont.table(main -> {
            main.top().left();
            main.table(head -> {
                head.left();
                head.table(t -> {
                    t.left();
                    heading.setColor(accent);
                    EclipseFonts.crisp(heading, 1.3f);
                    t.add(heading).left().row();
                    subheading.setColor(muted);
                    EclipseFonts.crisp(subheading, 0.75f);
                    t.add(subheading).left();
                }).growX().left();
                search.setMessageText(Core.bundle.get("eclipse-settings.search"));
                search.changed(this::rebuildContent);
                head.add(search).width(300f).height(44f);
            }).growX().pad(32f, 44f, 14f, 52f).row();
            ScrollPane pane = new ScrollPane(content, Styles.smallPane);
            pane.setFadeScrollBars(false);
            //no sideways scrolling: rows get the pane's width, so their text wraps; whatever still can't fit makes
            //FitDialog shrink the whole screen (it counts only panes like this one)
            pane.setScrollingDisabled(true, false);
            main.add(pane).grow().padLeft(44f).padRight(36f).padBottom(20f);
        }).grow();
        FitDialog.install(this);

        shown(() -> {
            search.setText("");
            show(tab);
        });
    }

    public static void install(){
        if(headless) return;
        instance = new EclipseSettingsDialog();
        //the game applies UI scale only at startup: say so when a settings screen (ours or vanilla's) closes with it changed
        startScale = Core.settings.getInt("uiscale", 100);
        instance.hidden(EclipseSettingsDialog::checkScale);
        ui.settings.hidden(EclipseSettingsDialog::checkScale);
    }

    /** The UI scale this game started with, and the last new one the player was told about. */
    static int startScale, toldScale = -1;

    static void checkScale(){
        int scale = Core.settings.getInt("uiscale", 100);
        if(scale != startScale && scale != toldScale){
            toldScale = scale;
            ui.showInfo("@eclipse-settings.uiscale-restart");
        }
    }

    void show(String id){
        if(!id.equals(tab)) search.setText("");
        tab = id;
        rebuildNav();
        boolean eclipse = id.equals("eclipse");
        SettingsMenuDialog.SettingsCategory mod = category(id);
        search.visible = mod == null;
        heading.setText(eclipse ? Core.bundle.get("eclipse-settings.title") : mod != null ? title(mod) : tabTitle(id));
        subheading.setText(Core.bundle.get(eclipse ? "eclipse-settings.subtitle" : mod != null ? "eclipse-settings.mod" : "eclipse-settings.vanilla"));
        rebuildContent();
    }

    void rebuildNav(){
        rail.clear();
        rail.top().left().marginRight(8f); //clear of the scrollbar
        for(String id : tabs){
            boolean opensDialog = id.equals("controls") || id.equals("language") || id.equals("data");
            String hint = id.equals("eclipse") ? Core.bundle.format("eclipse-settings.count", EclipseSettings.all.size) : opensDialog ? "↗" : null;
            rail.add(tabButton(tabTitle(id), hint, tab.equals(id), () -> {
                if(id.equals("controls")){
                    ui.controls.show();
                }else if(id.equals("language")){
                    ui.language.show();
                }else if(id.equals("data")){
                    showData();
                }else{
                    show(id);
                }
            })).growX().minWidth(0f).height(50f).padBottom(8f).row();
        }
        for(SettingsMenuDialog.SettingsCategory mod : modCategories()){
            String id = modTab + mod.name;
            rail.add(tabButton(title(mod), null, tab.equals(id), () -> show(id))).growX().minWidth(0f).height(50f).padBottom(8f).row();
        }
    }

    /** Before the name of another mod's settings category in a tab's id. */
    static final String modTab = "mod:";

    static String tabTitle(String id){
        return Core.bundle.get(id.equals("dev") ? "settings.dev" : "eclipse-settings.tab." + id);
    }

    /** The settings other mods added to the game's menu, which this screen stands in for. */
    static Seq<SettingsMenuDialog.SettingsCategory> modCategories(){
        String own = Core.bundle.get("eclipse-settings.title");
        return ui.settings.getCategories().select(c -> !own.equals(c.name));
    }

    static @Nullable SettingsMenuDialog.SettingsCategory category(String id){
        return id.startsWith(modTab) ? modCategories().find(c -> id.equals(modTab + c.name)) : null;
    }

    static String title(SettingsMenuDialog.SettingsCategory mod){
        return mod.name.startsWith("@") ? Core.bundle.get(mod.name.substring(1)) : mod.name;
    }

    static void showData(){
        try{
            BaseDialog data = Reflect.get(SettingsMenuDialog.class, ui.settings, "dataDialog");
            data.show();
        }catch(Throwable t){
            Log.warn("[ECLIPSE] settings: vanilla's data screen not found, opening its settings instead (@)", Strings.getSimpleMessage(t));
            ui.settings.show(); //a game update renamed the field: vanilla's own settings still reach it
        }
    }

    /** A rail button: chamfered, gold when chosen or hovered, with a small hint on the right. */
    static Button tabButton(String text, @Nullable String hint, boolean chosen, Runnable run){
        LitButton b = new LitButton(LitButton.style(chamfer(fill, steel, 10f), chamfer(fillLit, accent, 10f)), x -> chosen);
        b.left();
        Label label = b.add(text).with(EclipseFonts.crisp(0.9f)).left().ellipsis(true).minWidth(0f).growX().padLeft(16f).padRight(8f).get();
        if(hint != null) b.add(hint).with(EclipseFonts.crisp(0.6f)).color(muted).padRight(14f);
        b.update(() -> label.setColor(b.lit() ? accent : Color.white));
        b.clicked(run);
        return b;
    }

    void rebuildContent(){
        content.clear();
        content.top().left().marginRight(14f); //the controls clear of the scrollbar
        SettingsMenuDialog.SettingsCategory mod = category(tab);
        if(mod != null){
            //as the mod built it: it may hold more than plain settings
            content.add(mod.table).growX().row();
            return;
        }
        switch(tab){
            case "game" -> buildVanilla(ui.settings.game);
            case "graphics" -> buildVanilla(ui.settings.graphics);
            case "sound" -> buildVanilla(ui.settings.sound);
            case "dev" -> buildVanilla(ui.settings.dev);
            default -> buildEclipse();
        }
    }

    //vanilla's tabs, drawn as ECLIPSE rows

    /**
     * Vanilla's Game, Graphics or Sound settings as ECLIPSE rows: name and description, a switch or a slider. Built from
     * the settings vanilla's own table lists, with their defaults, ranges, value labels and change handlers (package-private
     * in vanilla, read by reflection), so every option behaves exactly as in vanilla's dialog.
     */
    void buildVanilla(SettingsMenuDialog.SettingsTable table){
        String q = search.getText().trim().toLowerCase();
        int shown = 0;
        for(Setting s : table.getSettings()){
            String title = s.title == null ? s.name : s.title, desc = s.description == null ? "" : s.description;
            if(!q.isEmpty() && !(title + " " + desc).toLowerCase().contains(q)) continue;
            shown++;
            try{
                if(s instanceof CheckSetting c){
                    switchRow(c, title, desc);
                }else if(s instanceof SliderSetting sl){
                    sliderRow(sl, title, desc);
                }else if(s instanceof TextSetting ts){
                    textRow(ts, title, desc);
                }else{
                    //a kind of setting this screen does not know (another mod's): vanilla's own row
                    vanillaRow(s);
                }
            }catch(Throwable e){
                //a game update renamed a field: fall back to vanilla's own row for this setting
                Log.err("[ECLIPSE] settings: could not read @", s.name);
                Log.err(e);
                vanillaRow(s);
            }
        }
        if(shown == 0){
            content.add(Core.bundle.get("eclipse-settings.none")).color(muted).left().padTop(20f).row();
            return;
        }
        if(q.isEmpty()){
            section("defaults");
            actionRow("eclipse-settings.vanilla-reset", Core.bundle.get("eclipse-settings.reset.button"), () ->
                ui.showConfirm("@eclipse-settings.vanilla-reset.name", "@eclipse-settings.vanilla-reset.confirm", () -> {
                    //as vanilla's own "Reset to Defaults": every setting of this tab back to its registered default
                    for(Setting s : table.getSettings()){
                        Object def = Core.settings.getDefault(s.name);
                        if(def != null) Core.settings.put(s.name, def);
                    }
                    rebuildContent();
                }));
        }
    }

    /** Vanilla's on/off setting as a switch, with its default and change handler. */
    void switchRow(CheckSetting c, String title, String desc){
        boolean def = Reflect.get(c, "def");
        Boolc changed = Reflect.get(c, "changed");
        row(title, desc, t -> t.add(new Switch(() -> Core.settings.getBool(c.name, def), v -> {
            Core.settings.put(c.name, v);
            if(changed != null) changed.get(v);
        })).size(56f, 30f));
    }

    /** Vanilla's slider setting, with its range, step, value text and change handler. */
    void sliderRow(SliderSetting sl, String title, String desc){
        int def = Reflect.get(sl, "def"), min = Reflect.get(sl, "min"), max = Reflect.get(sl, "max"), step = Reflect.get(sl, "step");
        SettingsMenuDialog.StringProcessor sp = Reflect.get(sl, "sp");
        Intc changed = Reflect.get(sl, "changed");
        row(title, desc, t -> slider(t, min, max, step, Core.settings.getInt(sl.name, def), v -> sp == null ? String.valueOf(v) : sp.get(v), v -> {
            Core.settings.put(sl.name, v);
            if(changed != null) changed.get(v);
        }));
    }

    /** Vanilla's text setting as a field. */
    void textRow(TextSetting ts, String title, String desc){
        String def = Reflect.get(TextSetting.class, ts, "def");
        Cons<String> changed = Reflect.get(TextSetting.class, ts, "changed");
        row(title, desc, t -> {
            TextField field = new TextField(Core.settings.getString(ts.name, def));
            field.changed(() -> {
                Core.settings.put(ts.name, field.getText());
                if(changed != null) changed.get(field.getText());
            });
            t.add(field).width(280f).height(40f);
        });
    }

    static @Nullable Slider.SliderStyle sliderStyle;

    /** The ECLIPSE slider: a thin steel track, gold up to the knob, a gold chamfered knob. */
    static Slider.SliderStyle sliderStyle(){
        if(sliderStyle != null) return sliderStyle;
        BaseDrawable track = bar(offTrack), filled = bar(accent);
        BaseDrawable knobUp = (BaseDrawable)chamfer(accent, accent, 3f), knobLit = (BaseDrawable)chamfer(Color.white, accent, 3f);
        for(BaseDrawable d : new BaseDrawable[]{knobUp, knobLit}){
            d.setMinWidth(14f);
            d.setMinHeight(24f);
        }
        sliderStyle = new Slider.SliderStyle(){{
            background = track;
            knobBefore = filled;
            knob = knobUp;
            knobOver = knobDown = knobLit;
        }};
        return sliderStyle;
    }

    /** A thin bar centred in whatever height the slider gives it (the engine stretches a track to the slider's height). */
    static BaseDrawable bar(Color color){
        BaseDrawable d = new BaseDrawable(){
            @Override
            public void draw(float x, float y, float w, float h){
                float t = Scl.scl(6f), a = Draw.getColor().a;
                Draw.color(color, color.a * a);
                Fill.crect(x, y + (h - t) / 2f, w, t);
                Draw.color(1f, 1f, 1f, a);
            }
        };
        d.setMinHeight(6f);
        return d;
    }

    /** A setting drawn by vanilla itself, in a table of its own. */
    void vanillaRow(Setting s){
        SettingsMenuDialog.SettingsTable own = new SettingsMenuDialog.SettingsTable();
        s.add(own);
        content.add(own).growX().left().row();
    }

    /** A slider with its value on the right; onChange gets the new value (already rounded to the step). */
    static void slider(Table t, int min, int max, int step, int value, SettingsMenuDialog.StringProcessor label, Intc onChange){
        Slider slider = new Slider(min, max, step, false, sliderStyle());
        slider.setValue(value);
        Label text = new Label(label.get(value));
        text.setColor(light);
        slider.moved(v -> {
            int i = Math.round(v);
            text.setText(label.get(i));
            onChange.get(i);
        });
        t.add(slider).width(220f).padRight(12f);
        t.add(text).minWidth(52f).right();
    }

    void buildEclipse(){
        String q = search.getText().trim().toLowerCase();
        boolean filtering = !q.isEmpty();
        int shown = 0;
        boolean language = matches(q, "setting." + Languages.setting), font = matches(q, "setting." + FontChoice.setting);
        if(language || font) section("language");
        if(language){
            row(Core.bundle.get("setting." + Languages.setting + ".name"), Core.bundle.get("setting." + Languages.setting + ".description"),
                t -> t.add(action(null, choiceLabel(Languages.chosen()), () -> showLanguages(this::rebuildContent))).height(40f));
            shown++;
        }
        if(font){
            row(Core.bundle.get("setting." + FontChoice.setting + ".name"), Core.bundle.get("setting." + FontChoice.setting + ".description"),
                t -> t.add(action(null, FontChoice.picked().name(), () -> showFonts(this::rebuildContent))).height(40f));
            shown++;
        }
        for(String section : EclipseSettings.sections){
            Seq<EclipseSettings.Setting> rows = EclipseSettings.all.select(s -> s.section.equals(section)
                && (!filtering || (s.name() + " " + s.description()).toLowerCase().contains(q)));
            boolean welcome = section.equals("notifications") && matches(q, "eclipse-settings.welcome");
            if(rows.isEmpty() && !welcome) continue;
            section(section);
            for(EclipseSettings.Setting s : rows) settingRow(s);
            if(welcome) actionRow("eclipse-settings.welcome", Core.bundle.get("eclipse-settings.welcome.button"), () -> {
                EclipseSettings.showWelcomeAgain();
                ui.showInfoToast(Core.bundle.get("eclipse-settings.welcome.done"), 3f);
            });
            if(section.equals("gameplay") && !filtering) row(Core.bundle.get("eclipse-settings.factions"), Core.bundle.get("eclipse-settings.factions.description"),
                t -> t.table(chamfer(chipFill, steel, 6f), c -> c.add(Core.bundle.get("eclipse-settings.factions.always")).with(EclipseFonts.crisp(0.75f)).color(muted).pad(6f, 12f, 6f, 12f)));
            shown += rows.size;
        }
        if(!filtering){
            keysSection();
            section("data");
            actionRow("eclipse-settings.wiki-history", Core.bundle.get("eclipse-settings.wiki-history.button"), () -> {
                EclipseSettings.clearWikiHistory();
                ui.showInfoToast(Core.bundle.get("eclipse-settings.wiki-history.done"), 3f);
            });
            actionRow("eclipse-settings.reset", Core.bundle.get("eclipse-settings.reset.button"), () ->
                ui.showConfirm("@eclipse-settings.reset.name", "@eclipse-settings.reset.confirm", () -> {
                    EclipseSettings.resetAll();
                    rebuildContent();
                }));
        }else if(shown == 0){
            content.add(Core.bundle.get("eclipse-settings.none")).color(muted).left().padTop(20f);
        }
    }

    static boolean matches(String q, String key){
        return q.isEmpty() || (Core.bundle.get(key + ".name") + " " + Core.bundle.get(key + ".description")).toLowerCase().contains(q);
    }

    void section(String id){
        content.add(Core.bundle.get("eclipse-settings.section." + id)).with(EclipseFonts.crisp(0.7f)).color(muted).left().padTop(content.hasChildren() ? 26f : 4f).padBottom(4f).row();
    }

    /** One setting: name and description on the left, its control on the right, a thin line under it. */
    void row(String name, String text, Cons<Table> control){
        content.table(r -> {
            r.left();
            r.table(t -> {
                t.left();
                t.add(name).left().wrap().growX().get().setAlignment(Align.left);
                t.row();
                Label d = t.add(text).with(EclipseFonts.crisp(0.72f)).color(description).left().wrap().growX().get();
                d.setAlignment(Align.left);
            }).growX().left().padRight(24f);
            r.table(control).right();
        }).growX().padTop(10f).padBottom(10f).row();
        content.image(Tex.whiteui).color(line).height(1f).growX().row();
    }

    void settingRow(EclipseSettings.Setting s){
        row(s.name(), s.description(), t -> {
            if(s.kind == EclipseSettings.Kind.toggle){
                t.add(new Switch(s::on, v -> {
                    Core.settings.put(s.key, v);
                    EclipseSettings.apply();
                })).size(56f, 30f);
            }else{
                slider(t, 0, 100, 10, Math.round(s.fraction() * 100f), v -> v + "%", v -> {
                    Core.settings.put(s.key, v);
                    EclipseSettings.apply();
                });
            }
        });
    }

    /** The font list, each name written in its own font. A change applies at the next start. */
    static void showFonts(Runnable chosen){
        BaseDialog d = new BaseDialog("@setting." + FontChoice.setting + ".name");
        FitDialog.install(d);
        d.cont.defaults().width(Math.min(Core.graphics.getWidth() / Scl.scl(1f) - 40f, 420f)).height(52f).pad(3f);
        for(FontChoice.Choice c : FontChoice.choices()){
            d.cont.button(b -> b.add(new Label(c.name(), new Label.LabelStyle(FontChoice.preview(c), Color.white))), Styles.flatTogglet, () -> {
                Core.settings.put(FontChoice.setting, c.id());
                d.hide();
                chosen.run();
                if(!c.id().equals(FontChoice.activeId())) ui.showInfo("@eclipse-font.restart");
            }).checked(b -> FontChoice.picked().id().equals(c.id())).row();
        }
        d.addCloseButton();
        d.show();
    }

    /** The language list: following the game, English, then every translation. A change applies at the next start. */
    static void showLanguages(Runnable chosen){
        BaseDialog d = new BaseDialog("@setting." + Languages.setting + ".name");
        FitDialog.install(d);
        d.cont.defaults().width(Math.min(Core.graphics.getWidth() / Scl.scl(1f) - 40f, 420f)).height(52f).pad(3f);
        Seq<String> options = Seq.with("", "en").addAll(Languages.available());
        for(String code : options){
            d.cont.button(choiceLabel(code), Styles.flatTogglet, () -> {
                boolean changes = !Languages.resolve(code).equals(Languages.active);
                Core.settings.put(Languages.setting, code);
                d.hide();
                chosen.run();
                if(changes) ui.showInfo("@eclipse-language.restart");
            }).checked(b -> Languages.chosen().equals(code)).row();
        }
        d.addCloseButton();
        d.show();
    }

    /** "Same as the game (Русский)", "English", or a translation in its own language. */
    static String choiceLabel(String code){
        return code.isEmpty() ? Core.bundle.format("eclipse-language.auto", Languages.displayName(Languages.resolve(""))) : Languages.displayName(code);
    }

    void actionRow(String key, String button, Runnable run){
        row(Core.bundle.get(key + ".name"), Core.bundle.get(key + ".description"), t -> t.add(action(null, button, run)).height(40f));
    }

    void keysSection(){
        section("keys");
        //one key a line, the button beside them: four in a row are wider than the screen at a large UI scale
        content.table(r -> {
            r.left();
            r.table(keys -> {
                keys.left().defaults().left().padBottom(6f);
                keyChip(keys, ProductionDialog.key, "eclipse-settings.key.production");
                keyChip(keys, StallOverlay.key, "eclipse-settings.key.stalls");
                keyChip(keys, EclipseWiki.entryKey, "eclipse-settings.key.wiki");
                keyChip(keys, UpgradePlanner.key, "eclipse-settings.key.upgrade");
            }).growX().left();
            r.add(action(null, Core.bundle.get("eclipse-settings.keys.change"), () -> ui.controls.show())).height(40f).top().padLeft(24f);
        }).growX().padTop(10f).padBottom(10f).row();
        content.image(Tex.whiteui).color(line).height(1f).growX().row();
    }

    /** A key binding as a gold chip, and what it does, on a line of its own. Nothing for a key that isn't registered (mobile). */
    static void keyChip(Table keys, @Nullable KeyBind key, String label){
        if(key == null) return;
        keys.table(chamfer(chipFill, steel, 5f), c -> c.add(EclipseWiki.keyName(key)).with(EclipseFonts.crisp(0.75f)).color(accent).pad(3f, 9f, 3f, 9f)).padRight(10f);
        keys.add(Core.bundle.get(label)).with(EclipseFonts.crisp(0.8f)).wrap().growX().get().setAlignment(Align.left);
        keys.row();
    }

    /** An on/off switch: a gold track with the knob on the right when on. */
    static class Switch extends Element{
        final Boolp get;
        float slide;

        Switch(Boolp get, Boolc set){
            this.get = get;
            slide = get.get() ? 1f : 0f;
            clicked(() -> set.get(!get.get()));
        }

        @Override
        public void act(float delta){
            super.act(delta);
            slide = Mathf.approachDelta(slide, get.get() ? 1f : 0f, 0.2f);
        }

        @Override
        public void draw(){
            Color track = Tmp.c1.set(offTrack).lerp(accent, slide);
            Draw.color(track, parentAlpha);
            octagon(x, y, width, height, Scl.scl(5f));
            float pad = Scl.scl(4f), size = height - pad * 2f;
            Draw.color(knob, parentAlpha);
            Fill.crect(x + pad + (width - pad * 2f - size) * slide, y + pad, size, size);
            Draw.reset();
        }
    }
}
