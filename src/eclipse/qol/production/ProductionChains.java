package eclipse.qol.production;

import arc.*;
import arc.graphics.*;
import arc.input.*;
import arc.math.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import eclipse.qol.common.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.*;

import static eclipse.qol.common.QolStyles.*;
import static eclipse.qol.common.Numbers.*;
import static eclipse.qol.production.ProductionDialog.*;
import static mindustry.Vars.*;

/**
 * The production panel's Chains tab: pick a material, then its whole chain for a target rate. The totals it takes, which
 * of its machines are built against how many it needs (missing ones first), and the chain as a flow to drag around.
 */
public class ProductionChains{
    final ProductionDialog dialog;
    /** The material list is open under the picker button. */
    boolean picking;
    String pickQuery = "";
    /** Chains looked at lately, newest first. */
    final Seq<UnlockableContent> recent = new Seq<>();
    @Nullable Table pickGrid;
    /** A new target rate was typed in: plan the chain again on the next refresh. */
    boolean stale;

    static final Button.ButtonStyle pickStyle = new Button.ButtonStyle(){{
        up = box(panel, frameLit, 2f, 8f);
        over = box(raised, accent, 2f, 8f);
        down = over;
    }};

    ProductionChains(ProductionDialog dialog){
        this.dialog = dialog;
    }

    void chainView(){
        stale = false;
        UnlockableContent c = dialog.selected;
        if(c != null && dialog.chainRate <= 0f) dialog.chainRate = Math.max(Math.max(dialog.used(c), dialog.made(c)), 1f);
        pickerRow(c);
        if(picking || c == null) picker();
        if(c == null) return;
        if(!hasChain(c)){
            rawChain(c);
            return;
        }
        remember(c);
        RecipeTree.Step root = RecipeTree.plan((Item)c, dialog.chainRate);
        totals(root);

        //what has to be built, as a grid across the panel, then the chain under it
        float width = Core.graphics.getWidth() / Scl.scl(1f) - 60f;
        Table needs = new Table().top().left();
        needed(root, needs, Mathf.clamp((int)(width / 320f), 1, 4));
        QolWidgets.header(dialog.right, Core.bundle.get("eclipse-production.chains.needed"));
        dialog.right.add(needs).growX().row();
        dialog.right.table(flow -> flow(flow, c, root)).grow();
    }

    /** "Chain for [material ▾] at [rate] /s", and the wiki page; on a narrow screen the rate has a line of its own. */
    void pickerRow(@Nullable UnlockableContent c){
        boolean rate = c != null && hasChain(c), narrow = QolWidgets.narrow();
        dialog.right.table(row -> {
            row.left();
            row.add(Core.bundle.get("eclipse-production.chains.for")).color(subtle).padRight(10f);
            row.button(b -> {
                b.left();
                if(c != null) b.image(c.uiIcon).size(28f).padRight(8f);
                b.add(c == null ? Core.bundle.get("eclipse-production.chains.pick") : c.localizedName).color(Color.white).padRight(10f);
                b.add(new SizedIcon(Icon.downOpen)).size(14f).color(subtle);
            }, pickStyle, () -> {
                picking = !picking;
                pickQuery = "";
                dialog.refreshData();
            }).height(46f).padRight(12f);
            if(rate && !narrow) rateField(row);
            row.add().growX();
            if(c != null && pages != null && pages.has(c)) row.button("@eclipse-production.wiki", Icon.book, Styles.flatt, () -> pages.open(c)).height(44f).with(QolWidgets::iconText);
        }).growX().padBottom(8f).row();
        if(rate && narrow) dialog.right.table(this::rateField).left().padBottom(8f).row();
    }

    /** The target rate: Enter or the button plans the chain for it. */
    void rateField(Table row){
        row.add(Core.bundle.get("eclipse-wiki.tree.rate") + " ").color(subtle);
        row.field(Strings.autoFixed(dialog.chainRate, 2), TextField.TextFieldFilter.floatsOnly, text -> {
            float v = Strings.parseFloat(text, -1f);
            if(v > 0f && v <= 10000f){
                dialog.chainRate = v;
                stale = true;
            }
        }).width(90f).get().keyDown(KeyCode.enter, dialog::refreshData);
        row.add(" /s").padRight(6f);
        row.button(b -> b.add(new SizedIcon(Icon.refresh)).size(20f), Styles.cleari, dialog::refreshData).size(40f);
    }

    /** The materials to pick from: a search box, then what runs short, what was looked at lately, and all of them. */
    void picker(){
        dialog.right.table(box(well, steel, 2f, 10f), p -> {
            p.top().left();
            TextField field = p.field(pickQuery, s -> {
                pickQuery = s.trim().toLowerCase();
                fillPicker();
            }).growX().height(42f).get();
            field.setMessageText(Core.bundle.get("eclipse-production.chains.search"));
            p.row();
            pickGrid = new Table().top().left();
            p.pane(Styles.smallPane, pickGrid).growX().maxHeight(300f).padTop(6f).get().setScrollingDisabledX(true);
            fillPicker();
            if(!mobile) Core.app.post(() -> Core.scene.setKeyboardFocus(field));
        }).growX().padBottom(10f).row();
    }

    void fillPicker(){
        if(pickGrid == null) return;
        pickGrid.clear();
        pickGrid.top().left();
        Seq<UnlockableContent> all = dialog.allMaterials().select(this::hasChain).sort(Structs.comparing(c -> c.localizedName));
        if(!pickQuery.isEmpty()){
            Seq<UnlockableContent> matches = all.select(c -> c.localizedName.toLowerCase().contains(pickQuery));
            if(matches.isEmpty()) pickGrid.add(Core.bundle.get("eclipse-production.chains.no-match")).color(subtle).left().pad(6f);
            group("matches", matches);
            return;
        }
        group("short", ProductionStats.tracked().select(c -> hasChain(c) && dialog.net(c) < -0.02f * Math.max(dialog.made(c), dialog.used(c))));
        group("recent", recent);
        group("all", all);
    }

    void group(String key, Seq<UnlockableContent> materials){
        if(materials.isEmpty()) return;
        pickGrid.add(Core.bundle.get("eclipse-production.chains.group." + key)).color(subtle).with(QolFonts.crisp(0.75f)).left().padTop(6f).padBottom(2f).row();
        Table grid = new Table().left();
        int cols = Mathf.clamp((int)((Core.graphics.getWidth() / Scl.scl(1f) - 160f) / 214f), 1, 5), n = 0;
        for(UnlockableContent c : materials){
            grid.button(b -> {
                b.left();
                b.image(c.uiIcon).size(24f).padLeft(6f).padRight(8f);
                b.add(c.localizedName).left().ellipsis(true).width(146f);
            }, dialog.rowEven, () -> pick(c)).size(206f, 40f).pad(2f).checked(b -> dialog.selected == c);
            if(++n % cols == 0) grid.row();
        }
        pickGrid.add(grid).left().row();
    }

    void pick(UnlockableContent c){
        picking = false;
        pickQuery = "";
        dialog.select(c, Tab.chains);
    }

    void remember(UnlockableContent c){
        recent.remove(c);
        recent.insert(0, c);
        recent.truncate(6);
    }

    boolean hasChain(UnlockableContent c){
        return c instanceof Item i && !RecipeTree.raw(i) && RecipeTree.sourceOf(i) != null;
    }

    /** What the whole chain takes: machines, power, raw materials and liquids. */
    void totals(RecipeTree.Step root){
        ObjectFloatMap<Block> machines = RecipeTree.machines(root);
        int total = machineCount(machines);
        ObjectFloatMap<UnlockableContent> in = RecipeTree.totals(root);
        Seq<UnlockableContent> raw = in.keys().toSeq().select(c -> c instanceof Item).sort(Structs.comparingFloat(c -> -in.get(c, 0f)));
        Seq<UnlockableContent> liquids = in.keys().toSeq().select(c -> c instanceof Liquid).sort(Structs.comparingFloat(c -> -in.get(c, 0f)));
        int count = total;
        dialog.right.table(tiles -> {
            tiles.left();
            dialog.tile(tiles, Icon.crafting, "eclipse-production.chains.machines", String.valueOf(count), Color.white,
                Core.bundle.format("eclipse-production.chains.kinds", machines.size));
            dialog.tile(tiles, Icon.power, "eclipse-production.chains.power", power(RecipeTree.power(root) * 60f), accent,
                Core.bundle.get("eclipse-production.chains.power.sub"));
            dialog.tile(tiles, Icon.production, "eclipse-production.chains.raw-title", String.valueOf(raw.size), Color.white, list(raw, in));
            dialog.tile(tiles, Icon.liquid, "eclipse-production.chains.liquids", String.valueOf(liquids.size), cyan, list(liquids, in));
        }).growX().padBottom(10f).row();
    }

    /** Whole machines: a chain that needs 1.2 of a machine needs 2 of them. */
    public static int machineCount(ObjectFloatMap<Block> machines){
        int total = 0;
        for(var e : machines) total += Mathf.ceil(e.value - 0.0001f);
        return total;
    }

    /** "6/s Titanium, 2/s Copper and 2 more". */
    public static String list(Seq<UnlockableContent> materials, ObjectFloatMap<UnlockableContent> rates){
        if(materials.isEmpty()) return Core.bundle.get("eclipse-production.chains.none");
        StringBuilder s = new StringBuilder();
        for(int i = 0; i < Math.min(3, materials.size); i++){
            if(i > 0) s.append(", ");
            s.append(rate(rates.get(materials.get(i), 0f))).append(' ').append(materials.get(i).localizedName);
        }
        if(materials.size > 3) s.append(' ').append(Core.bundle.format("eclipse-production.chains.more", materials.size - 3));
        return s.toString();
    }

    /** Every machine of the chain: what it makes here, and how many you have built against how many the chain needs. */
    void needed(RecipeTree.Step root, Table t, int cols){
        ObjectFloatMap<Block> machines = RecipeTree.machines(root);
        ObjectMap<Block, Seq<String>> makes = new ObjectMap<>();
        collect(root, makes);
        Seq<Block> blocks = machines.keys().toSeq();
        blocks.sort(Structs.comparingInt(b -> built(b) - needed(machines, b)));
        for(Block b : blocks){
            int need = needed(machines, b), have = built(b);
            boolean ok = have >= need;
            Cell<Table> cell = t.table(card(), r -> {
                r.left();
                r.image(b.uiIcon).size(32f).padRight(10f);
                r.table(n -> {
                    n.left().defaults().left();
                    n.add(b.localizedName).ellipsis(true).growX().minWidth(0f).row();
                    n.add(makes.get(b, Seq::new).toString(", ")).color(subtle).with(QolFonts.crisp(0.8f)).ellipsis(true).growX().minWidth(0f);
                }).growX().minWidth(0f);
                r.table(s -> {
                    s.right();
                    s.add(new SizedIcon(ok ? Icon.ok : Icon.cancel)).size(16f).color(ok ? good : bad).padRight(6f);
                    s.add(Core.bundle.format("eclipse-production.chains.built", have, need)).color(ok ? good : bad);
                    if(!ok) s.row().add(Core.bundle.format("eclipse-production.chains.missing", need - have)).color(subtle).with(QolFonts.crisp(0.8f)).colspan(2).right();
                }).right().padLeft(8f);
            }).growX().uniformX().pad(0f, 0f, 6f, 6f);
            if(t.getChildren().size % cols == 0) cell.row();
        }
    }

    static int needed(ObjectFloatMap<Block> machines, Block b){
        return Mathf.ceil(machines.get(b, 0f) - 0.0001f);
    }

    static int built(Block b){
        return player == null ? 0 : player.team().data().getCount(b);
    }

    static void collect(RecipeTree.Step s, ObjectMap<Block, Seq<String>> out){
        if(s.source != null) out.get(s.source.io.block, Seq::new).addUnique(s.item.localizedName);
        for(RecipeTree.Step in : s.inputs) collect(in, out);
    }

    /** The chain as a flow in its own pane: drag to move around, scroll to zoom, tap a material for its chain. */
    void flow(Table t, UnlockableContent c, RecipeTree.Step root){
        t.top().left();
        QolWidgets.header(t, Core.bundle.get("eclipse-production.chains.flow"));
        ChainGraph graph = new ChainGraph(root, x -> {
            if(x != c) dialog.select(x, Tab.chains);
        });
        graph.zoom = dialog.chainZoom;
        graph.onZoom = z -> dialog.chainZoom = z;
        t.table(box(well, steel, 1f, 6f), f -> f.pane(Styles.smallPane, graph).grow()).grow().minHeight(220f).left().row();
        t.add(Core.bundle.get(mobile ? "eclipse-production.chains.drag.mobile" : "eclipse-production.chains.drag")).color(subtle).with(QolFonts.crisp(0.8f)).left().padTop(4f);
    }

    /** A raw material has no chain of its own: show what it goes into instead, each a jump to that chain. */
    void rawChain(UnlockableContent c){
        dialog.right.add("[lightgray]" + Core.bundle.format("eclipse-production.chains.raw", c.localizedName)).wrap().growX().left().padBottom(10f).row();
        Seq<UnlockableContent> products = new Seq<>();
        for(Block b : content.blocks()){
            if(!chainBlocks.get(b) || !b.isVisible()) continue;
            for(MachineIO job : MachineIO.jobs(b)){
                if(!job.needs(c) || !RecipeTree.usable.get(job)) continue;
                for(ItemStack o : job.out) products.addUnique(o.item);
                for(LiquidStack o : job.liqOut) products.addUnique(o.liquid);
            }
        }
        products.remove(c);
        if(products.isEmpty()){
            dialog.right.add("[lightgray]" + Core.bundle.format("eclipse-production.chains.unused", c.localizedName)).wrap().growX().left();
            return;
        }
        QolWidgets.header(dialog.right, Core.bundle.get("eclipse-production.chains.used-in"));
        Table grid = new Table().top().left();
        int cols = Mathf.clamp((int)((Core.graphics.getWidth() / Scl.scl(1f) - 40f) / 216f), 1, 3), n = 0;
        for(UnlockableContent p : products){
            grid.button(b -> {
                b.left();
                b.image(p.uiIcon).size(28f).padLeft(8f).padRight(8f);
                b.add(p.localizedName).left().ellipsis(true).width(150f);
            }, dialog.rowEven, () -> dialog.select(p, Tab.chains)).size(210f, 44f).pad(3f);
            if(++n % cols == 0) grid.row();
        }
        dialog.right.pane(Styles.smallPane, grid).grow().top();
    }
}
