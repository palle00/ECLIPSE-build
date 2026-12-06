package eclipse.ui;

import arc.*;
import arc.files.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.scene.ui.layout.*;
import arc.util.*;
import eclipse.*;
import mindustry.*;
import mindustry.graphics.*;
import mindustry.mod.Mods.*;

import static eclipse.ui.EclipseStyles.*;
import static mindustry.Vars.*;

/**
 * The startup loading screen in ECLIPSE's look, from the moment ECLIPSE itself is loaded (the first moments, before
 * mods load, stay the game's own): the logo, a thin gold progress bar under it, and the eclipse forming as loading
 * goes on. The eclipse is the baked animation from the source .blend: a static backdrop (stars, corona, prominences,
 * sun), eight frames of the boiling Sun surface drawn over the backdrop's disc, and eight frames of the Moon going
 * from a lit crescent to a black silhouette. The menu's intro then goes on from the ring: the corona, the menu
 * fading in.
 * <p>
 * It takes the place of the game's load renderer (a private field of the launcher); off with the ECLIPSE menu
 * backdrop, and back to the game's own screen if anything fails.
 */
public class EclipseLoading extends LoadRenderer{
    /** Set once this screen has drawn: the menu's intro goes on from where it ended. */
    static boolean drawn;

    /** The Moon's screen path in the 1920x1080 render, normalized and measured from the bottom. */
    static final float moonStartX = 0.1773f, moonStartY = 0.2608f;
    static final float moonEndX = 0.7659f, moonEndY = 0.6551f;
    static final float moonStartR = 183.7f, moonEndR = 192.6f;
    /** The Moon's disc radius in its baked sprite: it was cropped to 2.4 radii and scaled to 480 px. */
    static final float moonSpriteR = 1f / 2.4f;
    /** The Sun overlay's crop: 640 px of the 2560-wide render, centred on the Sun. */
    static final float sunCrop = 640f / 2560f;
    static final float sunX = 0.7659f, sunY = 0.6551f;
    /** Baked phases of the Sun surface and of the Moon's shading. */
    static final int phases = 8;

    @Nullable TextureRegion logo, glow, backdrop;
    final TextureRegion[] sun = new TextureRegion[phases], moons = new TextureRegion[phases];
    /** Frames spent looking for the mod's files: ECLIPSE joins the game's mod list a little after this screen starts. */
    int loadTries;
    boolean loaded, failed;
    float progress;

    /** Swaps the game's loading screen for this one. Call from the mod's constructor (during loading, off the render thread). */
    public static void install(){
        if(headless) return;
        Core.app.post(() -> {
            try{
                if(!EclipseSettings.menuBackdrop.on()) return;
                ApplicationListener launcher = Core.app.getListeners().find(l -> l instanceof ClientLauncher);
                if(launcher == null) return;
                LoadRenderer old = Reflect.get(ClientLauncher.class, launcher, "loader");
                if(old == null) return; //loading is already done
                Reflect.set(ClientLauncher.class, launcher, "loader", new EclipseLoading());
                old.dispose();
            }catch(Throwable e){
                Log.err("[ECLIPSE] loading screen: keeping the game's", e);
            }
        });
    }

    static @Nullable TextureRegion region(Fi file){
        if(!file.exists()) return null;
        Texture t = new Texture(file);
        t.setFilter(Texture.TextureFilter.linear);
        return new TextureRegion(t);
    }

    @Override
    public void draw(){
        if(failed){
            super.draw();
            return;
        }
        try{
            float w = Core.graphics.getWidth(), h = Core.graphics.getHeight(), px = Scl.scl(1f);
            progress += (Core.assets.getProgress() - progress) * 0.12f;
            if(!loaded && loadTries++ < 1200){
                LoadedMod mod = EclipseMod.loaded();
                if(mod != null){
                    loaded = load(mod);
                    loadTries = 1200;
                    if(!loaded) throw new ArcRuntimeException("missing loading eclipse assets");
                }
            }
            Core.graphics.clear(background);
            Draw.proj(0f, 0f, w, h);
            if(loaded){
                drawEclipse(w, h);
                drawn = true;
            }
            float aspect = logo == null ? 0.194f : (float)logo.height / logo.width;
            float[] at = MenuBackdrop.logoPlace(w, h, aspect);
            float lw = at[2], lh = lw * aspect, left = at[0] - lw / 2f, below = at[1] - lh / 2f;
            if(logo != null) MenuBackdrop.drawLogo(logo, glow, at[0], at[1], lw, lh, 1f);
            float barY = below - 52f * px, barH = 4f * px;
            Draw.color(steel);
            Fill.crect(left, barY, lw, barH);
            Draw.color(accent);
            Fill.crect(left, barY, lw * Math.min(progress, 1f), barH);
            Draw.reset();
            Draw.flush();
        }catch(Throwable e){
            failed = true;
            Log.err("[ECLIPSE] loading screen failed, back to the game's", e);
        }
    }

    /** Loads the baked layers: the static backdrop, eight Sun phases and eight Moon phases. */
    boolean load(LoadedMod mod){
        Fi loading = mod.root.child("sprites").child("loading");
        logo = region(mod.root.child("sprites").child("logo.png"));
        glow = region(mod.root.child("sprites").child("logo-glow.png"));
        backdrop = region(loading.child("eclipse-bg.png"));
        if(backdrop == null) return false;
        for(int i = 0; i < phases; i++){
            TextureRegion s = region(loading.child("sun").child(i + ".png"));
            TextureRegion m = region(loading.child("moon").child(i + ".png"));
            if(s == null || m == null) return false;
            sun[i] = s;
            moons[i] = m;
        }
        return true;
    }

    /** Draws the baked backdrop, the boiling Sun and the Moon moving over it, all driven by load progress. */
    void drawEclipse(float w, float h){
        float scale = Math.max(w / backdrop.width, h / backdrop.height);
        float dw = backdrop.width * scale, dh = backdrop.height * scale;
        float dx = (w - dw) / 2f, dy = (h - dh) / 2f;
        //on a portrait window the Sun would be cropped off: keep it at the screen centre
        if(w < h) dx = w / 2f - sunX * dw;
        Draw.color(Color.white);
        Draw.rect(backdrop, dx + dw / 2f, dy + dh / 2f, dw, dh);

        //the Sun phases carry the corona too and are drawn over the backdrop's identical pixels,
        //so the crossfade replaces the surface instead of adding a second, brighter one on top
        float sp = Mathf.clamp(progress) * (phases - 1);
        int si = Math.min((int)sp, phases - 2);
        float sf = sp - si;
        float sw = dw * sunCrop;
        float scx = dx + sunX * dw, scy = dy + sunY * dh;
        Draw.color(1f, 1f, 1f, 1f);
        Draw.rect(sun[si], scx, scy, sw, sw);
        Draw.color(1f, 1f, 1f, sf);
        Draw.rect(sun[si + 1], scx, scy, sw, sw);

        //the Moon sprites are opaque: the next phase fades in over the current one, so the disc never goes see-through
        float t = Mathf.clamp(progress);
        float mp = t * (phases - 1);
        int mi = Math.min((int)mp, phases - 2);
        float mf = mp - mi;
        float r = Mathf.lerp(moonStartR, moonEndR, t) / 1080f * dh;
        float size = r / moonSpriteR;
        float mx = dx + Mathf.lerp(moonStartX, moonEndX, t) * dw;
        float my = dy + Mathf.lerp(moonStartY, moonEndY, t) * dh;
        Draw.color(Color.white);
        Draw.rect(moons[mi], mx, my, size, size);
        Draw.color(1f, 1f, 1f, mf);
        Draw.rect(moons[mi + 1], mx, my, size, size);
        Draw.reset();
    }

    @Override
    public void dispose(){
        super.dispose();
        if(logo != null) logo.texture.dispose();
        if(glow != null) glow.texture.dispose();
        if(backdrop != null) backdrop.texture.dispose();
        for(TextureRegion r : sun) if(r != null) r.texture.dispose();
        for(TextureRegion r : moons) if(r != null) r.texture.dispose();
    }
}
