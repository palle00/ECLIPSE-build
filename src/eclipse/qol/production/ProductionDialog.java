package eclipse.qol.production;

import arc.*;
import arc.func.*;
import arc.graphics.*;
import arc.input.*;
import arc.math.*;
import arc.scene.*;
import arc.scene.style.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import eclipse.qol.common.*;
import mindustry.ctype.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.ui.dialogs.*;
import mindustry.world.*;
import mindustry.world.blocks.storage.CoreBlock.*;

import static eclipse.qol.common.QolStyles.*;
import static eclipse.qol.common.Numbers.*;
import static mindustry.Vars.*;

/**
 * The production panel (O, or the wiki's Production button), in the wiki's look, in four tabs:
 * <ul>
 * <li>Overview: the base at a glance (power, shortages, stopped machines, the core filling up), what needs attention
 * (stopped machines grouped by block and reason, each a jump to why and how to fix it) and what runs short.</li>
 * <li>Resources: every material the base makes or uses, sortable and filterable; the selected one in detail: rates,
 * a one-minute graph, which of your machines make and use it, totals and advice.</li>
 * <li>Chains: a material's whole production chain for a target rate, drawn as a flow filling the panel.</li>
 * <li>Power: made, used, stored and satisfaction, a one-minute graph, and every generator and consumer as a share.</li>
 * </ul>
 * All numbers come from {@link ProductionStats}; the panel refreshes once a second.
 */
public class ProductionDialog extends BaseDialog{
    public static @Nullable ProductionDialog instance;
    public static @Nullable KeyBind key;

    /** A mod's own pages on materials and blocks that the panel links to (ECLIPSE's Codex). */
    public interface Pages{
        boolean has(UnlockableContent c);

        void open(UnlockableContent c);

        /** Why machines of a block stopped, and how to fix it. */
        void openStopped(Block block, MachineStatus.Status status);

        /** The pages' own start, from the panel's top bar. */
        void openHome();
    }

    /** The pages the panel links to; none (no links) unless a mod plugs its own in. */
    public static @Nullable Pages pages;
    /** The items the Resources tab can list (a mod hides its own internal items). */
    public static Boolf<Item> listed = i -> !i.isHidden();
    /** The machines whose uses of a raw material the Chains tab lists. */
    public static Boolf<Block> chainBlocks = b -> true;

    enum Tab{overview, resources, chains, power}
    enum Sort{name, made, used, net, core}
    enum Filter{all, raw, intermediate, advanced, liquids}

    Tab tab = Tab.overview;
    Sort sort = Sort.used;
    boolean descending = true;
    Filter filter = Filter.all;
    String search = "";
    @Nullable UnlockableContent selected;
    float chainRate = -1f;
    /** The chain graph's zoom, kept across refreshes and materials. */
    float chainZoom = 1f;
    float refresh;
    /** The tab and material shown before the last refresh (scroll positions are kept while they stay the same). */
    @Nullable Tab lastTab;
    @Nullable UnlockableContent lastSelected;

    @Nullable ScrollPane listPane;
    final Table bar, tabsBar = new Table(), body = new Table(), list = new Table(), right = new Table();
    final ObjectMap<UnlockableContent, Filter> categories = new ObjectMap<>();
    Button.ButtonStyle rowEven, rowOdd;
    final ProductionPower powerTab = new ProductionPower(this);
    final ProductionChains chains = new ProductionChains(this);
    final ProductionOverview overview = new ProductionOverview(this);

    /** Registers the key early (mod constructor) so the Controls menu lists it, under the given category. Desktop clients only. */
    public static void registerKey(String category){
        if(headless || mobile) return;
        key = KeyBind.add("eclipse_production", KeyCode.o, category);
        Events.run(Trigger.update, () -> {
            //the key being rebound in Controls would open the panel over that screen
            if(instance == null || !state.isGame() || !Core.input.keyTap(key) || ui.controls.isShown() || Core.scene.getKeyboardFocus() instanceof TextField) return;
            if(instance.isShown()){
                instance.hide();
            }else{
                instance.show();
            }
        });
    }

    /** The sampling (any client) and the panel. Call on ClientLoadEvent. */
    public static void install(){
        ProductionStats.install();
        instance = new ProductionDialog();
    }

    public static void open(){
        if(instance != null) instance.show();
    }

    /** Opens the panel on one material in the Resources tab (the wiki's line on what the base makes of it). */
    public static void openOn(UnlockableContent c){
        if(instance == null) return;
        instance.show();
        instance.select(c, Tab.resources);
    }

    public ProductionDialog(){
        super("@eclipse-production");
        bar = QolWidgets.frame(this);
        FitDialog.install(this);
        rowEven = rowStyle(rowA);
        rowOdd = rowStyle(rowB);
        addCloseListener();
        cont.margin(0f);
        //the tabs scroll sideways when they don't fit (a phone held upright); a tall tab below can't squash them
        cont.table(edge(well, steel, 2f, 0), t -> t.pane(Styles.noBarPane, tabsBar).growX().minHeight(46f).padLeft(10f).get().setScrollingDisabledY(true)).growX().row();
        cont.add(body).grow().pad(14f);
        buildTabs();
        shown(() -> {
            categories.clear(); //raw or not depends on the map, which may have changed
            buildBar();
            rebuild();
        });
        //a phone turned round, a window made narrower: another layout
        onResize(() -> {
            buildBar();
            rebuild();
        });
        update(() -> {
            //kicked, or the connection lost: nothing left to show, and it would stay open over the main menu
            if(!state.isGame()){
                hide(null);
                return;
            }
            if((refresh += Time.delta) < 60f) return;
            //don't rebuild under someone typing (search box, target rate): the field would lose focus
            if(Core.scene.getKeyboardFocus() instanceof TextField f && f.isDescendantOf(this)) return;
            //Chains only changes when asked: a rebuild would also cut off a drag across the chain
            if(tab == Tab.chains && !chains.stale) return;
            refresh = 0f;
            refreshData();
        });
    }

    /** The top bar: the title, where you are, the way to the mod's own pages and close. */
    void buildBar(){
        boolean narrow = QolWidgets.narrow();
        bar.clear();
        bar.add(Core.bundle.get("eclipse-production")).color(Color.white).padLeft(6f).padRight(14f);
        bar.label(ProductionDialog::where).color(dim).left().growX().minWidth(0f).ellipsis(true);
        if(pages != null){
            bar.button(narrow ? "" : Core.bundle.get("eclipse-wiki"), Icon.book, crossLink(), () -> pages.openHome())
                .height(44f).padLeft(8f).with(QolWidgets::iconText);
        }
        QolWidgets.closeButton(bar, this::hide);
    }

    /** The planet and the map or sector being played: "Serpulo · Frozen Forest". */
    static String where(){
        if(!state.isGame()) return "";
        String map = state.rules.sector != null ? state.rules.sector.name() : state.map != null ? state.map.name() : "";
        return state.rules.planet != null && !map.isEmpty() ? state.rules.planet.localizedName + "  ·  " + map : map;
    }

    static Button.ButtonStyle rowStyle(Color fill){
        return new Button.ButtonStyle(){{
            up = box(fill, Color.clear, 0f, 0f);
            over = box(hoverGlass, Color.clear, 0f, 0f);
            checked = box(rowSelected, accent, 2f, 0f);
        }};
    }

    void buildTabs(){
        tabsBar.clear();
        tabsBar.left();
        for(Tab t : Tab.values()){
            tabsBar.button(Core.bundle.get("eclipse-production.tab." + t.name()), tabStyle(), () -> {
                tab = t;
                rebuild();
            }).checked(b -> tab == t).height(46f).padRight(2f).with(QolWidgets::oneLine);
        }
    }

    void rebuild(){
        body.clear();
        right.setCullingArea(null); //a pane it was in leaves the area it showed, and draws nothing outside it
        if(selected == null && tab != Tab.chains){
            Seq<UnlockableContent> rows = rows();
            if(rows.any()) selected = rows.first();
        }
        if(tab != Tab.resources){
            body.add(right).grow();
        }else if(QolWidgets.narrow()){
            //side by side they are cut off on a phone held upright: the list above, the chosen material under it
            body.table(card(), this::leftPanel).growX().height(Core.graphics.getHeight() / Scl.scl(1f) * 0.36f).padBottom(10f).row();
            body.pane(Styles.smallPane, right).grow().get().setScrollingDisabledX(true);
        }else{
            //never narrower than the resources table's columns (small screens): FitDialog then shrinks the panel to fit
            float least = colName + 3f * colNum + colCore + 40f;
            body.table(card(), this::leftPanel).width(Math.max(Math.min(Core.graphics.getWidth() / Scl.scl(1f) * 0.42f, 700f), least)).growY().padRight(10f);
            body.add(right).grow();
        }
        refreshData();
    }

    void select(UnlockableContent c, Tab to){
        selected = c;
        chainRate = -1f;
        if(tab == to){
            refreshData(); //the list keeps its place
            return;
        }
        tab = to;
        rebuild();
    }

    void refreshData(){
        if(tab == Tab.resources) fillList();
        //the rebuild makes new scroll panes: remember where each was scrolled to and put it back (same layout, same order)
        Seq<ScrollPane> before = new Seq<>();
        panes(right, before);
        FloatSeq scrollX = new FloatSeq(), scrollY = new FloatSeq();
        for(ScrollPane p : before){
            scrollX.add(p.getScrollX());
            scrollY.add(p.getScrollY());
        }
        Tab shownTab = lastTab;
        UnlockableContent shownSelected = lastSelected;
        right.clear();
        right.top().left();
        right.background(null);
        switch(tab){
            case overview -> overview.overviewView();
            case resources -> resourceDetail();
            case chains -> chains.chainView();
            case power -> powerTab.powerView();
        }
        //wrapped text learns its height only when laid out, and asks for another layout: settle it now, or each refresh
        //draws one frame half laid out (a blink)
        for(int i = 0; i < 4 && needsLayout(); i++) validate();
        lastTab = tab;
        lastSelected = selected;
        if(shownTab != tab || shownSelected != selected) return; //another tab or material starts at the top
        Seq<ScrollPane> after = new Seq<>();
        panes(right, after);
        Runnable restore = () -> {
            for(int i = 0; i < after.size && i < scrollY.size; i++){
                after.get(i).setScrollXForce(scrollX.get(i));
                after.get(i).setScrollYForce(scrollY.get(i));
            }
        };
        restore.run();
        Core.app.post(restore);
    }

    static void panes(Element e, Seq<ScrollPane> out){
        if(e instanceof ScrollPane p) out.add(p);
        if(e instanceof Group g) for(Element child : g.getChildren()) panes(child, out);
    }

    /** A key number: icon, title, the value large in its colour, and a line under it. Returns the tile, for a {@link #bar}. */
    Table tile(Table t, Drawable icon, String titleKey, String value, Color color, String sub){
        boolean narrow = QolWidgets.narrow();
        Table tile = t.table(card(), b -> {
            b.top().left();
            b.table(h -> {
                h.left();
                h.add(new SizedIcon(icon)).size(20f).color(color).padRight(8f);
                h.add(Core.bundle.get(titleKey)).color(subtle).left();
            }).left().row();
            b.add(value).color(color).with(QolFonts.crisp(1.6f)).left().padTop(4f).row();
            b.add(sub).color(subtle).with(QolFonts.crisp(0.8f)).left().wrap().growX().row();
        }).growX().uniformX().minWidth(narrow ? 0f : 150f).pad(0f, 0f, narrow ? 10f : 0f, 10f).fillY().get();
        //two across on a phone held upright
        if(narrow && t.getChildren().size % 2 == 0) t.row();
        return tile;
    }

    /** A bar (0-1) under a tile's line. */
    static void bar(Table tile, float fraction, Color color){
        tile.add(new ProductionGraphs.Bar(Mathf.clamp(fraction), color)).growX().height(6f).padTop(6f);
    }

    static final float colName = 190f, colNum = 86f, colCore = 74f, rowHeight = 42f;

    void leftPanel(Table t){
        t.top();
        t.table(top -> {
            top.left();
            top.add(new SizedIcon(Icon.zoom)).size(20f).color(dim).padRight(8f);
            TextField field = top.field(search, s -> {
                search = s.trim().toLowerCase();
                fillList();
            }).growX().height(42f).get();
            field.setMessageText(Core.bundle.get("eclipse-production.search"));
        }).growX().padBottom(6f).row();
        t.table(pills -> {
            pills.left();
            for(Filter f : Filter.values()){
                pills.button(Core.bundle.get("eclipse-production.filter." + f.name()), chipStyle(), () -> {
                    filter = f;
                    fillList();
                }).checked(b -> filter == f).height(34f).padRight(6f).with(QolWidgets::oneLine);
            }
        }).growX().padBottom(8f).row();
        t.table(head -> {
            head.left().defaults().left();
            sortHeader(head, Sort.name, "eclipse-production.col.material", colName);
            sortHeader(head, Sort.made, "eclipse-production.col.made", colNum);
            sortHeader(head, Sort.used, "eclipse-production.col.used", colNum);
            sortHeader(head, Sort.net, "eclipse-production.col.net", colNum);
            sortHeader(head, Sort.core, "eclipse-production.col.core", colCore);
        }).growX().padBottom(2f).row();
        t.image().color(steel).height(2f).growX().padBottom(4f).row();
        listPane = t.pane(Styles.smallPane, list).grow().get();
        listPane.setScrollingDisabledX(true);
    }

    /** A sortable column title, at the start of its column like the values under it. */
    void sortHeader(Table head, Sort s, String key, float width){
        head.button(b -> {
            b.left();
            b.label(() -> (sort == s ? "[accent]" + (descending ? "v " : "^ ") : "[lightgray]") + Core.bundle.get(key));
        }, Styles.cleart, () -> {
            if(sort == s){
                descending = !descending;
            }else{
                sort = s;
                descending = s != Sort.name;
            }
            fillList();
        }).minWidth(width).growX().height(32f);
    }

    /** Every item (but upgrade modules, which have no chain) and liquid in the game: what the Chains tab picks from. */
    Seq<UnlockableContent> allMaterials(){
        Seq<UnlockableContent> out = new Seq<>();
        for(Item i : content.items()) if(listed.get(i)) out.add(i);
        for(Liquid l : content.liquids()) if(!l.isHidden()) out.add(l);
        return out;
    }

    Seq<UnlockableContent> rows(){
        Seq<UnlockableContent> rows = ProductionStats.tracked().select(c -> (filter == Filter.all || category(c) == filter)
            && (search.isEmpty() || c.localizedName.toLowerCase().contains(search)));
        if(sort == Sort.name){
            rows.sort(Structs.comparing(c -> c.localizedName));
        }else{
            rows.sort(Structs.comparingFloat(switch(sort){
                case made -> this::made;
                case used -> this::used;
                case net -> this::net;
                default -> c -> c instanceof Item i && player != null && player.core() != null ? player.core().items.get(i) : -1f;
            }));
        }
        if(descending) rows.reverse();
        return rows;
    }

    void fillList(){
        list.clear();
        list.top().left();
        Seq<UnlockableContent> rows = rows();
        if(rows.isEmpty()){
            list.add("[lightgray]" + Core.bundle.get("eclipse-production.empty")).wrap().growX().pad(10f);
            return;
        }
        Building core = player == null ? null : player.core();
        int index = 0;
        for(UnlockableContent c : rows){
            float m = made(c), u = used(c);
            Button row = new Button(index++ % 2 == 0 ? rowEven : rowOdd);
            row.left();
            row.table(n -> {
                n.left();
                n.image(c.uiIcon).size(26f).padLeft(8f).padRight(8f);
                n.add(c.localizedName).left().ellipsis(true).width(colName - 48f);
            }).minWidth(colName).growX().left();
            row.add(dimmed(rate(m), m)).minWidth(colNum).growX().left();
            row.add(dimmed(rate(u), u)).minWidth(colNum).growX().left();
            //net with a thin bar under it: red = share of the demand not covered, green = share of the output left over
            Table netCell = new Table();
            netCell.left().add(Math.abs(m - u) < 0.005f ? dimmed(rate(0f), 0f) : net(m - u, Math.max(m, u)));
            row.stack(new ProductionGraphs.NetBar(m, u), netCell).minWidth(colNum).growX().growY();
            int stock = c instanceof Item i && core != null ? core.items.get(i) : -1;
            row.add(stock < 0 ? "[#" + faint + "]-" : dimmed(String.valueOf(stock), stock)).minWidth(colCore).growX().left();
            row.setChecked(selected == c);
            row.clicked(() -> select(c, Tab.resources));
            list.add(row).growX().height(rowHeight).row();
        }
        if(listPane != null) QolWidgets.clampScroll(listPane);
    }

    /** Icon, name, tags (category, hot), and buttons to its wiki page and its chain. */
    void materialHeader(UnlockableContent c, boolean chainButton){
        right.table(top -> {
            top.left();
            top.table(box(well, steel, 2f, 6f), i -> i.image(c.uiIcon).size(64f)).padRight(14f);
            top.table(n -> {
                n.left().top().defaults().left();
                n.add(c.localizedName).style(Styles.outlineLabel).color(accent).with(QolFonts.crisp(1.3f)).row();
                n.table(tags -> {
                    tags.left();
                    QolWidgets.tag(tags, Core.bundle.get("eclipse-production.badge." + category(c).name()), subtle);
                    if(c.name.startsWith("eclipse-hot-")) QolWidgets.tag(tags, Core.bundle.get("eclipse-wiki.tag.hot"), heat);
                }).padTop(4f);
            }).growX().left();
            if(pages != null && pages.has(c)) top.button("@eclipse-production.wiki", Icon.book, Styles.flatt, () -> pages.open(c)).height(44f).padLeft(8f).with(QolWidgets::iconText);
            if(chainButton && c instanceof Item i && !RecipeTree.raw(i) && RecipeTree.sourceOf(i) != null){
                top.button("@eclipse-production.chain", Icon.tree, Styles.flatt, () -> select(c, Tab.chains)).height(44f).padLeft(4f).with(QolWidgets::iconText);
            }
        }).growX().padBottom(10f).row();
    }

    void resourceDetail(){
        UnlockableContent c = selected;
        if(c == null){
            right.add("[lightgray]" + Core.bundle.get("eclipse-production.empty"));
            return;
        }
        float m = made(c), u = used(c), n = m - u;
        materialHeader(c, true);
        CoreBuild core = player == null ? null : player.core();
        right.table(tiles -> {
            tiles.left();
            tile(tiles, Icon.upload, "eclipse-production.col.made", rate(m), madeColor,
                Core.bundle.format("eclipse-production.total", amount(ProductionStats.made.total.get(c, 0f))));
            tile(tiles, Icon.download, "eclipse-production.col.used", rate(u), usedColor,
                Core.bundle.format("eclipse-production.total", amount(ProductionStats.used.total.get(c, 0f))));
            tile(tiles, Icon.chartBar, "eclipse-production.col.net", signed(n, rate(n)), netColor(n, Math.max(m, u)),
                Core.bundle.format("eclipse-production.minute", rate(ProductionStats.averageNet(c))));
            float rec = ProductionStats.recovered.rate.get(c, 0f);
            if(rec > 0f){
                tile(tiles, Icon.refresh, "eclipse-production.col.recovered", rate(rec), good,
                    Core.bundle.format("eclipse-production.recovered-share", (int)Math.min(rec * 100f / Math.max(m, rec), 100f)));
            }
            if(c instanceof Item i && core != null){
                int have = core.items.get(i);
                bar(tile(tiles, Icon.box, "eclipse-production.col.core", String.valueOf(have), Color.white,
                    Core.bundle.format("eclipse-production.of-capacity", (int)(have * 100f / core.storageCapacity))), have / (float)core.storageCapacity, Color.orange);
            }
        }).growX().padBottom(10f).row();

        right.table(card(), g -> {
            ProductionGraphs.legend(g);
            g.add(new ProductionGraphs.LineGraph(() -> ProductionStats.made.history(c), () -> ProductionStats.used.history(c))).grow().minHeight(150f);
        }).growX().height(200f).padBottom(10f).row();

        right.table(cols -> {
            cols.top().left();
            cols.table(l -> shares(l, Core.bundle.get("eclipse-production.made-by"), ProductionStats.made.by.get(c),
                ProductionStats.made.byCount.get(c), madeColor)).growX().top().padRight(14f);
            cols.table(l -> shares(l, Core.bundle.get("eclipse-production.used-by"), ProductionStats.used.by.get(c),
                ProductionStats.used.byCount.get(c), usedColor)).growX().top();
        }).growX().padBottom(8f).row();

        Advice advice = advice(c, m, u);
        right.add(QolWidgets.callout(advice.callout, "", Core.bundle.format("eclipse-production.advice." + advice.name(), c.localizedName), 640f))
            .growX().left().padTop(6f).row();
    }

    /** One machine in a made-by, used-by or power list: icon, name and count, a bar, and its rate on the right. */
    static void shareRow(Table t, Block b, String label, float bar, String value, Color color){
        t.table(r -> {
            r.left();
            r.image(b.uiIcon).size(26f).padRight(8f);
            r.table(txt -> {
                txt.left().defaults().left();
                txt.add(label).with(QolFonts.crisp(0.9f)).row();
                txt.add(new ProductionGraphs.Bar(bar, color)).growX().height(5f).padTop(3f);
            }).growX();
            r.add(value).color(color).right().padLeft(8f);
        }).growX().padBottom(4f).row();
    }

    /** Blocks and their share of a rate, as bars: who makes (or uses) a material in your base. */
    void shares(Table t, String title, @Nullable ObjectFloatMap<Block> rates, @Nullable ObjectIntMap<Block> counts, Color color){
        t.top().left();
        QolWidgets.header(t, title);
        if(rates == null || rates.size == 0){
            t.add(Core.bundle.get("eclipse-production.nobody")).color(subtle).left().row();
            return;
        }
        float total = 0f, max = 0f;
        for(var e : rates){
            total += e.value;
            max = Math.max(max, e.value);
        }
        float fmax = max;
        Seq<Block> blocks = rates.keys().toSeq().sort(Structs.comparingFloat(b -> -rates.get(b, 0f)));
        int n = 0;
        for(Block b : blocks){
            if(++n > 5) break;
            float v = rates.get(b, 0f);
            shareRow(t, b, b.localizedName + "  [lightgray]×" + (counts == null ? 0 : counts.get(b, 0)), fmax <= 0f ? 0f : v / fmax, rate(v), color);
        }
        if(blocks.size > 5) t.add(Core.bundle.format("eclipse-production.attention.more", blocks.size - 5)).color(subtle).left().row();
        t.add(Core.bundle.format("eclipse-production.share-total", rate(total))).color(subtle).with(QolFonts.crisp(0.8f)).left().padTop(2f).row();
    }

    /** How the base is doing with a material: its text (eclipse-production.advice.NAME) and its callout (2 warning, 1 tip, 3 note). */
    enum Advice{
        none(2), shortage(2), full(1), surplus(1), idle(3), balanced(3);

        final int callout;

        Advice(int callout){
            this.callout = callout;
        }
    }

    Advice advice(UnlockableContent c, float m, float u){
        float big = Math.max(m, u), n = ProductionStats.averageNet(c);
        if(u > 0.001f && m <= 0.001f) return Advice.none;
        if(n < -0.02f * big) return Advice.shortage;
        if(n > 0.02f * big){
            CoreBuild core = player == null ? null : player.core();
            return c instanceof Item i && core != null && core.items.get(i) >= core.storageCapacity * 0.95f ? Advice.full : Advice.surplus;
        }
        return big <= 0.001f ? Advice.idle : Advice.balanced;
    }

    float made(UnlockableContent c){
        return ProductionStats.made.rate.get(c, 0f);
    }

    float used(UnlockableContent c){
        return ProductionStats.used.rate.get(c, 0f);
    }

    float net(UnlockableContent c){
        return made(c) - used(c);
    }

    Filter category(UnlockableContent c){
        return categories.get(c, () -> {
            if(c instanceof Liquid) return Filter.liquids;
            if(!(c instanceof Item i) || RecipeTree.raw(i)) return Filter.raw;
            RecipeTree.Source s = RecipeTree.sourceOf(i);
            if(s == null) return Filter.raw;
            return s.io.tier >= 3 ? Filter.advanced : Filter.intermediate;
        });
    }

    /** Zeroes in a muted gray, so real production and deficits stand out. */
    static String dimmed(String text, float value){
        return Math.abs(value) < 0.005f ? "[#" + faint + "]" + text : text;
    }

    static String net(float v, float scale){
        return "[#" + netColor(v, scale) + "]" + (v > 0.0005f ? "+" : "") + rate(v);
    }

    static Color netColor(float v, float scale){
        return v < -0.02f * scale ? bad : v > 0.02f * scale ? good : subtle;
    }

}
