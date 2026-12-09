package eclipse.ui;

import arc.*;
import arc.func.*;
import arc.graphics.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import eclipse.systems.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.blocks.storage.CoreBlock.*;

import static eclipse.ui.EclipseStyles.*;
import static eclipse.ui.Numbers.*;
import static eclipse.ui.ProductionDialog.*;
import static mindustry.Vars.*;

/** The production panel's Overview tab: what needs attention, shortages and what is filling up. */
class ProductionOverview{
    final ProductionDialog dialog;

    ProductionOverview(ProductionDialog dialog){
        this.dialog = dialog;
    }

    void overviewView(){
        float pm = ProductionStats.powerMade, pu = ProductionStats.powerUsed;
        Seq<UnlockableContent> shortages = ProductionStats.tracked().select(c -> dialog.net(c) < -0.02f * Math.max(dialog.made(c), dialog.used(c)) && dialog.used(c) > 0.001f)
            .sort(Structs.comparingFloat(dialog::net));
        CoreBuild core = player == null ? null : player.core();
        Seq<Item> filling = new Seq<>();
        if(core != null) for(Item i : content.items()) if(core.items.get(i) >= core.storageCapacity * 0.9f && dialog.net(i) > 0.001f) filling.add(i);
        int stopped = ProductionStats.crafters - ProductionStats.running;

        dialog.right.table(tiles -> {
            tiles.left().top();
            float sat = ProductionStats.satisfaction;
            boolean low = sat < 0.999f;
            bar(dialog.tile(tiles, Icon.power, "eclipse-production.tile.power", signed(pm - pu, power(pm - pu)), low ? bad : pm > 0f ? good : subtle,
                Core.bundle.format("eclipse-production.tile.power.sub", power(pm), power(pu), (int)(sat * 100))), sat, low ? bad : good);
            dialog.tile(tiles, Icon.warning, "eclipse-production.tile.short", String.valueOf(shortages.size), shortages.any() ? bad : good,
                Core.bundle.get(shortages.any() ? "eclipse-production.tile.short.sub" : "eclipse-production.tile.short.none"));
            Table stoppedTile = dialog.tile(tiles, Icon.cancel, "eclipse-production.tile.stopped", stopped + " / " + ProductionStats.crafters,
                stopped > 0 ? Color.orange : good, Core.bundle.format("eclipse-production.tile.stopped.sub", ProductionStats.running));
            if(ProductionStats.crafters > 0) bar(stoppedTile, ProductionStats.running / (float)ProductionStats.crafters, good);
            dialog.tile(tiles, Icon.box, "eclipse-production.tile.full", String.valueOf(filling.size), filling.any() ? Color.orange : good,
                Core.bundle.get(filling.any() ? "eclipse-production.tile.full.sub" : "eclipse-production.tile.full.none"));
        }).growX().padBottom(14f).row();

        dialog.right.table(cols -> {
            cols.top().left();
            cols.table(this::attention).grow().top().padRight(16f);
            cols.table(r -> {
                r.top().left();
                shortages(r, shortages);
                fillingUp(r, filling, core);
            }).width(Math.min(Core.graphics.getWidth() / Scl.scl(1f) * 0.32f, 520f)).top();
        }).grow();
    }

    /** Stopped machines, grouped by block and reason: why (the wiki's fix) and where (the K overlay). */
    void attention(Table t){
        t.top().left();
        EclipseWidgets.header(t, Core.bundle.get("eclipse-production.attention"));
        Seq<ProductionStats.Stall> stalls = ProductionStats.stalls;
        if(stalls.isEmpty()){
            t.add(EclipseWidgets.callout(1, Core.bundle.get("eclipse-production.attention.none"), Core.bundle.get("eclipse-production.attention.none.text"), 560f)).growX().left().row();
            return;
        }
        Table rows = new Table().top().left();
        int shown = 0;
        for(ProductionStats.Stall s : stalls){
            if(++shown > 14) break;
            rows.table(card(), r -> {
                r.left();
                r.image(s.block.uiIcon).size(36f).padRight(10f);
                r.table(txt -> {
                    txt.left().defaults().left();
                    txt.add("×" + s.count + "  " + s.block.localizedName).row();
                    txt.add(s.status.text()).color(StallOverlay.color(s.status.kind)).with(EclipseFonts.crisp(0.85f));
                }).growX();
                if(s.status.content != null) r.image(s.status.content.uiIcon).size(26f).padRight(10f);
                if(EclipseWiki.hasPage(s.block)) r.button("@eclipse-production.why", Icon.book, Styles.flatt,
                    () -> EclipseWiki.openStopped(s.block, s.status)).height(38f).padRight(4f);
                //a toggle: phones have no K key to hide the marks again
                r.button(StallOverlay.shown ? "@eclipse-production.hide" : "@eclipse-production.show", StallOverlay.shown ? Icon.eyeOff : Icon.eye, Styles.flatt, () -> {
                    StallOverlay.shown = !StallOverlay.shown;
                    if(!StallOverlay.shown){
                        Core.app.post(dialog::refreshData); //after the click: the rebuild removes this button
                        return;
                    }
                    dialog.hide();
                    ui.showInfoToast(Core.bundle.get(mobile ? "eclipse-production.show.toast.mobile" : "eclipse-production.show.toast"), 4f);
                }).height(38f);
            }).growX().padBottom(4f).row();
        }
        if(stalls.size > 14) rows.add(Core.bundle.format("eclipse-production.attention.more", stalls.size - 14)).color(subtle).left().row();
        t.pane(Styles.smallPane, rows).grow().top().get().setScrollingDisabledX(true);
    }

    void shortages(Table t, Seq<UnlockableContent> shortages){
        EclipseWidgets.header(t, Core.bundle.get("eclipse-production.short"));
        if(shortages.isEmpty()){
            t.add(Core.bundle.get("eclipse-production.short.none")).color(subtle).left().padBottom(6f).row();
            return;
        }
        int n = 0;
        for(UnlockableContent c : shortages){
            if(++n > 6) break;
            float m = dialog.made(c), u = dialog.used(c);
            row(t, c, c.localizedName, txt -> txt.add(Core.bundle.format("eclipse-production.made-used", rate(m), rate(u))).color(subtle).with(EclipseFonts.crisp(0.8f)),
                b -> b.add(net(m - u, Math.max(m, u))).right().padLeft(8f));
        }
    }

    void fillingUp(Table t, Seq<Item> filling, @Nullable CoreBuild core){
        if(core == null) return;
        EclipseWidgets.header(t, Core.bundle.get("eclipse-production.filling"));
        if(filling.isEmpty()){
            t.add(Core.bundle.get("eclipse-production.filling.none")).color(subtle).left().row();
            return;
        }
        int n = 0;
        for(Item i : filling){
            if(++n > 4) break;
            float frac = core.items.get(i) / (float)core.storageCapacity;
            row(t, i, i.localizedName + "  [lightgray]" + (int)(frac * 100) + "%",
                txt -> txt.add(new ProductionGraphs.Bar(frac, frac >= 0.999f ? bad : Color.orange)).width(180f).height(5f).padTop(3f),
                b -> b.add("+" + rate(dialog.net(i))).color(good).right().padLeft(8f));
        }
    }

    /** A resource row: its icon, its name over a detail line, a value on the right; it opens the resource. */
    void row(Table t, UnlockableContent c, String name, Cons<Table> detail, Cons<Table> value){
        t.button(b -> {
            b.left();
            b.image(c.uiIcon).size(28f).padRight(8f);
            b.table(txt -> {
                txt.left().defaults().left();
                txt.add(name).row();
                detail.get(txt);
            }).growX();
            value.get(b);
        }, dialog.rowEven, () -> dialog.select(c, Tab.resources)).growX().height(48f).padBottom(2f).row();
    }
}
