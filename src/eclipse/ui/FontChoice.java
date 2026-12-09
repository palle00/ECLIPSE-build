package eclipse.ui;

import arc.*;
import arc.files.*;
import arc.freetype.*;
import arc.graphics.g2d.*;
import arc.struct.*;
import arc.util.*;
import eclipse.*;
import eclipse.setup.*;
import mindustry.mod.Mods.*;

/**
 * The Font setting: the game's own font, its monospace font, or a font shipped in the mod's fonts folder (each with its
 * licence). The pick applies at the next start, laid over all text by {@link EclipseFonts#layOver}. A translation can
 * name its own font, used when the setting is Default or the pick can't write the language ({@link #forLanguage}).
 */
public class FontChoice{
    /** The setting: "" is the game's own font, anything else the id of a {@link Choice}. */
    public static final String setting = "eclipse-font";
    /** The setting's pick the game started with: what a new pick is compared with to say a restart is needed. */
    static String started = "";
    static float widthFactor;
    static final ObjectMap<String, Font> previews = new ObjectMap<>();
    /** Font files opened so far, by path; null for one the game's FreeType can't read. */
    static final ObjectMap<String, FreeTypeFontGenerator> opened = new ObjectMap<>();

    /** A font the player can pick: its setting id and its file (null: the game's own font). */
    public record Choice(String id, @Nullable Fi file){
        public String name(){
            String key = "eclipse-font." + (id.isEmpty() ? "default" : id);
            return Core.bundle.has(key) ? Core.bundle.get(key) : Strings.capitalize(id.replace('-', ' '));
        }
    }

    /** Every font there is, unread: the game's own, its monospace font, and each font file in the mod's fonts folder. */
    static Seq<Choice> all(){
        Seq<Choice> out = Seq.with(new Choice("", null), new Choice("monospace", Core.files.internal("fonts/monospace.woff")));
        LoadedMod mod = EclipseMod.loaded();
        if(mod != null && mod.root.child("fonts").isDirectory()){
            for(Fi f : mod.root.child("fonts").list()){
                String ext = f.extension().toLowerCase();
                if(ext.equals("otf") || ext.equals("ttf") || ext.equals("woff")) out.add(new Choice(f.nameWithoutExtension().toLowerCase(), f));
            }
        }
        return out;
    }

    /**
     * The fonts the picker lists: those the game can read. Its FreeType has no CFF outlines, so most .otf files are
     * left out (logged once). Opens every font file, so it is only called when the picker opens.
     */
    public static Seq<Choice> choices(){
        return all().select(c -> c.file == null || open(c.file) != null);
    }

    /** The font the setting names (the one the next start uses), or the game's own if it names none that exists. */
    public static Choice picked(){
        String id = Core.settings.getString(setting, "");
        Seq<Choice> all = all();
        Choice c = all.find(x -> x.id.equals(id));
        return c == null ? all.first() : c;
    }

    public static String activeId(){
        return started;
    }

    /**
     * How much wider the font in use sets text than the game's own (1 if it is the game's own or narrower). Widths made
     * for a number of letters (a page's line length) multiply by it, so a wide font such as a monospace one keeps them.
     */
    public static float widthFactor(){
        if(widthFactor == 0f){
            widthFactor = 1f;
            if(EclipseFonts.over() != null){
                String sample = "The quick brown fox jumps over the lazy dog 0123456789";
                GlyphLayout layout = new GlyphLayout();
                layout.setText(mindustry.ui.Fonts.def, sample);
                float used = layout.width;
                layout.setText(preview(all().first()), sample);
                if(layout.width > 0f) widthFactor = Math.max(1f, used / layout.width);
            }
        }
        return widthFactor;
    }

    /** Lays the font for the picked font and language over all text; call once, early in client load. */
    public static void apply(){
        Choice pick = picked();
        started = pick.id;
        Choice c = forLanguage(pick);
        FreeTypeFontGenerator font = c.file == null ? null : open(c.file);
        if(font != null) EclipseFonts.layOver(font);
    }

    /**
     * The font to use with the translation in use: the translation's own (its "eclipse.font" line) when the setting is
     * Default, or when {@code pick} lacks letters the translation uses, so no text mixes two fonts. A translation that
     * names no font of its own gets the game's font then, which has every script.
     */
    static Choice forLanguage(Choice pick){
        String letters = Languages.letters();
        if(letters.isEmpty()) return pick;
        String id = Languages.font();
        Choice own = id == null ? null : all().find(x -> x.id.equals(id.equals("default") ? "" : id));
        if(pick.id.isEmpty() && own != null) return own;
        if(pick.file == null || writes(pick, letters)) return pick;
        Log.info("[ECLIPSE] font @ lacks letters of @: using @", pick.id, Languages.active, own == null ? "the game's own" : own.id);
        return own == null ? all().first() : own;
    }

    /** Whether {@code c}'s font file has every one of {@code letters}. */
    static boolean writes(Choice c, String letters){
        FreeTypeFontGenerator g = open(c.file);
        if(g == null) return false;
        try{
            java.lang.reflect.Field f = FreeTypeFontGenerator.class.getDeclaredField("face");
            f.setAccessible(true);
            FreeType.Face face = (FreeType.Face)f.get(g);
            for(int i = 0; i < letters.length(); i++) if(face.getCharIndex(letters.charAt(i)) == 0) return false;
            return true;
        }catch(ReflectiveOperationException e){
            Log.warn("[ECLIPSE] can't check a font's letters (a game update renamed FreeTypeFontGenerator.face): keeping @", c.id);
            return true;
        }
    }

    /** {@code c}'s own font at the UI font's size, without anything laid over it: for showing what the choice looks like. */
    public static Font preview(Choice c){
        Font font = previews.get(c.id);
        if(font == null){
            FreeTypeFontGenerator from = c.file == null ? EclipseFonts.main() : open(c.file);
            font = from == null ? EclipseFonts.get(EclipseFonts.Kind.plain, 1f) : EclipseFonts.generate(from, EclipseFonts.Kind.plain, EclipseFonts.size(1f));
            previews.put(c.id, font);
        }
        return font;
    }

    /** The font file opened for baking, or null if the game's FreeType can't read it. */
    static @Nullable FreeTypeFontGenerator open(Fi file){
        String key = file.path();
        if(!opened.containsKey(key)){
            FreeTypeFontGenerator g = null;
            try{
                g = new FreeTypeFontGenerator(file);
            }catch(Throwable t){
                Log.warn("[ECLIPSE] font @ left out: the game can't read it (@)", file.name(), t.getMessage());
            }
            opened.put(key, g);
        }
        return opened.get(key);
    }
}
