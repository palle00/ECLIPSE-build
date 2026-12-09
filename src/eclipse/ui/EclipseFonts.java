package eclipse.ui;

import arc.*;
import arc.freetype.*;
import arc.freetype.FreeTypeFontGenerator.*;
import arc.func.*;
import arc.graphics.*;
import arc.graphics.Texture.*;
import arc.graphics.g2d.*;
import arc.graphics.g2d.Font.*;
import arc.scene.*;
import arc.scene.ui.*;
import arc.scene.ui.Label.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import arc.util.*;
import mindustry.core.*;
import mindustry.ui.*;

/**
 * The game's fonts baked at the size text is shown. Mindustry bakes its font once at 18 px (times the UI scale), so
 * scaling it with fontScale or Font.getData().setScale stretches that bitmap and looks soft; these fonts are made from
 * the same font file with the same shadow or outline, at each size on demand, and drawn at scale 1. Menus that must
 * fit a screen are built at their size with {@link #scaled} rather than scaled down. The player's font choice is in
 * {@link FontChoice}.
 * <p>
 * Original created by UnQuis.
 */
public class EclipseFonts{
    public enum Kind{ plain, outline }

    /** Menus are built again at a new size only in steps of this, so a window resized by a pixel rebuilds nothing. */
    public static final float stepSize = 1f / 64f;

    static final IntMap<Font> plain = new IntMap<>(), outline = new IntMap<>();
    /** The scale each crisp label was given, for {@link FitDialog}; weak, so labels of closed menus are not kept. */
    static final java.util.WeakHashMap<Label, Float> scales = new java.util.WeakHashMap<>();
    static @Nullable FreeTypeFontGenerator main;
    /** The font laid over every baked font: the player's choice, or the game's Japanese font on a Japanese system. */
    static @Nullable FreeTypeFontGenerator over;
    static boolean overChecked;
    static java.lang.reflect.Field productField;

    /** A label baked at {@code scale} times the UI font: use in place of Cell.fontScale. */
    public static Cons<Label> crisp(float scale){
        return label -> crisp(label, scale);
    }

    /** A label baked at {@code scale} times the UI font, keeping its outline if it has one: use in place of Label.setFontScale. */
    public static void crisp(Label label, float scale){
        scales.put(label, scale);
        apply(label, get(isOutline(label.getStyle().font) ? Kind.outline : Kind.plain, scale), 1f);
    }

    /** The font at {@code scale} times the UI font's size, to draw at scale 1. */
    public static Font get(Kind kind, float scale){
        int size = size(scale);
        IntMap<Font> cache = kind == Kind.outline ? outline : plain;
        Font font = cache.get(size);
        if(font == null) cache.put(size, font = bake(kind, size));
        return font;
    }

    /**
     * Runs {@code build} with the UI scale multiplied by {@code k}, so what it lays out comes out k times larger or
     * smaller, its crisp text baked at that size. Cells take their sizes and pads in pixels when they are set, so the
     * result keeps that size; unlike a scale transform it draws every letter on whole pixels and stays sharp.
     */
    public static void scaled(float k, Runnable build){
        float product = product();
        Scl.setProduct(product * k);
        try{
            build.run();
        }finally{
            Scl.setProduct(product);
        }
    }

    /** {@code k} rounded down to a {@link #stepSize}. */
    public static float step(float k){
        return Math.max(stepSize, (float)Math.floor(k / stepSize) * stepSize);
    }

    /**
     * Lays {@code font} over the game's own fonts and every crisp font, those baked already and those to come, the way
     * the game lays its Japanese font over its own: every letter {@code font} has comes from it, the rest (icons,
     * scripts it lacks) from the game's font.
     */
    static void layOver(FreeTypeFontGenerator font){
        over = font;
        overChecked = true;
        Fonts.def.getData().setOverride(generate(font, Kind.plain, size(1f)).getData());
        Fonts.outline.getData().setOverride(generate(font, Kind.outline, size(1f)).getData());
        for(IntMap.Entry<Font> e : plain) e.value.getData().setOverride(generate(font, Kind.plain, e.key).getData());
        for(IntMap.Entry<Font> e : outline) e.value.getData().setOverride(generate(font, Kind.outline, e.key).getData());
        //labels laid out before this keep the old letters until they are laid out again
        relayout(Core.scene.root);
    }

    static void relayout(Group group){
        for(Element e : group.getChildren()){
            e.invalidate();
            if(e instanceof Group g) relayout(g);
        }
        group.invalidate();
    }

    static void apply(Label label, Font font, float k){
        LabelStyle style = new LabelStyle(label.getStyle());
        style.font = font;
        label.setStyle(style);
        label.setFontScale(1f / k);
    }

    /** Pixel size at {@code scale} times the UI font: the game's own is Scl.scl(18) cut to an int, so scale 1 matches it. */
    static int size(float scale){
        return Math.max(6, Math.min(256, (int)(Scl.scl(18f) * scale)));
    }

    static boolean isGameFont(Font font){
        return font == Fonts.def || font == Fonts.outline || plain.containsValue(font, true) || outline.containsValue(font, true);
    }

    static boolean isOutline(Font font){
        return font == Fonts.outline || outline.containsValue(font, true);
    }

    /** The UI scale setting: Scl has no getter for it. */
    static float product(){
        try{
            if(productField == null){
                productField = Scl.class.getDeclaredField("product");
                productField.setAccessible(true);
            }
            return productField.getFloat(null);
        }catch(ReflectiveOperationException e){
            throw new IllegalStateException("Scl.product is gone: a game update renamed it", e);
        }
    }

    /** The game's own font file. */
    static FreeTypeFontGenerator main(){
        if(main == null) main = new FreeTypeFontGenerator(Core.files.internal("fonts/font.woff"));
        return main;
    }

    /** What is laid over baked fonts, if anything; the game's Japanese font on a Japanese system, as Fonts.loadExtraFonts does. */
    static @Nullable FreeTypeFontGenerator over(){
        if(!overChecked){
            overChecked = true;
            if("ja".equals(java.util.Locale.getDefault().getLanguage())) over = new FreeTypeFontGenerator(Core.files.internal("fonts/font_jp.woff"));
        }
        return over;
    }

    static Font bake(Kind kind, int size){
        Font font = generate(main(), kind, size);
        FreeTypeFontGenerator on = over();
        if(on != null) font.getData().setOverride(generate(on, kind, size).getData());
        font.getData().markupEnabled = true;
        copyIcons(font);
        return font;
    }

    static Font generate(FreeTypeFontGenerator from, Kind kind, int size){
        FreeTypeFontParameter p = new FreeTypeFontParameter();
        p.size = size;
        p.incremental = true;
        p.characters = "\0";
        p.minFilter = p.magFilter = TextureFilter.linear;
        //the game's packer: its first page holds the content icons copied in below
        p.packer = UI.packer;
        if(kind == Kind.outline){
            p.borderColor = Color.darkGray;
            p.borderWidth = size / 9f;
            p.spaceX -= (int)p.borderWidth;
        }else{
            p.shadowColor = Color.darkGray;
            p.shadowOffsetY = Math.max(1, Math.round(size / 9f));
        }
        return from.generateFont(p);
    }

    /** The item, block and unit icons (":copper:") are glyphs the game adds to its own fonts at load; scale them over. */
    static void copyIcons(Font font){
        if(font.getRegions().first().texture != Fonts.def.getRegions().first().texture) return;
        FontData from = Fonts.def.getData(), to = font.getData();
        float k = to.lineHeight / from.lineHeight;
        for(Glyph[] page : from.glyphs){
            if(page == null) continue;
            for(Glyph g : page){
                if(g == null || !g.fixedWidth || g.page != 0) continue;
                Glyph c = new Glyph();
                c.id = g.id;
                c.u = g.u;
                c.v = g.v;
                c.u2 = g.u2;
                c.v2 = g.v2;
                c.width = Math.round(g.width * k);
                c.height = Math.round(g.height * k);
                c.xoffset = Math.round(g.xoffset * k);
                c.yoffset = Math.round(g.yoffset * k);
                c.xadvance = Math.round(g.xadvance * k);
                c.fixedWidth = true;
                c.page = 0;
                to.setGlyph(c.id, c);
            }
        }
    }
}
