package eclipse.ui;

import arc.*;
import arc.func.*;
import arc.math.*;
import arc.scene.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.augments.*;
import eclipse.qol.common.*;
import mindustry.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.ui.EclipseStyles.*;
import static eclipse.ui.EclipseWidgets.*;
import static eclipse.qol.common.Numbers.*;

/** The wiki's own widgets: page text, recipe cards and links with hover cards. The shared ones are in {@link EclipseWidgets}. */
public class WikiUI{

    /** Guide or page text: paragraphs, headings on their own line, "!tip|!warn|!next Title|text" callouts and code blocks. */
    public static void text(Table t, String text, float width){
        Seq<String> parts = GuideChapters.splitCode(text);
        for(int i = 0; i < parts.size; i++){
            if(i % 2 == 1){
                wide(t, code(parts.get(i), width), width).padBottom(10f).row();
            }else{
                paragraphs(t, parts.get(i), width);
            }
        }
    }

    /** A logic program: tapping it copies it, ready for the processor editor's Edit, Load from Clipboard. */
    static Button code(String program, float width){
        Button b = new Button(new Button.ButtonStyle(){{
            up = box(well, steel, 2f, 10f);
            over = box(raised, frameHover, 2f, 10f);
            down = box(raised, accentFrame, 2f, 10f);
        }});
        b.left().top();
        Cell<Label> text = b.add(program).color(cyan).left().top().growX();
        Table copy = new Table();
        copy.add(new SizedIcon(Icon.copy)).size(16f).color(subtle).padRight(4f);
        copy.add(Core.bundle.get("eclipse-wiki.copy")).color(subtle).with(EclipseFonts.crisp(0.8f));
        if(text.get().getPrefWidth() + copy.getPrefWidth() + Scl.scl(50f) > Scl.scl(width)){
            b.row();
            b.add(copy).left().padTop(6f);
        }else{
            b.add(copy).top().right().padLeft(24f);
        }
        b.clicked(() -> {
            Core.app.setClipboardText(program);
            Vars.ui.showInfoFade(Core.bundle.get("copied"));
        });
        return b;
    }

    static void paragraphs(Table t, String text, float width){
        for(String para : text.split("\n\n")){
            String p = para.trim();
            if(p.isEmpty()) continue;
            int kind = GuideChapters.calloutKind(p);
            if(kind > 0){
                GuideChapters.Callout c = GuideChapters.callout(p);
                t.add(callout(kind, c.title, c.text, width)).width(width).left().padTop(4f).padBottom(6f).row();
                continue;
            }
            //a paragraph that opens with a heading line ("[accent]Stage 2: titanium[]")
            int nl = p.indexOf('\n');
            String first = nl < 0 ? p : p.substring(0, nl);
            if(first.startsWith("[accent]") && first.endsWith("[]") && first.indexOf("[]") == first.length() - 2){
                t.add(first.substring(8, first.length() - 2)).color(accent).left().padTop(8f).padBottom(2f).row();
                if(nl < 0) continue;
                p = p.substring(nl + 1);
            }
            t.add(p).wrap().width(width).left().padBottom(8f).row();
        }
    }

    /** A clickable icon + name (+ amount) with a hover card; ECLIPSE content opens in the wiki, vanilla in the database. */
    public static void link(Table t, UnlockableContent c, @Nullable String amount, Cons<UnlockableContent> open){
        Button b = t.button(bt -> {
            bt.left().margin(2f, 6f, 2f, 10f);
            bt.image(c.uiIcon).size(24f).padRight(6f);
            bt.add((amount == null ? "" : "[lightgray]" + amount + "[] ") + c.localizedName).left();
        }, tileStyle(), () -> open.get(c)).height(36f).pad(2f).left().get();
        hover(b, c);
    }

    /** The hover card: icon, name, kind and the first sentence of its description. */
    public static void hover(Element e, UnlockableContent c){
        if(Vars.mobile) return;
        e.addListener(new Tooltip(t -> {
            t.background(box(deep, accent, 2f, 10f));
            t.table(row -> {
                row.left();
                row.image(c.uiIcon).size(48f).padRight(10f);
                row.table(n -> {
                    n.left().defaults().left();
                    n.add(c.localizedName).color(accent).row();
                    n.add(kindLine(c)).color(subtle).with(EclipseFonts.crisp(0.85f));
                });
            }).left().row();
            String d = firstSentence(c);
            if(!d.isEmpty()) t.add(d).wrap().width(300f).left().padTop(6f).row();
            t.add(Core.bundle.get(EclipseWiki.hasPage(c) ? "eclipse-wiki.hover.open" : "eclipse-wiki.hover.database")).color(dim).with(EclipseFonts.crisp(0.8f)).left().padTop(4f);
        }){{
            allowMobile = false;
        }});
    }

    static String firstSentence(UnlockableContent c){
        String text = WikiTexts.text(c);
        if(text == null) text = c.description;
        if(text == null) return "";
        text = text.replace("\n", " ");
        int dot = text.indexOf(". ");
        return dot > 0 && dot < 220 ? text.substring(0, dot + 1) : text.length() > 220 ? text.substring(0, 217) + "..." : text;
    }

    /** What a piece of content is: a section of the sidebar ("Items", plural) or the kind of one entry ("Item"). */
    public static String kind(UnlockableContent c, boolean plural){
        if(c instanceof OreBlock) return Core.bundle.get("eclipse-wiki.ores");
        if(c instanceof Block b) return Core.bundle.get("eclipse-wiki.cat." + b.category.name());
        if(c instanceof AugmentModule) return Core.bundle.get(plural ? "eclipse-wiki.modules" : "eclipse-wiki.kind.module-short");
        if(c instanceof Item) return Core.bundle.get(plural ? "eclipse-wiki.items" : "eclipse-wiki.kind.item");
        if(c instanceof Liquid) return Core.bundle.get(plural ? "eclipse-wiki.liquids" : "eclipse-wiki.kind.liquid");
        return Core.bundle.get(plural ? "eclipse-wiki.units" : "eclipse-wiki.kind.unit");
    }

    /** The kind line under a name: a module's tier, a block's size and section, or the kind. */
    public static String kindLine(UnlockableContent c){
        if(c instanceof AugmentModule m) return Core.bundle.format("eclipse-wiki.kind.module", m.romanTier());
        if(c instanceof Block b) return b.size + "×" + b.size + " · " + kind(c, false);
        return kind(c, false);
    }

    /** A row of links laid out in columns: as many as the width has room for, at most this many. */
    static Table columns(Table row, float width, int most){
        Seq<Element> all = new Seq<>(row.getChildren());
        float widest = 1f;
        for(Element e : all) widest = Math.max(widest, e.getPrefWidth() + Scl.scl(4f));
        int cols = Mathf.clamp((int)(Scl.scl(width) / widest), 1, most);
        Table grid = new Table().left();
        for(int i = 0; i < all.size; i++){
            Cell<?> old = row.getCell(all.get(i));
            grid.add(all.get(i)).set(old).left();
            if(i % cols == cols - 1) grid.row();
        }
        return grid;
    }

    /** Adds something that may be wider than the page: it then scrolls sideways, where FitDialog would shrink the whole wiki. */
    static Cell<?> wide(Table page, Element content, float width){
        if(content.getPrefWidth() <= Scl.scl(width)) return page.add(content).left();
        ScrollPane pane = new ScrollPane(content, Styles.smallPane);
        pane.setScrollingDisabledY(true);
        return page.add(pane).width(width).left();
    }

    /** One input or output: icon, "2 Nickel" and its rate per second underneath. */
    static void chip(Table t, UnlockableContent c, String amount, String perSecond, Cons<UnlockableContent> open){
        Button b = t.button(bt -> {
            bt.left();
            bt.image(c.uiIcon).size(28f).padRight(6f);
            bt.table(txt -> {
                txt.left().defaults().left();
                txt.add(amount + c.localizedName).with(EclipseFonts.crisp(0.9f)).row();
                txt.add(perSecond).color(cyan).with(EclipseFonts.crisp(0.75f));
            });
        }, tileStyle(), () -> open.get(c)).pad(2f).left().get();
        hover(b, c);
    }

    /**
     * A recipe as a card: inputs, an arrow with the craft time, outputs, then tags (tier, heat...) and optional buttons.
     * Amounts are per craft; liquids per second. Too wide for the page (a phone held upright), the parts stand under each other.
     */
    public static Table recipeCard(Seq<ItemStack> in, Seq<LiquidStack> liqIn, Seq<ItemStack> out, Seq<LiquidStack> liqOut, float seconds,
                                   Cons<Table> tags, @Nullable Cons<Table> buttons, Cons<UnlockableContent> open, float width){
        Table card = new Table(card());
        card.left();
        int per = width > 900f ? 3 : 2;
        Table inRow = new Table(), outRow = new Table();
        for(ItemStack s : in) chip(inRow, s.item, s.amount + " ", rate(s.amount / seconds), open);
        for(LiquidStack s : liqIn) chip(inRow, s.liquid, "", rate(s.amount * 60f), open);
        for(ItemStack s : out) chip(outRow, s.item, s.amount + " ", rate(s.amount / seconds), open);
        for(LiquidStack s : liqOut) chip(outRow, s.liquid, "", rate(s.amount * 60f), open);
        float room = width - 30f;
        Table ins = columns(inRow, room, per), outs = columns(outRow, room, 2);
        boolean stacked = ins.getPrefWidth() + outs.getPrefWidth() + Scl.scl(80f) > Scl.scl(room);
        card.add(ins).left();
        if(stacked) card.row();
        card.table(a -> {
            a.add(new SizedIcon(stacked ? Icon.down : Icon.right)).size(18f).color(subtle).padBottom(stacked ? 0f : 4f).padRight(stacked ? 8f : 0f);
            if(!stacked) a.row();
            a.add(Strings.autoFixed(seconds, 2) + " s").color(subtle).with(EclipseFonts.crisp(0.8f));
        }).left().pad(stacked ? 4f : 0f, 10f, stacked ? 4f : 0f, 10f);
        if(stacked) card.row();
        card.add(outs).left().growX();
        card.row();
        card.table(bottom -> {
            bottom.left();
            bottom.table(t -> {
                t.left();
                tags.get(t);
            }).left().growX();
            if(buttons == null) return;
            if(stacked) bottom.row();
            Cell<Table> b = bottom.table(buttons);
            if(stacked) b.left().padTop(6f); else b.right().padLeft(8f);
        }).colspan(stacked ? 1 : 3).growX().padTop(4f);
        return card;
    }

}
