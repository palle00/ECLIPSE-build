package eclipse.ui;

import arc.*;
import arc.func.*;
import arc.graphics.*;
import arc.math.geom.*;
import arc.scene.*;
import arc.scene.style.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.augments.*;
import eclipse.content.machines.*;
import eclipse.qol.common.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.ui.EclipseStyles.*;
import static mindustry.Vars.*;

/** The wiki's left column: search, pinned and recent pages, and the catalogue. */
class WikiSidebar{
    final EclipseWiki wiki;

    static final Button.ButtonStyle bestStyle = new Button.ButtonStyle(){{
        up = box(goldWell, accentFrame, 2f, 8f);
        over = box(glassLit, accent, 2f, 8f);
        down = over;
    }};

    WikiSidebar(EclipseWiki wiki){
        this.wiki = wiki;
    }

    /** The table the rows go into: the sidebar's list, or the page while it shows search results. */
    Table out;
    /** The list's group rows by key, to scroll to one. */
    final ObjectMap<String, Element> groupRows = new ObjectMap<>();

    void buildList(){
        out = wiki.list;
        out.clear();
        //a button asks for its full width as its least: without the 0 a long name runs out of the list instead of being cut short
        out.top().left().defaults().left().growX().minWidth(0f);

        Seq<String> pins = EclipseWiki.keys(EclipseWiki.pinsKey);
        if(pins.any()){
            heading("eclipse-wiki.pinned", null);
            for(String k : pins) row(EclipseWiki.target(k));
        }

        boolean guidesOpen = wiki.openGroups.contains("eclipse-wiki.guides") || (wiki.current != null && wiki.current.target instanceof String id && !EclipseWiki.browse.equals(id));
        heading("eclipse-wiki.guides", null);
        groupRow("eclipse-wiki.guides", EclipseWiki.guideIcon("start"), WikiTexts.guides().size, guidesOpen);
        if(guidesOpen) for(WikiTexts.Guide g : WikiTexts.guides()) guideRow(g.id, null);
        heading("eclipse-wiki.browse", h -> {
            h.button("@eclipse-wiki.filter.all", chipStyle(), () -> { wiki.unlockedOnly = false; buildList(); }).checked(b -> !wiki.unlockedOnly).height(26f).padRight(4f).with(WikiSidebar::filterChip);
            h.button("@eclipse-wiki.filter.unlocked", chipStyle(), () -> { wiki.unlockedOnly = true; buildList(); }).checked(b -> wiki.unlockedOnly).height(26f).with(WikiSidebar::filterChip);
        });
        out.button(b -> {
            b.left();
            b.add(new SizedIcon(Icon.grid)).size(20f).color(accent).padRight(10f);
            b.add(Core.bundle.get("eclipse-wiki.browse.all")).left().growX().update(l -> l.setColor(((Button)l.parent).isChecked() ? accent : light));
        }, sideRow(), () -> wiki.openBrowse(true)).checked(x -> wiki.current != null && EclipseWiki.browse.equals(wiki.current.target) && wiki.query.isEmpty())
            .height(38f).row();
        for(Section s : sections()) section(s.key, all(s.filter));
        QolWidgets.clampScroll(pane());
    }

    /** What the list scrolls in: its own column, or the page on a narrow screen. */
    ScrollPane pane(){
        return wiki.narrow ? wiki.pageScroll : wiki.listScroll;
    }

    /** Opens a group of the catalogue and scrolls the list to it. */
    void openGroup(String key){
        wiki.openGroups.add(key);
        buildList();
        ScrollPane pane = pane();
        Element row = groupRows.get(key), all = pane.getWidget();
        if(row == null || !row.isDescendantOf(all)) return;
        Vec2 top = row.localToAscendantCoordinates(all, new Vec2(0f, row.getHeight()));
        pane.setScrollY(all.getHeight() - top.y);
    }

    /** The search results, on the page: the best match with why, then the rest grouped by how they matched. */
    void results(Table t, float width){
        out = t;
        Seq<WikiSearch.Group> groups = WikiSearch.search(wiki.query, wiki.unlockedOnly);
        if(groups.isEmpty()) t.add("[lightgray]" + Core.bundle.get("eclipse-wiki.search.none")).wrap().width(width).padTop(8f).row();
        WikiSearch.Hit best = groups.any() && groups.first().key.equals("eclipse-wiki.search.names") ? groups.first().hits.first() : null;
        Table list = new Table();
        list.top().left().defaults().left().growX().minWidth(0f);
        out = list;
        if(best != null) bestMatch(best, groups);
        for(WikiSearch.Group g : groups){
            int count = g.hits.size - (g.hits.contains(best, true) ? 1 : 0);
            if(count == 0) continue;
            groupHeader(g.key, count, false, null);
            for(WikiSearch.Hit h : g.hits){
                if(h == best) continue;
                if(h.guide != null){
                    guideRow(h.guide, h.reason);
                }else{
                    entryRow(h.content, h.reason);
                }
            }
        }
        t.add(list).width(width).left().row();
        out = wiki.list;
    }

    static void filterChip(TextButton b){
        QolWidgets.oneLine(b);
        EclipseFonts.crisp(b.getLabel(), 0.75f);
    }

    /** A small grey heading in capitals, with room on its right for controls. */
    void heading(String key, @Nullable Cons<Table> right){
        out.table(h -> {
            h.left();
            h.add(Core.bundle.get(key).toUpperCase()).color(dim).with(EclipseFonts.crisp(0.75f)).left().growX();
            if(right != null) right.get(h);
        }).padTop(out.hasChildren() ? 14f : 2f).padBottom(4f).padLeft(6f).row();
    }

    /** A group of the list as one row (icon, name, count); tapping it shows or hides what is in it. */
    void groupRow(String key, Drawable icon, int count, boolean open){
        groupRows.put(key, out.button(b -> {
            b.left();
            b.add(new SizedIcon(icon)).size(22f).padRight(10f);
            b.add(Core.bundle.get(key)).color(open ? Color.white : light).left().ellipsis(true).minWidth(0f).growX();
            b.add(String.valueOf(count)).color(dim).with(EclipseFonts.crisp(0.85f)).right().padLeft(6f).padRight(8f);
            b.add(new SizedIcon(open ? Icon.downOpen : Icon.rightOpen)).size(12f).color(dim).padRight(6f);
        }, sideRow(), () -> {
            if(!wiki.openGroups.remove(key)) wiki.openGroups.add(key);
            buildList();
        }).height(38f).get());
        out.row();
    }

    /** A group of the catalogue: its title's bundle key and what belongs in it. */
    static class Section{
        final String key;
        final Boolf<UnlockableContent> filter;

        Section(String key, Boolf<UnlockableContent> filter){
            this.key = key;
            this.filter = filter;
        }
    }

    /** The catalogue's groups in list order (the sidebar, and the Browse page's tiles). */
    static Seq<Section> sections(){
        Seq<Section> out = Seq.with(
            new Section("eclipse-wiki.items", c -> c instanceof Item && !(c instanceof AugmentModule)),
            new Section("eclipse-wiki.modules", c -> c instanceof AugmentModule),
            new Section("eclipse-wiki.liquids", c -> c instanceof Liquid));
        for(Category cat : Category.all){
            out.add(new Section("eclipse-wiki.cat." + cat.name(), c -> c instanceof Block b && !(b instanceof OreBlock) && b.category == cat && b.isVisible()));
        }
        out.addAll(new Section("eclipse-wiki.ores", c -> c instanceof OreBlock), new Section("eclipse-wiki.units", c -> c instanceof UnitType));
        return out;
    }

    /** The closest name on top, with why: for a material, where it comes from, what makes it and how much uses it. */
    void bestMatch(WikiSearch.Hit best, Seq<WikiSearch.Group> groups){
        UnlockableContent c = best.content;
        Seq<String> why = new Seq<>();
        if((c instanceof Item && !(c instanceof AugmentModule)) || c instanceof Liquid){
            for(WikiSearch.Group g : groups){
                if(g.key.equals("eclipse-wiki.search.ore")) why.add(Core.bundle.format("eclipse-wiki.search.why.ore", firstNames(g)));
                if(g.key.equals("eclipse-wiki.search.makes")) why.add(Core.bundle.format("eclipse-wiki.search.why.makes", firstNames(g)));
                if(g.key.equals("eclipse-wiki.search.uses")) why.add(Core.bundle.format("eclipse-wiki.search.why.uses", g.hits.size));
            }
        }
        if(why.isEmpty()) why.add(best.reason);
        groupHeader("eclipse-wiki.search.best", -1, false, null);
        Button b = out.button(bt -> {
            bt.left();
            bt.image(c.uiIcon).size(40f).top().padRight(10f);
            bt.table(t -> {
                t.left().defaults().left();
                t.add(c.localizedName).color(accent).wrap().growX().row();
                for(String s : why) t.add(s).color(subtle).with(EclipseFonts.crisp(0.8f)).wrap().growX().padTop(2f).row();
            }).growX();
        }, bestStyle, () -> wiki.open(c, null, true)).growX().padBottom(4f).get();
        out.row();
        WikiUI.hover(b, c);
    }

    /** "Pentlandite, Chalcopyrite": the first two results of a group. */
    static String firstNames(WikiSearch.Group g){
        Seq<String> names = new Seq<>();
        for(int i = 0; i < Math.min(2, g.hits.size); i++) names.add(g.hits.get(i).content.localizedName);
        return names.toString(", ");
    }

    void row(@Nullable Object target){
        if(target instanceof String id){
            guideRow(id, null);
        }else if(target instanceof UnlockableContent c){
            entryRow(c, null);
        }
    }

    /** A group heading; a foldable one toggles open and closed. */
    void groupHeader(String key, int count, boolean foldable, @Nullable Boolean open){
        out.button(b -> {
            b.left();
            if(foldable) b.add(new SizedIcon(open ? Icon.downOpen : Icon.rightOpen)).size(14f).color(subtle).padRight(6f);
            b.add(Core.bundle.get(key)).color(accent).left().growX();
            if(count >= 0) b.add(String.valueOf(count)).color(dim).right().padRight(4f);
        }, Styles.flatt, () -> {
            if(!foldable) return;
            if(!wiki.openGroups.remove(key)) wiki.openGroups.add(key);
            buildList();
        }).height(34f).padTop(6f).row();
        out.image().color(steel).height(2f).growX().padBottom(3f).row();
    }

    /** All ECLIPSE content matching the filter (and the unlocked filter). */
    Seq<UnlockableContent> all(Boolf<UnlockableContent> filter){
        return EclipseWiki.entries().select(c -> filter.get(c) && (!wiki.unlockedOnly || c.unlockedNow()));
    }

    void section(String key, Seq<UnlockableContent> entries){
        if(entries.isEmpty()) return;
        boolean open = wiki.openGroups.contains(key) || (wiki.current != null && wiki.current.target instanceof UnlockableContent c && entries.contains(c));
        groupRow(key, new TextureRegionDrawable(entries.first().uiIcon), entries.size, open);
        if(open) for(UnlockableContent c : entries) entryRow(c, null);
    }

    void entryRow(UnlockableContent c, @Nullable String reason){
        Button b = out.button(bt -> {
            bt.left();
            bt.image(c.uiIcon).size(24f).padRight(8f);
            bt.add(c.localizedName).left().ellipsis(true).minWidth(0f).growX().update(l -> l.setColor(bt.isChecked() ? accent : light));
            if(reason != null && !reason.isEmpty()){
                bt.add(reason).color(dim).with(EclipseFonts.crisp(0.75f)).right().padLeft(6f);
            }else{
                tierBadge(bt, c);
            }
        }, sideRow(), () -> wiki.open(c, null, true)).checked(x -> wiki.current != null && wiki.current.target == c).height(36f).padLeft(out == wiki.list ? 14f : 4f).get();
        out.row();
        WikiUI.hover(b, c);
    }

    void guideRow(String id, @Nullable String reason){
        out.button(b -> {
            b.left();
            b.add(new SizedIcon(EclipseWiki.guideIcon(id))).size(24f).padRight(8f);
            b.add(WikiTexts.guide(id).title).left().ellipsis(true).minWidth(0f).growX().update(l -> l.setColor(b.isChecked() ? accent : light));
            if(reason != null && !reason.isEmpty()) b.add(reason).color(dim).with(EclipseFonts.crisp(0.75f)).right().padLeft(6f);
        }, sideRow(), () -> wiki.open(id, null, true)).checked(x -> wiki.current != null && id.equals(wiki.current.target)).height(36f).padLeft(out == wiki.list ? 14f : 4f).row();
    }

    /** "II–V" in the colour of the highest tier, for universal machines. */
    static void tierBadge(Table t, UnlockableContent c){
        if(!(c instanceof RecipeCrafter rc) || rc.recipes.isEmpty()) return;
        int lo = 9, hi = 0;
        for(Recipe r : rc.recipes){
            lo = Math.min(lo, r.tier);
            hi = Math.max(hi, r.tier);
        }
        String text = lo == hi ? RecipeCrafter.roman(hi) : RecipeCrafter.roman(lo) + "–" + RecipeCrafter.roman(hi);
        EclipseWidgets.tag(t, text, tierColor(hi));
    }
}
