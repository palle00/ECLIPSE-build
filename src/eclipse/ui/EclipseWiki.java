package eclipse.ui;

import arc.*;
import arc.func.*;
import arc.input.*;
import arc.math.geom.*;
import arc.scene.style.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import eclipse.*;
import eclipse.content.augments.*;
import eclipse.content.machines.*;
import eclipse.qol.common.*;
import eclipse.qol.production.*;
import eclipse.systems.*;
import mindustry.content.*;
import mindustry.ctype.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.ui.dialogs.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.ui.EclipseStyles.*;
import static mindustry.Vars.*;

/**
 * The ECLIPSE wiki, opened from the pause menu or with I over a block. Every page has a header that answers the first
 * questions at a glance (kind, tier, heat, research, key numbers) and tabs instead of one long scroll:
 * - machines: Overview, Recipes (cards with rates), Build examples (animated, ratio-correct, buildable: {@link BuildDiagram},
 *   {@link LayoutGen}), Logic;
 * - materials: Overview (where to get it), Chain (the production calculator as a flow, {@link ChainGraph}), Uses;
 * - units: Overview with when they come and how to counter them;
 * - guides: one tab per chapter, with callouts and, in Getting Started, checklists that read the player's base.
 * The sidebar has search that knows recipes ({@link WikiSearch}), pinned and recent pages, and collapsible groups.
 * Back and forward work like a browser (Alt+arrows); Ctrl+F searches, P pins, B builds the example shown, 1-9 pick a tab.
 * Everything numeric is read from the game, so it can't go out of date; the texts are files in assets/wiki ({@link WikiTexts}).
 */
public class EclipseWiki extends BaseDialog{
    static final String pinsKey = "eclipse-wiki-pins", recentKey = "eclipse-wiki-recent";
    /** The start page, a page target like a guide's id: what the wiki opens on, and where the grid button goes. */
    public static final String browse = "@browse";

    /** A page and the tab shown on it. */
    static class Place{
        final Object target;
        @Nullable String tab;

        Place(Object target, @Nullable String tab){
            this.target = target;
            this.tab = tab;
        }
    }

    static class Tab{
        final String id, label;
        final Runnable build;

        Tab(String id, String label, Runnable build){
            this.id = id;
            this.label = label;
            this.build = build;
        }
    }

    final Seq<Place> back = new Seq<>(), forward = new Seq<>();
    @Nullable Place current;
    Seq<Tab> tabs = new Seq<>();
    String query = "";
    /** Catalogue shows only what the player has unlocked (campaign); everything is unlocked elsewhere. */
    boolean unlockedOnly;
    /** Target rate of the production calculator on item pages, per second. */
    float treeRate = 1f;
    final Table list = new Table(), head = new Table(), tabBar = new Table(), page = new Table();
    final ObjectSet<String> openGroups = ObjectSet.with("eclipse-wiki.guides");
    ScrollPane pageScroll, listScroll;
    Cell<ScrollPane> tabsCell;
    TextField search;
    /** The top bar, filled by {@link #topBar()}; on a narrow screen, the bar along the bottom ({@link #bottomNav()}). */
    final Table bar, bottomNav = new Table();
    /** Laid out for a narrow screen (a phone held upright): no sidebar; search sits above the page and the catalogue is on Browse. */
    boolean narrow;

    /** Set when the wiki was opened with I over a stopped machine: why it stopped, shown on its page. */
    @Nullable MachineStatus.Status stopped;
    @Nullable Block stoppedBlock;

    final WikiSidebar sidebar = new WikiSidebar(this);
    final WikiHeader header = new WikiHeader(this);
    final WikiGuides guidePages = new WikiGuides(this);
    final WikiOverview overview = new WikiOverview(this);
    final WikiRecipes recipes = new WikiRecipes(this);
    final WikiMaterials materials = new WikiMaterials(this);
    final WikiBrowse browsePage = new WikiBrowse(this);

    /** The wiki, once {@link #install()} has run. */
    public static @Nullable EclipseWiki instance;
    /** Opens the wiki on whatever ECLIPSE block or unit is under the cursor (or selected for building). I by default. */
    public static @Nullable KeyBind entryKey;

    /** Registers the key early (mod constructor) so the Controls menu lists it. Desktop clients only. */
    public static void registerKey(){
        if(headless || mobile) return;
        entryKey = KeyBind.add("eclipse_wiki_entry", KeyCode.i, "eclipse");
        Events.run(EventType.Trigger.update, () -> {
            //the key being rebound in Controls would open the wiki over that screen
            if(instance == null || !Core.input.keyTap(entryKey) || ui.controls.isShown() || Core.scene.getKeyboardFocus() instanceof TextField) return;
            if(instance.isShown()){
                instance.hide();
                return;
            }
            //a stopped machine under the cursor opens with why it stopped
            Building b = state.isGame() ? world.buildWorld(Core.input.mouseWorld().x, Core.input.mouseWorld().y) : null;
            UnlockableContent c = hoveredContent();
            instance.show();
            //after show(), which opens the last page (or Browse) and forgets the reason
            if(b != null && hasPage(b.block)){
                MachineStatus.Status s = MachineStatus.of(b);
                if(s.problem()){
                    instance.stopped = new MachineStatus.Status().copy(s);
                    instance.stoppedBlock = b.block;
                }
            }
            if(c != null) instance.open(c, null, true);
        });
    }

    /** Opens the wiki on a page and tab (the recipe menu opens a machine's recipes or its build example). */
    public static void openAt(UnlockableContent c, String tab, @Nullable Object recipe){
        if(instance == null) return;
        instance.show();
        if(recipe != null && c instanceof Block b){
            Seq<BuildLayout> ex = instance.recipes.examplesOf(b);
            int i = ex.indexOf(l -> l.recipe == recipe);
            if(i >= 0) instance.recipes.showExample(i);
        }
        instance.open(c, tab, true);
    }

    /** Opens a machine's page with why such machines are stopped and how to fix it (the production panel's "Why?"). */
    public static void openStopped(Block block, MachineStatus.Status status){
        if(instance == null) return;
        instance.show();
        instance.stopped = new MachineStatus.Status().copy(status);
        instance.stoppedBlock = block;
        instance.open(block, "overview", true);
    }

    /** The ECLIPSE block or unit under the cursor, else the ECLIPSE block selected in the build menu. */
    static @Nullable UnlockableContent hoveredContent(){
        if(!state.isGame()) return null;
        Vec2 m = Core.input.mouseWorld();
        Unit unit = Groups.unit.find(u -> u.within(m, u.hitSize / 2f + 2f) && hasPage(u.type));
        if(unit != null) return unit.type;
        Building b = world.buildWorld(m.x, m.y);
        if(b != null && hasPage(b.block)) return b.block;
        Block selected = control.input.block;
        return selected != null && hasPage(selected) ? selected : null;
    }

    /** Creates the wiki; the pause menu adds its button. Call on ClientLoadEvent. */
    public static void install(){
        instance = new EclipseWiki(); //the pause menu's wiki button: PauseMenu
    }

    public EclipseWiki(){
        super("@eclipse-wiki.title");
        bar = EclipseWidgets.frame(this);
        row();
        add(bottomNav).growX();
        FitDialog.install(this);
        addCloseListener();
        arrange();
        keyDown(this::keyPressed);
        shown(() -> {
            if(narrow != QolWidgets.narrow()) arrange();
            sidebar.buildList();
            if(current == null){
                open(browse, null, false);
            }else{
                open(current.target, current.tab, false);
            }
        });
        //a phone turned round, a window made narrower: another layout, and pages are built for a width
        onResize(() -> {
            if(narrow != QolWidgets.narrow()) arrange();
            if(current != null) open(current.target, current.tab, false);
        });
        //why a machine was stopped is only true for the visit that asked
        hidden(() -> {
            stopped = null;
            stoppedBlock = null;
        });
    }

    /** The top bar, then the sidebar and the page side by side, or on a narrow screen the page alone. */
    void arrange(){
        narrow = QolWidgets.narrow();
        topBar();
        bottomNav();
        cont.clear();
        cont.margin(0f);
        list.setCullingArea(null); //left by the sidebar's pane: on the page it would hide the rows outside it
        if(!narrow) cont.table(edge(well, steel, 2f, 1), this::sidebarColumn).width(mobile ? 250f : 290f).growY();
        cont.table(this::pageColumn).grow();
    }

    /** Back and forward, where you are, the search, the production panel and close. */
    void topBar(){
        bar.clear();
        bar.button(Icon.left, iconButton(), 20f, this::back).size(44f).disabled(b -> back.isEmpty()).tooltip("@eclipse-wiki.back");
        if(!narrow){
            bar.button(Icon.right, iconButton(), 20f, this::goForward).size(44f).padLeft(4f).disabled(b -> forward.isEmpty()).tooltip("@eclipse-wiki.forward");
            bar.button(Core.bundle.get("eclipse-wiki.browse"), plainLink(), () -> openBrowse(false))
                .checked(b -> current != null && browse.equals(current.target) && query.isEmpty()).height(44f).padLeft(12f)
                .get().getLabel().setWrap(false); //the crumbs and the search give way, not this word
            bar.label(this::crumbs).left().growX().minWidth(0f).ellipsis(true).padLeft(4f);
        }
        bar.table(s -> search = EclipseWidgets.searchBox(s, query, "eclipse-wiki.search.hint", text -> {
            boolean was = !query.isEmpty();
            query = text.trim().toLowerCase();
            if(query.isEmpty() && !was) return;
            open(browse, null, current == null || !browse.equals(current.target));
        })).growX().maxWidth(narrow ? 10000f : 460f).height(44f).padLeft(narrow ? 8f : 12f);
        bar.button(narrow ? "" : Core.bundle.get("eclipse-production"), Icon.chartBar, crossLink(), ProductionDialog::open)
            .disabled(b -> !state.isGame()).height(44f).padLeft(8f).with(QolWidgets::iconText);
        EclipseWidgets.closeButton(bar, this::hide);
    }

    /** On a narrow screen, in place of the sidebar: Browse, Search and Guides along the bottom. */
    void bottomNav(){
        bottomNav.clear();
        bottomNav.background(null);
        if(!narrow) return;
        bottomNav.background(edge(well, steel, 2f, 3));
        bottomNav.defaults().growX().uniformX().height(58f);
        navButton(Icon.grid, "eclipse-wiki.browse", () -> openBrowse(false),
            () -> current != null && browse.equals(current.target) && query.isEmpty());
        navButton(Icon.zoom, "eclipse-wiki.search.short", () -> {
            if(search != null) Core.scene.setKeyboardFocus(search);
        }, () -> !query.isEmpty());
        navButton(Icon.book, "eclipse-wiki.guides", () -> {
            Object last = keys(recentKey).map(EclipseWiki::target).find(t -> t instanceof String);
            open(last != null ? last : "start", null, true);
        }, () -> current != null && current.target instanceof String id && !browse.equals(id));
    }

    void navButton(Drawable icon, String key, Runnable action, Boolp here){
        bottomNav.button(b -> {
            b.add(new SizedIcon(icon)).size(22f).padBottom(2f).update(i -> i.setColor(here.get() ? accent : dim)).row();
            b.add(Core.bundle.get(key)).with(EclipseFonts.crisp(0.75f)).update(l -> l.setColor(here.get() ? accent : dim));
        }, sideRow(), action);
    }

    /** Browse, without a search: the top bar's Browse and the sidebar's Everything. */
    void openBrowse(boolean remember){
        query = "";
        if(search != null) search.setText("");
        open(browse, null, remember || current == null || !browse.equals(current.target));
    }

    /** The left column: the list. */
    void sidebarColumn(Table left){
        left.top();
        listScroll = left.pane(Styles.smallPane, list).grow().pad(10f, 8f, 10f, 6f).get();
        listScroll.setScrollingDisabledX(true);
    }

    /** The right column: the page's header, tabs and the page itself. */
    void pageColumn(Table right){
        right.top().left().margin(narrow ? 12f : 16f, narrow ? 12f : 22f, 0f, narrow ? 12f : 16f);
        right.add(head).growX().padBottom(6f).row();
        //the tabs scroll sideways when they don't fit (a phone held upright)
        tabsCell = right.pane(Styles.noBarPane, tabBar).growX();
        tabsCell.get().setScrollingDisabledY(true);
        right.row();
        right.image().color(steel).height(2f).growX().padBottom(8f).update(i -> i.visible = tabBar.hasChildren()).row();
        pageScroll = right.pane(page).grow().get();
        pageScroll.setScrollingDisabledX(true);
    }

    /** Ctrl+F searches, Alt+arrows go back and forward, P pins, B builds the example shown, 1-9 pick a tab. */
    void keyPressed(KeyCode key){
        boolean typing = Core.scene.getKeyboardFocus() instanceof TextField;
        if(key == KeyCode.f && Core.input.ctrl()){
            Core.scene.setKeyboardFocus(search);
            search.selectAll();
        }else if(key == KeyCode.left && Core.input.alt()){
            back();
        }else if(key == KeyCode.right && Core.input.alt()){
            goForward();
        }else if(!typing && key == KeyCode.p){
            togglePin();
        }else if(!typing && key == KeyCode.b && current != null && "build".equals(current.tab)){
            recipes.buildThis();
        }else if(!typing && key.ordinal() >= KeyCode.num1.ordinal() && key.ordinal() <= KeyCode.num9.ordinal()){
            int i = key.ordinal() - KeyCode.num1.ordinal();
            if(current != null && i < tabs.size) open(current.target, tabs.get(i).id, false);
        }
    }

    /** Opens a guide (String id) or a content entry on its first tab. */
    public void open(Object target, boolean remember){
        open(target, null, remember);
    }

    public void open(Object target, @Nullable String tab, boolean remember){
        if(remember && current != null && !(current.target.equals(target) && (tab == null || tab.equals(current.tab)))){
            back.add(current);
            forward.clear();
        }
        boolean newPage = current == null || !current.target.equals(target);
        if(newPage){
            if(!(target instanceof Block b && b == stoppedBlock)){
                stopped = null;
                stoppedBlock = null;
            }
        }
        recipes.opening(newPage);
        tabs = tabsOf(target);
        String id = tab != null && tabs.contains(t -> t.id.equals(tab)) ? tab : tabs.any() ? tabs.first().id : "overview";
        current = new Place(target, id);
        remember(target);
        header.buildHead(target);
        buildTabs();
        page.clear();
        page.top().left().defaults().left();
        Tab t = tabs.find(x -> x.id.equals(id));
        if(t != null) t.build.run();
        pageScroll.setScrollY(0f);
        sidebar.buildList();
    }

    void back(){
        if(back.isEmpty() || current == null) return;
        forward.add(current);
        Place p = back.pop();
        open(p.target, p.tab, false);
    }

    void goForward(){
        if(forward.isEmpty() || current == null) return;
        back.add(current);
        Place p = forward.pop();
        open(p.target, p.tab, false);
    }

    /** The trail after the Browse button: "›  Guides  ›  Smart Logistics", the page itself in gold. */
    String crumbs(){
        if(current == null) return "";
        Object t = current.target;
        String trail = "[#" + dim + "]›  ", here = "  ›  [#" + accent + "]";
        if(browse.equals(t)) return query.isEmpty() ? "" : trail + "[#" + accent + "]" + Core.bundle.get("eclipse-wiki.browse.results");
        if(t instanceof String id) return trail + Core.bundle.get("eclipse-wiki.guides") + here + WikiTexts.guide(id).title;
        if(t instanceof UnlockableContent c) return trail + WikiUI.kind(c, true) + here + c.localizedName;
        return "";
    }

    static String key(Object target){
        return target instanceof String id ? "guide:" + id : ((UnlockableContent)target).name;
    }

    static @Nullable Object target(String key){
        if(key.startsWith("guide:")){
            String id = key.substring(6);
            return WikiTexts.guide(id) != null ? id : null;
        }
        return byName(key);
    }

    static Seq<String> keys(String setting){
        String s = Core.settings.getString(setting, "");
        return s.isEmpty() ? new Seq<>() : Seq.with(s.split(","));
    }

    boolean pinned(Object target){
        return keys(pinsKey).contains(key(target));
    }

    void togglePin(){
        if(current == null || browse.equals(current.target)) return;
        Seq<String> pins = keys(pinsKey);
        String k = key(current.target);
        if(!pins.remove(k)) pins.add(k);
        Core.settings.put(pinsKey, pins.toString(","));
        sidebar.buildList();
    }

    void remember(Object target){
        if(browse.equals(target)) return;
        Seq<String> recent = keys(recentKey);
        String k = key(target);
        recent.remove(k);
        recent.insert(0, k);
        while(recent.size > 6) recent.pop();
        Core.settings.put(recentKey, recent.toString(","));
    }

    void buildTabs(){
        tabBar.clear();
        tabBar.left();
        tabsCell.height(0f);
        if(current != null && browse.equals(current.target) || tabs.size <= 1 && !(current != null && current.target instanceof String)) return;
        tabsCell.height(46f); //fixed: a pane may shrink to nothing, and a long page squeezed the tabs
        for(int i = 0; i < tabs.size; i++){
            Tab tab = tabs.get(i);
            Cell<TextButton> c = tabBar.button(tab.label, tabStyle(), () -> open(current.target, tab.id, true))
                .checked(b -> current != null && tab.id.equals(current.tab)).height(46f).padRight(2f).with(QolWidgets::oneLine);
            if(!mobile && i < 9) c.tooltip(Core.bundle.format("eclipse-wiki.tab.key", i + 1));
        }
    }

    Seq<Tab> tabsOf(Object target){
        Seq<Tab> out = new Seq<>();
        if(browse.equals(target)){
            out.add(new Tab("browse", Core.bundle.get("eclipse-wiki.browse"), browsePage::page));
            return out;
        }
        if(target instanceof String id){
            WikiTexts.Guide guide = WikiTexts.guide(id);
            Seq<GuideChapters.Chapter> chapters = GuideChapters.parse(guide.title, WikiGuides.guideText(guide));
            for(int i = 0; i < chapters.size; i++){
                int index = i;
                GuideChapters.Chapter ch = chapters.get(i);
                out.add(new Tab("c" + i, chapters.size == 1 ? Core.bundle.get("eclipse-wiki.tab.guide") : (i + 1) + ". " + ch.title, () -> guidePages.chapterPage(guide, chapters, index)));
            }
            return out;
        }
        UnlockableContent c = (UnlockableContent)target;
        out.add(new Tab("overview", Core.bundle.get("eclipse-wiki.tab.overview"), () -> overview.overview(c)));
        if(c instanceof RecipeCrafter rc && rc.recipes.size > 0) out.add(new Tab("recipes",
            Core.bundle.get("eclipse-wiki.tab.recipes") + " [lightgray]" + rc.recipes.size, () -> recipes.recipesPage(rc)));
        if(c instanceof Block b && !(b instanceof OreBlock) && recipes.examplesOf(b).any()) out.add(new Tab("build",
            Core.bundle.get("eclipse-wiki.tab.build") + " [lightgray]" + recipes.examplesOf(b).size, () -> recipes.buildPage(b)));
        if(c instanceof Item item && !(item instanceof AugmentModule) && !RecipeTree.raw(item)
            && RecipeTree.sourceOf(item) != null) out.add(new Tab("chain", Core.bundle.get("eclipse-wiki.tab.chain"),
            () -> materials.chainPage(item)));
        if((c instanceof Item || c instanceof Liquid) && materials.hasUses(c)) out.add(new Tab("uses", Core.bundle.get("eclipse-wiki.tab.uses"), () -> materials.usesPage(c)));
        if(c instanceof Block b && WikiOverview.hasLogic(b)) out.add(new Tab("logic", Core.bundle.get("eclipse-wiki.tab.logic"), () -> overview.logicFacts(b)));
        return out;
    }

    /** Width for running text (kept readable). */
    float textWidth(){
        return Math.min(pageWidth(), 760f * FontChoice.widthFactor());
    }

    /** Width for cards, tables and pictures: the whole page. */
    float pageWidth(){
        return Math.max(Math.min(Core.graphics.getWidth() / Scl.scl(1f) - (narrow ? 80f : mobile ? 320f : 440f), 1440f), 240f);
    }

    static void sub(Table t, String key){
        EclipseWidgets.header(t, Core.bundle.get(key));
    }

    void stacks(Table t, ItemStack[] stacks){
        Table row = new Table();
        for(ItemStack s : stacks) link(row, s.item, String.valueOf(s.amount));
        t.add(WikiUI.columns(row, textWidth(), 3)).left().row();
    }

    void row(Table t, UnlockableContent c, @Nullable String amount){
        Table r = new Table().left();
        link(r, c, amount);
        t.add(r).left().row();
    }

    /** A clickable icon + name (+ amount) with a hover card: ECLIPSE content opens its wiki entry, vanilla content the game's database. */
    public void link(Table t, UnlockableContent c, @Nullable String amount){
        WikiUI.link(t, c, amount, this::open);
    }

    void open(UnlockableContent c){
        if(hasPage(c)){
            open(c, null, true);
        }else{
            ui.content.show(c);
        }
    }

    /** Every ECLIPSE block, item, liquid and unit that gets a wiki entry. */
    public static Seq<UnlockableContent> entries(){
        Seq<UnlockableContent> out = new Seq<>();
        for(ContentType type : new ContentType[]{ContentType.item, ContentType.liquid, ContentType.block, ContentType.unit}){
            for(Content c : content.getBy(type)){
                if(c instanceof UnlockableContent u && hasPage(u) && (!(u instanceof Block b) || b instanceof OreBlock || b.isVisible())) out.add(u);
            }
        }
        return out;
    }

    /** Whether the wiki has a page for c: ECLIPSE's own content, and vanilla tungsten and carbide, which ECLIPSE took over. */
    public static boolean hasPage(UnlockableContent c){
        return EclipseMod.owns(c) || c == Items.tungsten || c == Items.carbide;
    }

    /** The menu icon of a guide: the content or UI icon its header names, a book if none. */
    public static Drawable guideIcon(String id){
        WikiTexts.Guide guide = WikiTexts.guide(id);
        if(guide == null || guide.icon == null) return Icon.book;
        UnlockableContent c = byName(guide.icon);
        return c != null ? new TextureRegionDrawable(c.uiIcon) : Icon.icons.get(guide.icon, Icon.book);
    }

    /** A key binding's current key, or "-" when unbound or on mobile. */
    static String keyName(@Nullable KeyBind bind){
        return bind == null || bind.value.key == null ? "-" : bind.value.key.toString();
    }

    static @Nullable UnlockableContent byName(String name){
        for(ContentType type : new ContentType[]{ContentType.block, ContentType.item, ContentType.liquid, ContentType.unit}){
            Content c = content.getByName(type, name);
            if(c instanceof UnlockableContent u) return u;
        }
        return null;
    }
}
