package eclipse.ui;

import arc.*;
import arc.graphics.*;
import arc.math.*;
import arc.scene.style.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import eclipse.qol.common.*;
import eclipse.qol.production.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.ui.*;
import mindustry.world.*;

import static eclipse.ui.EclipseStyles.*;
import static mindustry.Vars.*;

/**
 * The wiki's start page: where Getting Started stands with its next unticked step, the pages looked at lately, every
 * guide, and every part of the catalogue as a tile. A narrow screen has no sidebar: there the sidebar's list (which
 * has the recent pages and the guides too) or the search results take the place of those two.
 */
class WikiBrowse{
    final EclipseWiki wiki;

    static final Button.ButtonStyle tileStyle = new Button.ButtonStyle(){{
        up = box(panel, steel, 2f, 8f);
        over = box(raised, frameHover, 2f, 8f);
        down = over;
    }};

    WikiBrowse(EclipseWiki wiki){
        this.wiki = wiki;
    }

    void page(){
        Table p = wiki.page;
        float w = wiki.pageWidth();
        if(!wiki.query.isEmpty()){
            EclipseWidgets.header(p, Core.bundle.format("eclipse-wiki.search.best-for", wiki.query));
            wiki.sidebar.results(p, w);
            return;
        }
        guides(p, w);
        if(w >= 900f){
            float half = (w - 16f) / 2f;
            p.table(row -> {
                row.top().left();
                row.table(l -> gettingStarted(l, half)).width(half).top().padRight(16f);
                row.table(r -> recent(r, half)).width(half).top();
            }).left().row();
        }else{
            gettingStarted(p, w);
            recent(p, w);
        }
        categories(p, w);
        if(wiki.narrow) catalogue(p, "eclipse-wiki.browse.all", w);
    }

    /** Getting Started's checklist: how much is done and the next step, which opens its chapter. */
    void gettingStarted(Table p, float w){
        WikiTexts.Guide guide = WikiTexts.guide("start");
        if(guide == null) return;
        Seq<GuideChapters.Chapter> chapters = GuideChapters.parse(guide.title, WikiGuides.guideText(guide));
        int total = 0, done = 0, chapter = -1;
        String next = null;
        for(int i = 0; i < chapters.size; i++){
            for(String check : chapters.get(i).checks){
                Block b = GuideChapters.checkBlock(check);
                if(b == null) continue;
                total++;
                if(GuideChapters.built(b) > 0){
                    done++;
                }else if(next == null){
                    next = check;
                    chapter = i;
                }
            }
        }
        int at = chapter, finished = done, steps = total;
        String step = next;
        EclipseWidgets.header(p, guide.title);
        p.table(card(), c -> {
            c.left().defaults().left();
            if(!state.isGame()){
                c.add(Core.bundle.get("eclipse-wiki.browse.start.menu")).color(subtle).wrap().width(w - 40f).row();
            }else{
                c.add(Core.bundle.format("eclipse-wiki.browse.start.progress", finished, steps)).row();
                c.add(new ProductionGraphs.Bar(steps == 0 ? 0f : finished / (float)steps, accent)).growX().height(6f).padTop(6f).padBottom(8f).row();
                if(step == null){
                    c.add(Core.bundle.get("eclipse-wiki.browse.start.done")).color(good).row();
                }else{
                    Block b = GuideChapters.checkBlock(step);
                    String title = step.indexOf(' ') > 0 ? GuideChapters.callout(step).title : Core.bundle.format("eclipse-wiki.check.build", b.localizedName);
                    c.table(box(well, frameLit, 2f, 8f), n -> {
                        n.left();
                        n.image(b.uiIcon).size(32f).padRight(10f);
                        n.add(Core.bundle.format("eclipse-wiki.browse.start.next", title)).color(accent).wrap().growX();
                    }).growX().row();
                }
            }
            c.button(Core.bundle.get("eclipse-wiki.browse.start.open"), Icon.book, crossLink(),
                () -> wiki.open("start", at >= 0 ? "c" + at : null, true)).height(40f).padTop(8f).with(QolWidgets::iconText);
        }).width(w).padBottom(10f).row();
    }

    /** The pages looked at lately, one tap away. */
    void recent(Table p, float w){
        Seq<Object> targets = EclipseWiki.keys(EclipseWiki.recentKey).map(EclipseWiki::target).select(t -> t != null);
        if(targets.isEmpty()) return;
        EclipseWidgets.header(p, Core.bundle.get("eclipse-wiki.recent"));
        grid(p, w, targets);
    }

    void guides(Table p, float w){
        EclipseWidgets.header(p, Core.bundle.get("eclipse-wiki.guides"));
        grid(p, w, WikiTexts.guides().map(g -> (Object)g.id));
    }

    /** Pages as buttons filling the width, as many across as fit; long names are cut short. */
    void grid(Table p, float w, Seq<Object> targets){
        int cols = columns(w, 230f), n = 0;
        float cell = (w - cols * 4f) / cols;
        Table grid = new Table().left();
        for(Object t : targets){
            grid.button(b -> {
                b.left().margin(0f, 8f, 0f, 8f);
                b.add(new SizedIcon(icon(t))).size(26f).padRight(10f);
                b.add(name(t)).color(light).left().ellipsis(true).width(cell - 60f);
            }, tileStyle, () -> wiki.open(t, null, true)).size(cell, 44f).pad(2f);
            if(++n % cols == 0) grid.row();
        }
        p.add(grid).left().padBottom(6f).row();
    }

    /** Every catalogue group as a tile: tapping one opens that group in the list (the sidebar, or below on a narrow screen). */
    void categories(Table p, float w){
        EclipseWidgets.header(p, Core.bundle.get("eclipse-wiki.browse"));
        int cols = Mathf.clamp((int)(w / 200f), 2, 4), n = 0;
        float tile = (w - cols * 6f) / cols;
        Table grid = new Table().left();
        for(WikiSidebar.Section s : WikiSidebar.sections()){
            Seq<UnlockableContent> entries = wiki.sidebar.all(s.filter);
            if(entries.isEmpty()) continue;
            grid.button(b -> {
                b.left().margin(0f, 12f, 0f, 12f);
                b.image(entries.first().uiIcon).size(30f).padRight(12f);
                b.table(t -> {
                    t.left().defaults().left();
                    t.add(Core.bundle.get(s.key)).color(Color.white).ellipsis(true).width(tile - 80f).row();
                    t.add(String.valueOf(entries.size)).color(dim).with(EclipseFonts.crisp(0.8f));
                }).growX();
            }, tileStyle, () -> wiki.sidebar.openGroup(s.key)).size(tile, 64f).pad(3f);
            if(++n % cols == 0) grid.row();
        }
        p.add(grid).left().padBottom(6f).row();
    }

    /** The sidebar's list on this page: the whole catalogue, or the search results while searching. */
    void catalogue(Table p, String title, float w){
        EclipseWidgets.header(p, Core.bundle.get(title));
        p.add(wiki.list).width(w).left().row();
    }

    static int columns(float width, float cell){
        return Mathf.clamp((int)(width / cell), 1, 6);
    }

    static String name(Object target){
        return target instanceof String id ? WikiTexts.guide(id).title : ((UnlockableContent)target).localizedName;
    }

    static Drawable icon(Object target){
        return target instanceof String id ? EclipseWiki.guideIcon(id) : new TextureRegionDrawable(((UnlockableContent)target).uiIcon);
    }
}
