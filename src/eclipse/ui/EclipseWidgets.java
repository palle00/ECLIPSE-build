package eclipse.ui;

import arc.*;
import arc.func.*;
import arc.graphics.*;
import arc.scene.style.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.util.*;
import eclipse.content.machines.*;
import eclipse.systems.*;
import mindustry.gen.*;
import mindustry.ui.*;
import mindustry.ui.dialogs.*;

import static eclipse.ui.EclipseStyles.*;

/** Widgets the wiki and the production panel share: tags, headings, callouts and a chain's summary line. */
public class EclipseWidgets{

    /** A recipe tier as a tag: its numeral and the power it needs, in the tier's colour. */
    public static void tierTag(Table t, int tier){
        tag(t, Core.bundle.format("eclipse-wiki.tag.tier-power", RecipeCrafter.roman(tier), Strings.autoFixed(RecipeCrafter.tierPower[tier] * 60f, 0)), tierColor(tier));
    }

    /** Under a production chain: the power its machines need and the highest tier among them. */
    public static void chainSummary(Table host, RecipeTree.Step root){
        int tier = RecipeTree.maxTier(root);
        host.table(t -> {
            t.left();
            tag(t, Core.bundle.format("eclipse-wiki.chain.power", Strings.autoFixed(RecipeTree.power(root) * 60f, 0)), accent);
            if(tier > 0) tierTag(t, tier);
        }).left().padTop(8f).row();
    }

    /** A small tag in a colour ("TIER III · 480/s", "HEAT 8"). */
    public static void tag(Table t, String text, Color color){
        t.table(solid(raised), b -> b.add(text.toUpperCase()).color(color).with(EclipseFonts.crisp(0.75f)).pad(2f, 7f, 2f, 7f)).pad(2f);
    }

    /**
     * Gives a full-screen dialog ECLIPSE's frame instead of the game's title and gold line: a solid dark backdrop with a
     * border, a top bar (returned, for the dialog to fill) and the dialog's content under it.
     */
    public static Table frame(BaseDialog d){
        d.clearChildren();
        d.background(box(deep, steel, 2f, 0f));
        Table bar = new Table(edge(well, steel, 2f, 0));
        bar.left().margin(8f, 10f, 8f, 10f);
        d.add(bar).growX().row();
        d.add(d.cont).grow();
        return bar;
    }

    /** The close button at the right end of a top bar. */
    public static void closeButton(Table bar, Runnable hide){
        bar.button(Icon.cancel, iconButton(), 20f, hide).size(44f).padLeft(8f);
    }

    /** Fills s with a dark search field and its icon; returns the text field. */
    public static TextField searchBox(Table s, String text, String hintKey, Cons<String> changed){
        s.background(box(panel, steel, 1f, 0f));
        s.left().margin(0f, 10f, 0f, 6f);
        s.image(Icon.zoom).size(18f).color(dim).padRight(8f);
        TextField.TextFieldStyle style = new TextField.TextFieldStyle(Styles.defaultField);
        style.background = style.focusedBackground = style.disabledBackground = new BaseDrawable();
        TextField field = s.field(text, style, changed::get).growX().height(40f).get();
        field.setMessageText(Core.bundle.get(hintKey));
        return field;
    }

    /** A section heading: small grey capitals with a rule after it. */
    public static void header(Table t, String text){
        t.table(h -> {
            h.left();
            h.add(text.toUpperCase()).color(dim).with(EclipseFonts.crisp(0.8f)).padRight(10f);
            h.image().color(steel).height(1f).growX();
        }).growX().padTop(14f).padBottom(6f).row();
    }

    /** A callout: kind 1 tip (green), 2 warning (red), 3 what comes next (blue). */
    public static Table callout(int kind, String title, String text, float width){
        Color c = kind == 2 ? bad : kind == 1 ? good : cyan;
        //the game font has no tick: the game's own icons
        Drawable mark = kind == 2 ? Icon.warning : kind == 1 ? Icon.ok : Icon.right;
        Table t = new Table(card());
        t.top().left();
        t.table(box(Color.clear, c, 2f, 0f), m -> m.image(mark).size(16f).color(c)).size(28f).top().padRight(10f);
        t.table(body -> {
            body.top().left().defaults().left();
            if(!title.isEmpty()) body.add(title).color(Color.white).wrap().width(width - 60f).padBottom(2f).row();
            body.add(text).color(subtle).wrap().width(width - 60f);
        }).growX();
        return t;
    }
}
