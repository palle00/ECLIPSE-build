package eclipse.setup;

import arc.*;
import arc.files.*;
import arc.struct.*;
import arc.util.*;
import arc.util.io.*;
import eclipse.*;
import java.io.*;
import java.util.*;
import mindustry.ctype.*;
import mindustry.mod.Mods.*;

import static mindustry.Vars.*;

/**
 * Player-made translations of ECLIPSE: assets/Languages/bundle_&lt;code&gt;.properties. The texts in the code are English;
 * a translation replaces every one it has a line for, with the bundle's keys for the interface,
 * "block.eclipse-x.name" and ".description" for content, "wiki.eclipse-x" for wiki pages and
 * "wiki.eclipse-x.counter" for how to beat an enemy. Lines it doesn't have stay English.
 * <p>
 * The ECLIPSE language setting picks one; left empty, the game's own language is used when there is a translation
 * for it. Like the game's language, a change takes effect the next time the game starts: content gets its names
 * while loading.
 */
public class Languages{
    public static final String setting = "eclipse-language";
    /** The translation in use, by key; empty while ECLIPSE is in English. */
    static final ObjectMap<String, String> texts = new ObjectMap<>();
    /** The language in use since startup ("en" for the code's English). */
    public static String active = "en";

    /** Language codes with a translation in the mod, sorted ("ru", "pt_BR"...). */
    public static Seq<String> available(){
        Seq<String> out = new Seq<>();
        LoadedMod mod = EclipseMod.loaded();
        if(mod == null) return out;
        for(Fi f : mod.root.child("Languages").list()){
            String n = f.name();
            if(n.startsWith("bundle_") && n.endsWith(".properties")) out.add(n.substring(7, n.length() - 11));
        }
        return out.sort();
    }

    /** What the setting says: a language code, or "" to follow the game. */
    public static String chosen(){
        return Core.settings == null ? "" : Core.settings.getString(setting, "");
    }

    /** The language a choice leads to: that translation, or for "" the one matching the game's language; "en" otherwise. */
    public static String resolve(String choice){
        Seq<String> have = available();
        if(!choice.isEmpty()) return have.contains(choice) ? choice : "en";
        Locale game = Core.bundle.getLocale();
        String full = game.getLanguage() + (game.getCountry().isEmpty() ? "" : "_" + game.getCountry());
        if(have.contains(full)) return full;
        return have.contains(game.getLanguage()) ? game.getLanguage() : "en";
    }

    /** A language's name in that language ("Русский"); "English" for the code's own. */
    public static String displayName(String code){
        if(code.equals("en")) return "English";
        String[] parts = code.split("_");
        Locale l = parts.length > 1 ? new Locale(parts[0], parts[1]) : new Locale(parts[0]);
        String name = l.getDisplayName(l);
        return name.isEmpty() ? code : Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }

    /**
     * Reads the translation and puts its lines over ECLIPSE's English bundle. Call at the start of loadContent: the game
     * has merged the mod's bundle by then, and content made afterwards takes its texts from it.
     */
    public static void load(){
        texts.clear();
        active = "en";
        if(headless) return;
        String lang = resolve(chosen());
        if(lang.equals("en")) return;
        try(Reader reader = EclipseMod.loaded().root.child("Languages").child("bundle_" + lang + ".properties").reader("UTF-8")){
            PropertiesUtils.load(texts, reader);
        }catch(Throwable e){
            Log.err("[ECLIPSE] translation " + lang + " could not be read, staying in English", e);
            texts.clear();
            return;
        }
        active = lang;
        Core.bundle.getProperties().putAll(texts);
        Log.info("[ECLIPSE] language: @ (@ lines)", lang, texts.size);
    }

    /** Gives ECLIPSE's content the translation's names and descriptions. Call once every piece of content exists. */
    public static void applyContent(){
        if(texts.isEmpty()) return;
        for(Seq<Content> list : content.getContentMap()){
            for(Content c : list){
                if(!(c instanceof UnlockableContent u) || !EclipseMod.owns(u)) continue;
                String key = u.getContentType().name() + "." + u.name;
                String name = texts.get(key + ".name"), description = texts.get(key + ".description");
                if(name != null) u.localizedName = name;
                if(description != null) u.description = description;
            }
        }
    }

    /** The translation's version of a guide (Languages/guides_&lt;code&gt;/01-start.md), or null to keep the English one. */
    public static @Nullable Fi guide(String file){
        LoadedMod mod = EclipseMod.loaded();
        if(active.equals("en") || mod == null) return null;
        Fi f = mod.root.child("Languages").child("guides_" + active).child(file);
        return f.exists() ? f : null;
    }

    /** The translation's line for a key, or null to keep the English text. */
    public static @Nullable String get(String key){
        return texts.get(key);
    }

    /** The font the translation asks for (its "eclipse.font" line: a font id from the Font setting), or null. */
    public static @Nullable String font(){
        return texts.get("eclipse.font");
    }

    /** Every letter beyond plain ASCII that the translation uses ("" in English): what a font needs to write it. */
    public static String letters(){
        IntSet seen = new IntSet();
        StringBuilder out = new StringBuilder();
        for(String line : texts.values()){
            for(int i = 0; i < line.length(); i++){
                char c = line.charAt(i);
                if(c > 127 && Character.isLetter(c) && seen.add(c)) out.append(c);
            }
        }
        return out.toString();
    }
}
