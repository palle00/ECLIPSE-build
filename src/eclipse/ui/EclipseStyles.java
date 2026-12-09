package eclipse.ui;

import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.scene.style.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.ui.*;

/**
 * ECLIPSE's interface look in one place: every colour its screens use, and the frames and button styles built from
 * them. UI code imports this statically ({@code import static eclipse.ui.EclipseStyles.*}) and takes its colours from
 * here instead of writing Color.valueOf values. Each colour is defined once; the names further down are what the
 * individual screens call them.
 */
public class EclipseStyles{
    public static final Color
        accent = Pal.accent,
        orange = Color.valueOf("ff9a3c"),
        good = Color.valueOf("84f491"),
        bad = Color.valueOf("ff7b6b"),
        cyan = Color.valueOf("8fd8ff"),
        blue = Color.valueOf("4aa8ff"),
        ember = Color.valueOf("ff795e"),
        mapTint = Color.valueOf("5fd3ff"),
        sand = Color.valueOf("c9b58a"),
        silver = Color.valueOf("b8c0c8"),
        violet = Color.valueOf("c8a2ff"),
        coral = Color.valueOf("ff9a5a");

    //text, brightest first
    public static final Color
        light = Color.valueOf("c4c4cc"),
        subtle = Color.lightGray,
        muted = Color.valueOf("a1a1aa"),
        description = Color.valueOf("9a9aa6"),
        quiet = Color.valueOf("8f8f9c"),
        dim = Color.valueOf("6e6e7e"),
        faint = Color.valueOf("5a5a66"),
        //dark text on the gold accent
        ink = Color.valueOf("1d1608");

    //surfaces, darkest first; the translucent ones sit over the game
    public static final Color
        background = Color.valueOf("08080a"),
        deep = Color.valueOf("0a0b0f"),
        deepGlass = Color.valueOf("0c0d12e6"),
        footerFill = Color.valueOf("08080acc"),
        well = Color.valueOf("0f0f13"),
        wellGlass = Color.valueOf("0f0f13d9"),
        glass = Color.valueOf("101218f0"),
        panel = Color.valueOf("14141a"),
        panelGlass = Color.valueOf("15151bd9"),
        chipFill = Color.valueOf("15171ee6"),
        raised = Color.valueOf("1a1a21"),
        hoverGlass = Color.valueOf("1f1f27e6"),
        barTrack = Color.valueOf("26262f"),
        iconFill = Color.valueOf("282b3666"),
        //warm ones, under or around the accent
        continueFill = Color.valueOf("1d1810f2"),
        goldWell = Color.valueOf("221d10"),
        glassLit = Color.valueOf("2a2214f5"),
        bronze = Color.valueOf("3a3326");

    //lines and frames, darkest first
    public static final Color
        chipFrame = Color.valueOf("22222a"),
        steel = Color.valueOf("282b36"),
        frameDim = Color.valueOf("30303b"),
        frameLit = Color.valueOf("3a3d4a"),
        outline = Color.valueOf("45454f"),
        frameHover = Color.valueOf("4a4a58"),
        graphGrid = Color.valueOf("ffffff22"),
        accentFrame = Color.valueOf("ffd37fbf"),
        hereFrame = Color.valueOf("ffd37f99"),
        rowSelected = Color.valueOf("ffd37f26");

    //the eclipse itself: menu backdrop, loading screen, landing
    public static final Color
        eclipseDisk = Color.valueOf("07080a"),
        eclipseShade = Color.valueOf("060709"),
        eclipseAmber = Color.valueOf("f59e0b"),
        eclipseCyan = Color.valueOf("38bdf8"),
        eclipseFlare = Color.valueOf("ff8a3d"),
        menuGrid = Color.valueOf("2a2e393d"),
        crater = Color.valueOf("0c0e12"),
        craterLight = Color.valueOf("12151b"),
        sunLight = Color.valueOf("fff4d8"),
        sunEdge = Color.valueOf("ffd890");

    //what the screens call them
    public static final Color
        heat = orange,
        madeColor = blue,
        usedColor = orange,
        fill = glass,
        fillLit = glassLit,
        cardFill = glass,
        panelFill = deep,
        continueLit = glassLit,
        continueFrame = accentFrame,
        planetFill = deepGlass,
        rowA = wellGlass,
        rowB = panelGlass,
        ground = deep,
        knob = deep,
        line = raised,
        offTrack = frameLit;

    /** Recipe tiers 0 to 5. */
    static final Color[] tiers = {silver, silver, good, cyan, violet, coral};

    public static Color tierColor(int tier){
        return tiers[Math.max(0, Math.min(tier, 5))];
    }

    /** A flat fill of one colour. */
    public static Drawable solid(Color c){
        return ((TextureRegionDrawable)Tex.whiteui).tint(c);
    }

    /** A small gold tag with dark text, such as NEW. */
    public static Cell<Table> tag(Table table, String text){
        return table.table(solid(accent), x -> x.add(text).with(EclipseFonts.crisp(0.55f)).color(ink).pad(1f, 6f, 0f, 6f));
    }

    /** A flat panel with a frame, padded inside. */
    public static Drawable box(Color fill, Color frame, float stroke, float pad){
        BaseDrawable d = new BaseDrawable(){
            @Override
            public void draw(float x, float y, float width, float height){
                float a = Draw.getColor().a, s = Scl.scl(stroke);
                Draw.color(fill.r, fill.g, fill.b, fill.a * a);
                Fill.crect(x, y, width, height);
                if(s > 0f){
                    Draw.color(frame.r, frame.g, frame.b, frame.a * a);
                    Fill.crect(x, y, width, s);
                    Fill.crect(x, y + height - s, width, s);
                    Fill.crect(x, y, s, height);
                    Fill.crect(x + width - s, y, s, height);
                }
                Draw.color(1f, 1f, 1f, a);
            }
        };
        float p = Scl.scl(pad);
        d.setLeftWidth(p);
        d.setRightWidth(p);
        d.setTopHeight(p);
        d.setBottomHeight(p);
        return d;
    }

    public static Drawable card(){
        return box(panel, steel, 2f, 8f);
    }

    /** An octagon with cut corners (Mindustry's chamfered look), framed: the frame colour, then the fill inset by it. */
    public static Drawable chamfer(Color fillColor, Color frame, float cut){
        return new BaseDrawable(){
            @Override
            public void draw(float x, float y, float w, float h){
                float a = Draw.getColor().a, c = Scl.scl(cut), t = Scl.scl(1.5f);
                Draw.color(frame, frame.a * a);
                octagon(x, y, w, h, c);
                Draw.color(fillColor, fillColor.a * a);
                octagon(x + t, y + t, w - t * 2f, h - t * 2f, Math.max(c - t * 0.6f, 0f));
                Draw.color(1f, 1f, 1f, a);
            }
        };
    }

    static void octagon(float x, float y, float w, float h, float c){
        Fill.crect(x + c, y, w - c * 2f, h);
        Fill.crect(x, y + c, c, h - c * 2f);
        Fill.crect(x + w - c, y + c, c, h - c * 2f);
        Fill.tri(x, y + c, x + c, y + c, x + c, y);
        Fill.tri(x + w - c, y, x + w - c, y + c, x + w, y + c);
        Fill.tri(x, y + h - c, x + c, y + h, x + c, y + h - c);
        Fill.tri(x + w - c, y + h, x + w, y + h - c, x + w - c, y + h - c);
    }

    /** A page tab (the wiki's, the production panel's): plain text, gold with a gold underline while chosen. */
    public static TextButton.TextButtonStyle tabStyle(){
        return new TextButton.TextButtonStyle(){{
            font = Fonts.def;
            fontColor = muted;
            overFontColor = Color.white;
            checkedFontColor = accent;
            up = underline(Color.clear);
            over = underline(frameHover);
            checked = underline(accent);
            down = checked;
        }};
    }

    /** No fill, a 3-pixel line along the bottom, room for a tab's label. */
    static Drawable underline(Color line){
        BaseDrawable d = new BaseDrawable(){
            @Override
            public void draw(float x, float y, float width, float height){
                float a = Draw.getColor().a;
                Draw.color(line.r, line.g, line.b, line.a * a);
                Fill.crect(x, y, width, Scl.scl(3f));
                Draw.color(1f, 1f, 1f, a);
            }
        };
        d.setLeftWidth(Scl.scl(14f));
        d.setRightWidth(Scl.scl(14f));
        d.setTopHeight(Scl.scl(6f));
        d.setBottomHeight(Scl.scl(9f));
        return d;
    }

    /** A fill with a line along one side: 0 bottom, 1 right, 2 left, 3 top. */
    public static Drawable edge(Color fill, Color line, float stroke, int side){
        return new BaseDrawable(){
            @Override
            public void draw(float x, float y, float width, float height){
                float a = Draw.getColor().a, s = Scl.scl(stroke);
                Draw.color(fill.r, fill.g, fill.b, fill.a * a);
                Fill.crect(x, y, width, height);
                Draw.color(line.r, line.g, line.b, line.a * a);
                if(side == 0) Fill.crect(x, y, width, s);
                else if(side == 1) Fill.crect(x + width - s, y, s, height);
                else if(side == 2) Fill.crect(x, y, s, height);
                else Fill.crect(x, y + height - s, width, s);
                Draw.color(1f, 1f, 1f, a);
            }
        };
    }

    /** A square icon button with cut corners: back, forward, close. */
    public static ImageButton.ImageButtonStyle iconButton(){
        return new ImageButton.ImageButtonStyle(){{
            up = chamfer(panel, panel, 6f);
            over = chamfer(raised, raised, 6f);
            down = over;
            disabled = chamfer(well, well, 6f);
            imageUpColor = muted;
            imageOverColor = Color.white;
            imageDisabledColor = frameLit;
        }};
    }

    /** The gold button that jumps between the wiki and the production panel. */
    public static TextButton.TextButtonStyle crossLink(){
        return new TextButton.TextButtonStyle(){{
            font = Fonts.def;
            fontColor = accent;
            disabledFontColor = dim;
            up = chamfer(goldWell, goldWell, 6f);
            over = chamfer(glassLit, glassLit, 6f);
            down = over;
            disabled = chamfer(well, well, 6f);
        }};
    }

    /** Text only, like a link: grey, white under the pointer, gold while chosen. */
    public static TextButton.TextButtonStyle plainLink(){
        return new TextButton.TextButtonStyle(){{
            font = Fonts.def;
            fontColor = muted;
            overFontColor = Color.white;
            checkedFontColor = accent;
        }};
    }

    /** A row of the wiki's sidebar: no fill, a dark one under the pointer, gold-tinted while it is the page shown. */
    public static Button.ButtonStyle sideRow(){
        return new Button.ButtonStyle(){{
            over = solid(panel);
            checked = solid(rowSelected);
            down = over;
        }};
    }

    /** A framed dark tile, as the wiki's recipe inputs and outputs are drawn; also its links and buttons. */
    public static TextButton.TextButtonStyle tileStyle(){
        return new TextButton.TextButtonStyle(){{
            font = Fonts.def;
            fontColor = Color.white;
            up = box(well, chipFrame, 2f, 4f);
            over = box(raised, frameLit, 2f, 4f);
            down = over;
        }};
    }

    /** A flat toggle-looking button for small controls (Rates, Steps, recipe chips). */
    public static TextButton.TextButtonStyle chipStyle(){
        return new TextButton.TextButtonStyle(){{
            font = Fonts.def;
            fontColor = subtle;
            checkedFontColor = accent;
            up = box(Color.clear, frameDim, 2f, 4f);
            over = box(raised, frameHover, 2f, 4f);
            checked = box(goldWell, accent, 2f, 4f);
            down = checked;
        }};
    }
}
