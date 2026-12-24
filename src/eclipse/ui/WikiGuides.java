package eclipse.ui;

import arc.*;
import arc.graphics.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import eclipse.qol.common.*;
import eclipse.qol.lineupgrader.*;
import eclipse.qol.production.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.ui.*;
import mindustry.world.*;

import static eclipse.ui.EclipseStyles.*;
import static mindustry.Vars.*;

/** Guide pages: chapters, callouts and the checklists that read the player's base. */
class WikiGuides{
    final EclipseWiki wiki;

    WikiGuides(EclipseWiki wiki){
        this.wiki = wiki;
    }

    static String guideText(WikiTexts.Guide guide){
        //the QOL page names the keys as currently bound, so a rebound key shows correctly
        if(guide.id.equals("qol")) return Core.bundle.formatString(guide.text, EclipseWiki.keyName(EclipseWiki.entryKey), EclipseWiki.keyName(UpgradePlanner.key),
            EclipseWiki.keyName(ProductionDialog.key), EclipseWiki.keyName(StallOverlay.key));
        return guide.text;
    }

    void chapterPage(WikiTexts.Guide guide, Seq<GuideChapters.Chapter> chapters, int index){
        String id = guide.id;
        float w = wiki.textWidth();
        GuideChapters.Chapter ch = chapters.get(index);
        if(chapters.size > 1) wiki.page.add(ch.title).color(accent).with(EclipseFonts.crisp(1.15f)).padBottom(6f).row();
        WikiUI.text(wiki.page, ch.body, w);

        //the checklist: rows tick themselves from the player's base
        Seq<String> checks = ch.checks.select(c -> GuideChapters.checkBlock(c) != null);
        if(checks.any()){
            int done = checks.count(c -> GuideChapters.built(GuideChapters.checkBlock(c)) > 0);
            EclipseWidgets.header(wiki.page, state.isGame() ? Core.bundle.format("eclipse-wiki.checklist.progress", done, checks.size) : Core.bundle.get("eclipse-wiki.checklist"));
            for(String check : checks) checkRow(check, w);
        }
        if(id.equals("logic") && index == chapters.size - 1) wiki.overview.logicGuide();
        if(id.equals("compare") && index == chapters.size - 1) WikiTables.build(wiki, wiki.page);
        if(index < chapters.size - 1){
            wiki.page.button(Core.bundle.format("eclipse-wiki.next-chapter", chapters.get(index + 1).title), Icon.right, Styles.flatt, () -> wiki.open(id, "c" + (index + 1), true))
                .height(44f).padTop(10f).left().with(QolWidgets::iconText).row();
        }else if(guide.related.any()){
            EclipseWidgets.header(wiki.page, Core.bundle.get("eclipse-wiki.related"));
            Table links = new Table();
            for(String name : guide.related){
                UnlockableContent c = EclipseWiki.byName(name);
                if(c != null) wiki.link(links, c, null);
            }
            wiki.page.add(WikiUI.columns(links, w, 3)).left().row();
        }
    }

    /** A checklist row: "eclipse-gear-press What to do|Why", or just the block's name for "Build a ..." and its description. */
    void checkRow(String check, float width){
        Block b = GuideChapters.checkBlock(check);
        int built = GuideChapters.built(b);
        boolean done = built > 0;
        GuideChapters.Callout text = check.indexOf(' ') > 0 ? GuideChapters.callout(check)
            : new GuideChapters.Callout(Core.bundle.format("eclipse-wiki.check.build", b.localizedName), b.description == null ? "" : b.description);
        wiki.page.table(card(), r -> {
            r.left();
            r.table(box(Color.clear, done ? good : outline, 3f, 0f), box -> { if(done) box.add(new SizedIcon(Icon.ok))
                .size(16f).color(good); }).size(26f).padRight(10f);
            r.image(b.uiIcon).size(40f).padRight(10f);
            r.table(tt -> {
                tt.left().defaults().left();
                tt.add(text.title).wrap().width(width - 300f).row();
                tt.add(text.text).color(subtle).with(EclipseFonts.crisp(0.85f)).wrap().width(width - 300f);
            }).growX();
            if(built >= 0 && done){
                r.add(Core.bundle.format("eclipse-wiki.checklist.built", built)).color(good).right().padLeft(10f);
            }else{
                r.button("@eclipse-wiki.checklist.show", Styles.flatt, () -> wiki.open(b, null, true)).height(36f).right().padLeft(10f).with(QolWidgets::oneLine);
            }
        }).width(width).left().padBottom(4f).row();
    }
}
