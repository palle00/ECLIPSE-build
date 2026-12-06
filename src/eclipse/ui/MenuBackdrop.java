package eclipse.ui;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.input.*;
import arc.math.*;
import arc.scene.*;
import arc.scene.event.*;
import arc.scene.ui.layout.*;
import arc.util.*;
import mindustry.core.*;
import mindustry.ui.*;

import static eclipse.ui.EclipseStyles.*;
import static mindustry.Vars.*;

/**
 * ECLIPSE main menu backdrop (setting "eclipse-menu", on by default): a dark industrial grid with light pulses running
 * along its lines like items on conveyors, a solar eclipse right of centre (a corona fading from gold through amber to
 * a hint of cyan, two dashed rings turning opposite ways, the black disk and its gold rim), drifting embers, scanlines
 * and a vignette. The ECLIPSE logo sits top left (centred on a phone held upright), drawn above the menu; vanilla's
 * background and logo are hidden and, on desktop, its buttons are replaced by {@link EclipseMenu}.
 * <p>
 * The first menu of a launch opens with the intro (setting "eclipse-menu-intro"): the moon crosses the sun, a
 * diamond-ring flash, the corona blooms, then the menu fades in. Any key or click skips it.
 */
public class MenuBackdrop extends Element{
    public static final String setting = "eclipse-menu", introSetting = "eclipse-menu-intro";

    static final int pulseCount = 14, emberCount = 55;

    /** Layout grid for the logo (16:9, scaled to cover the screen), as the menu column lines up with it. */
    static final int cols = 64, rows = 36;
    /** Logo centre and width in that grid. */
    static final float logoX = 15f, logoY = 30.2f, logoW = 22f;

    /** The intro's length in ticks, and when the menu starts fading in (2.6 s and 1.85 s). */
    static final float introLength = 156f, uiFrom = 111f;
    /** Ticks into the intro, or -1 while it isn't playing. */
    static float intro = -1f;
    static boolean introStarted, fromLoading;

    TextureRegion logo;
    /** What vanilla's hidden logo showed under it: the game and its version. */
    final String versionLine = Core.bundle.format("eclipse-menu.version-line", Version.combined());
    /** The eclipse C's corona, pulsing slowly over the logo. */
    TextureRegion logoGlow;
    /** A light pulse on the grid: along a row or a column, where it starts (0-1), its grid line, its speed per tick. */
    static class Pulse{
        boolean horizontal;
        float start, lane, speed;
    }

    /** A drifting ember: where it starts (0-1), its radius, its drift per tick across and up, and its opacity. */
    static class Ember{
        float x, y, radius, driftX, driftY, alpha;
    }

    final Pulse[] pulses = new Pulse[pulseCount];
    final Ember[] embers = new Ember[emberCount];

    /** Puts the backdrop into the main menu; while it is on, vanilla's background and logo are hidden. Call on ClientLoadEvent. */
    public static void install(){
        if(ui.menuGroup == null || ui.menuGroup.getChildren().isEmpty() || !(ui.menuGroup.getChildren().first() instanceof Group menu) || menu.getChildren().isEmpty()){
            Log.warn("[ECLIPSE] menu backdrop: main menu not found");
            return;
        }
        Element vanilla = menu.getChildren().first();
        vanilla.visible(() -> !EclipseSettings.menuBackdrop.on());
        //vanilla's logo and version line: the last plain drawing element of the menu (Group.fill(DrawRect))
        for(int i = menu.getChildren().size - 1; i > 0; i--){
            Element e = menu.getChildren().get(i);
            if(!(e instanceof Group) && e.getClass().getName().startsWith("arc.scene.Group$")){
                e.visible(() -> !EclipseSettings.menuBackdrop.on());
                break;
            }
        }
        MenuBackdrop backdrop = new MenuBackdrop();
        backdrop.visible(() -> EclipseSettings.menuBackdrop.on());
        //right after the vanilla background: the buttons stay on top
        menu.addChildAt(1, backdrop);
        //ECLIPSE's own buttons and the logo on top (desktop)
        EclipseMenu.install(menu, backdrop);
        Log.info("[ECLIPSE] menu backdrop installed");
    }

    /** How visible the menu over the backdrop is: 0 during the intro, fading in at its end, else 1. */
    public static float uiAlpha(){
        return intro < 0f ? 1f : Mathf.clamp((intro - uiFrom) / 30f);
    }

    /** The logo stays in place after the loading screen (it showed there); otherwise it fades in with the menu. */
    public static float logoAlpha(){
        return fromLoading ? 1f : uiAlpha();
    }

    public static boolean introPlaying(){
        return intro >= 0f;
    }

    MenuBackdrop(){
        touchable = Touchable.disabled;
        logo = Core.atlas.find("eclipse-logo");
        logoGlow = Core.atlas.find("eclipse-logo-glow");
        Rand r = new Rand(7);
        for(int i = 0; i < pulseCount; i++){
            Pulse p = pulses[i] = new Pulse();
            p.horizontal = i % 2 == 0;
            p.start = r.random(1f);
            p.lane = 1 + (int)r.random(11f);
            p.speed = r.random(0.0008f, 0.0023f) * (r.chance(0.5) ? 1f : -1f);
        }
        for(int i = 0; i < emberCount; i++){
            Ember e = embers[i] = new Ember();
            e.x = r.random(1f);
            e.y = r.random(1f);
            e.radius = r.random(0.5f, 2.3f);
            e.driftX = r.range(0.175f);
            e.driftY = r.random(0.1f, 0.55f);
            e.alpha = r.random(0.2f, 0.9f);
        }
    }

    @Override
    public void act(float delta){
        super.act(delta);
        setBounds(0f, 0f, Core.graphics.getWidth(), Core.graphics.getHeight());
        //the first menu of a launch: the intro, unless turned off (or the backdrop is)
        if(!introStarted){
            introStarted = true;
            if(EclipseSettings.menuBackdrop.on() && EclipseSettings.menuIntro.on() && state.isMenu()){
                //after the ECLIPSE loading screen the ring has formed: go on from there
                fromLoading = EclipseLoading.drawn;
                intro = fromLoading ? 78f : 0f;
            }
        }
        if(intro >= 0f){
            intro += Time.delta;
            //any key or click skips it (not in the first frames: the click or key that got here)
            if(intro >= introLength || (intro > 6f && (Core.input.justTouched() || Core.input.keyTap(KeyCode.anyKey)))) intro = -1f;
        }
    }

    /** Screen x of the left edge of the logo. */
    float logoLeftScreen(){
        if(logo == null || !logo.found() || width <= 0f) return Core.graphics.getWidth() * 0.06f;
        float[] at = logoPlace(width, height, logoAspect());
        return x + at[0] - at[2] / 2f;
    }

    /** Screen y of the bottom of the logo and its version line (for the menu column under it). */
    float logoBottomScreen(){
        if(logo == null || !logo.found() || width <= 0f) return Core.graphics.getHeight() * 0.7f;
        float[] at = logoPlace(width, height, logoAspect());
        return y + at[1] - at[2] * logoAspect() / 2f - Scl.scl(30f);
    }

    float logoAspect(){
        return (float)logo.height / logo.width;
    }

    @Override
    public void draw(){
        float w = width, h = height, t = Time.globalTime;

        Draw.color(background);
        Fill.crect(x, y, w, h);
        drawGrid(w, h, t);
        drawEclipse(w, h, t);
        drawEmbers(w, h, t);
        atmosphere(x, y, w, h);
        //phones keep the game's own menu buttons (EclipseMenu is desktop only), so the logo is drawn here, above them
        if(mobile) drawLogo(logoAlpha());
        Draw.reset();
    }

    /** The factory floor grid, and light pulses running along its lines like items on conveyors, a fading trail behind each. */
    void drawGrid(float w, float h, float t){
        float cell = Scl.scl(80f);
        gridLines(x, y, w, h);
        float seg = Scl.scl(11f), thick = Scl.scl(2f), head = Scl.scl(6f);
        for(int i = 0; i < pulseCount; i++){
            Pulse pulse = pulses[i];
            boolean horizontal = pulse.horizontal;
            float speed = pulse.speed, pos = ((pulse.start + speed * t) % 1f + 1f) % 1f;
            float lane = pulse.lane * cell, dir = Math.signum(speed);
            Color c = i % 3 == 0 ? eclipseCyan : accent;
            //on a grid line: horizontal ones on the lines counted down from the top, vertical ones from the left
            float px = horizontal ? x + pos * w : x + (lane % w), py = horizontal ? y + h - (lane % h) : y + h - pos * h;
            //the trail points back the way the pulse came: left of a pulse moving right, above one moving down
            float bx = horizontal ? -dir : 0f, by = horizontal ? 0f : dir;
            for(int s = 0; s < 6; s++){
                Draw.color(c, 0.55f * (1f - s / 6f));
                float cx = px + bx * (s + 0.5f) * seg, cy = py + by * (s + 0.5f) * seg;
                if(horizontal){
                    Fill.crect(cx - seg / 2f, cy - thick / 2f, seg, thick);
                }else{
                    Fill.crect(cx - thick / 2f, cy - seg / 2f, thick, seg);
                }
            }
            Draw.color(c, 0.9f);
            if(horizontal){
                Fill.crect(px - head / 2f, py - thick * 0.75f, head, thick * 1.5f);
            }else{
                Fill.crect(px - thick * 0.75f, py - head / 2f, thick * 1.5f, head);
            }
        }
    }

    static void gridLines(float x, float y, float w, float h){
        float cell = Scl.scl(80f);
        Draw.color(menuGrid);
        Lines.stroke(Scl.scl(1f));
        for(float gx = x; gx < x + w; gx += cell) Lines.line(gx, y, gx, y + h);
        for(float gy = y + h; gy > y; gy -= cell) Lines.line(x, gy, x + w, gy);
    }

    /** The eclipse (or, during the intro, the moon crossing the sun). */
    void drawEclipse(float w, float h, float t){
        float cx = x + EclipseArt.eclipseX(w), cy = y + EclipseArt.eclipseY(w, h), r = EclipseArt.eclipseR(w, h);
        if(intro < 0f){
            EclipseArt.drawEclipse(cx, cy, r, t, 1f, Scl.scl(1f));
        }else{
            EclipseArt.drawIntro(cx, cy, r, t, intro / 60f, Scl.scl(1f));
        }
    }

    /** Gold embers drifting up and sideways, wrapping around the screen. */
    void drawEmbers(float w, float h, float t){
        for(Ember e : embers){
            float ex = ((e.x * w + e.driftX * Scl.scl(1f) * t) % w + w) % w;
            float ey = (e.y * h + e.driftY * Scl.scl(1f) * t) % h;
            Draw.color(accent, e.alpha);
            Fill.circle(x + ex, y + ey, Scl.scl(e.radius));
        }
    }

    /** Scanlines over everything, and a vignette that darkens the edges around the eclipse. */
    static void atmosphere(float x, float y, float w, float h){
        float line = Scl.scl(2f), period = Scl.scl(4f);
        Draw.color(0f, 0f, 0f, 0.09f);
        for(float sy = y; sy < y + h; sy += period) Fill.crect(x, sy, w, line);

        float cx = x + w * 0.68f, cy = y + h * 0.55f, diag = Mathf.dst(w, h), from = diag * 0.15f, to = diag * 0.85f;
        int steps = 48;
        float step = (to - from) / steps;
        Lines.stroke(step + 1f);
        for(int i = 0; i < steps; i++){
            Draw.color(eclipseShade, 0.78f * (i + 0.5f) / steps);
            Lines.circle(cx, cy, from + step * (i + 0.5f));
        }
        //beyond the last ring (the far corners): fully shaded
        Draw.color(eclipseShade, 0.78f);
        Lines.stroke(diag);
        Lines.circle(cx, cy, to + diag / 2f);
    }

    /** The logo, its pulsing glow and the game's version under it, at an opacity (it fades in with the menu after the intro). */
    void drawLogo(float alpha){
        if(logo == null || !logo.found() || alpha <= 0.001f) return;
        float[] at = logoPlace(width, height, logoAspect());
        float lw = at[2], lh = lw * logoAspect(), cx = x + at[0], cy = y + at[1];
        drawLogo(logo, logoGlow != null && logoGlow.found() ? logoGlow : null, cx, cy, lw, lh, alpha);
        //what vanilla's hidden logo showed, the game and its version, on the logo's left edge like the buttons below
        Font font = Fonts.outline;
        float scale = font.getData().scaleX;
        font.getData().setScale(Scl.scl(1f));
        font.setColor(1f, 1f, 1f, 0.73f * alpha);
        font.draw(versionLine, cx - lw / 2f, cy - lh / 2f - Scl.scl(10f), Align.left);
        font.setColor(Color.white);
        font.getData().setScale(scale);
        Draw.reset();
    }

    /**
     * A screen's logo layout: where the 64x36 grid, scaled to cover the screen, puts it, kept on screens of another shape
     * (the grid then reaches past the edges). Returns centre x, centre y and width of a logo this tall for its width.
     */
    static float[] logoPlace(float w, float h, float aspect){
        float ts = Math.max(w / cols, h / rows), ox = (w - cols * ts) / 2f, oy = (h - rows * ts) / 2f;
        float lw = logoW * ts, cx = ox + logoX * ts, cy = oy + logoY * ts, margin = Scl.scl(16f);
        //much narrower (a phone held upright): centred across the top
        if(lw > w * 0.86f){
            lw = w * 0.86f;
            cx = w / 2f;
        }
        //a little narrower (a 4:3 tablet) or wider (an ultrawide monitor, a phone held sideways): in from the edge
        cx = Math.max(cx, lw / 2f + margin);
        cy = Math.min(cy, h - lw * aspect / 2f - margin);
        return new float[]{cx, cy, lw};
    }

    /** The logo with its shadow, a soft vertical gradient over the letters and its pulsing glow (also on the loading screen). */
    static void drawLogo(TextureRegion logo, @Nullable TextureRegion logoGlow, float cx, float cy, float lw, float lh, float alpha){
        Draw.color(0f, 0f, 0f, 0.6f * alpha);
        Draw.rect(logo, cx + Scl.scl(4f), cy - Scl.scl(4f), lw, lh);
        //in horizontal strips, each a little darker than the one above: a soft vertical gradient over the letters
        int strips = 24;
        float bottom = cy - lh / 2f;
        for(int i = 0; i < strips; i++){
            float v0 = logo.v + (logo.v2 - logo.v) * i / strips, v1 = logo.v + (logo.v2 - logo.v) * (i + 1) / strips;
            Tmp.tr1.set(logo.texture);
            Tmp.tr1.set(logo.u, v0, logo.u2, v1);
            float shade = 1f - 0.18f * (i + 0.5f) / strips;
            Draw.color(shade, shade, shade, alpha);
            float stripH = lh / strips;
            Draw.rect(Tmp.tr1, cx, bottom + lh - stripH * (i + 0.5f), lw, stripH);
        }
        if(logoGlow != null){
            Draw.blend(Blending.additive);
            Draw.color(1f, 0.72f, 0.3f, (0.3f + Mathf.absin(Time.globalTime, 40f, 0.35f)) * alpha);
            Draw.rect(logoGlow, cx, cy, lw, lh);
            Draw.blend();
        }
        Draw.color();
    }
}
