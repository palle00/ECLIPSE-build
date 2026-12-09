package eclipse.ui;

import arc.*;
import arc.func.*;
import arc.scene.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import eclipse.content.augments.*;
import mindustry.*;
import mindustry.ctype.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static eclipse.ui.EclipseStyles.*;
import static eclipse.ui.EclipseWidgets.*;
import static eclipse.ui.Numbers.*;

/** The wiki's own widgets: page text, recipe cards and links with hover cards. The shared ones are in {@link EclipseWidgets}. */
public class WikiUI{

    /** Guide or page text: paragraphs, headings on their own line, "!tip|!warn|!next Title|text" callouts and code blocks. */
    public static void text(Table t, String text, float width){
        Seq<String> parts = GuideChapters.splitCode(text);
        for(int i = 0; i < parts.size; i++){
            if(i % 2 == 1){
                t.add(code(parts.get(i))).left().padBottom(10f).row();
            }else{
                paragraphs(t, parts.get(i), width);
            }
        }
    }

    /** A logic program: tapping it copies it, ready for the processor editor's Edit, Load from Clipboard. */
    static Button code(String program){
        Button b = new Button(new Button.ButtonStyle(){{
            up = box(well, steel, 2f, 10f);
            over = box(raised, frameHover, 2f, 10f);
            down = box(raised, accentFrame, 2f, 10f);
        }});
        b.left().top();
        b.add(program).color(cyan).left().top().growX();
        b.table(c -> {
            c.image(Icon.copySmall).size(16f).color(subtle).padRight(4f);
            c.add(Core.bundle.get("eclipse-wiki.copy")).color(subtle).with(EclipseFonts.crisp(0.8f));
        }).top().right().padLeft(24f);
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
     * Amounts are per craft; liquids per second.
     */
    public static Table recipeCard(Seq<ItemStack> in, Seq<LiquidStack> liqIn, Seq<ItemStack> out, Seq<LiquidStack> liqOut, float seconds,
                                   Cons<Table> tags, @Nullable Cons<Table> buttons, Cons<UnlockableContent> open, float width){
        Table card = new Table(card());
        card.left();
        int per = width > 900f ? 3 : 2;
        Table ins = new Table().left(), outs = new Table().left();
        int n = 0;
        for(ItemStack s : in){ chip(ins, s.item, s.amount + " ", rate(s.amount / seconds), open); if(++n % per == 0) ins.row(); }
        for(LiquidStack s : liqIn){ chip(ins, s.liquid, "", rate(s.amount * 60f), open); if(++n % per == 0) ins.row(); }
        n = 0;
        for(ItemStack s : out){ chip(outs, s.item, s.amount + " ", rate(s.amount / seconds), open); if(++n % 2 == 0) outs.row(); }
        for(LiquidStack s : liqOut){ chip(outs, s.liquid, "", rate(s.amount * 60f), open); if(++n % 2 == 0) outs.row(); }
        card.add(ins).left();
        card.table(a -> {
            a.add("→").color(subtle).with(EclipseFonts.crisp(1.4f)).row();
            a.add(Strings.autoFixed(seconds, 2) + " s").color(subtle).with(EclipseFonts.crisp(0.8f));
        }).pad(0f, 10f, 0f, 10f);
        card.add(outs).left().growX();
        card.row();
        card.table(bottom -> {
            bottom.left();
            bottom.table(tags).left().growX();
            if(buttons != null) bottom.table(buttons).right().padLeft(8f);
        }).colspan(3).growX().padTop(4f);
        return card;
    }

}
