package eclipse.ui;

import arc.*;
import arc.files.*;
import arc.struct.*;
import arc.util.*;
import eclipse.*;
import eclipse.defs.*;
import eclipse.setup.*;
import mindustry.ctype.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.environment.*;

import static mindustry.Vars.*;

/**
 * The wiki's texts. Guides are files in the mod's wiki folder (assets/wiki/guides/NN-id.md, NN its place in the menu);
 * every entry's text comes from its definition file (BlockDefinition.wiki, ContentFamily.text, UnitLine.unit).
 * A guide may start with a header between two "---" lines, one "key: value" per line: title, icon (a content name, or a
 * UI icon such as play) and related (content names, comma-separated).
 */
public class WikiTexts{
    /** A page file: its header and its text. */
    public static class Page{
        public final ObjectMap<String, String> header = new ObjectMap<>();
        public final String text;

        Page(Fi file){
            String s = file.readString("UTF-8").replace("\r", "");
            int end = s.startsWith("---\n") ? s.indexOf("\n---\n", 3) : -1;
            if(end >= 0){
                for(String line : s.substring(4, Math.max(4, end)).split("\n")){ //an empty header ("---" twice) ends at 3
                    int colon = line.indexOf(':');
                    if(colon > 0) header.put(line.substring(0, colon).trim(), line.substring(colon + 1).trim());
                }
                s = s.substring(end + 5);
            }
            text = s.trim();
        }
    }

    /** A guide. Its id is the file name without the order number: "start" for 01-start.md. */
    public static class Guide extends Page{
        public final String id, title;
        public final @Nullable String icon;
        /** Content names listed under the last chapter. */
        public final Seq<String> related = new Seq<>();

        Guide(Fi file){
            super(file);
            id = file.nameWithoutExtension().replaceFirst("^\\d+-", "");
            title = header.get("title", id);
            icon = header.get("icon");
            String names = header.get("related", "");
            if(!names.isEmpty()) related.addAll(names.split(",\\s*"));
        }
    }

    /** The wiki folder. The mod's own unless set (the tests point it at assets/wiki). */
    public static @Nullable Fi root;
    static @Nullable Seq<Guide> guides;

    /** The guides, in menu order. */
    public static Seq<Guide> guides(){
        if(guides == null){
            guides = new Seq<>();
            Seq<Fi> files = Seq.with(dir().child("guides").list()).select(f -> f.extEquals("md"));
            for(Fi f : files.sort(Structs.comparing(Fi::name))){
                Fi translated = Languages.guide(f.name());
                guides.add(new Guide(translated != null ? translated : f));
            }
        }
        return guides;
    }

    public static @Nullable Guide guide(String id){
        return guides().find(g -> g.id.equals(id));
    }

    /**
     * The facts the mineral registry knows about an item, for the top of its page: for a mineral, the ores that drop it,
     * its metal and what crushing gives; for a metal, the minerals it is mined as. Null for anything else.
     */
    public static @Nullable String mineralFacts(UnlockableContent c){
        if(!(c instanceof Item item)) return null;
        if(Minerals.isMineral(item)){
            Seq<String> ores = new Seq<>();
            for(Block b : content.blocks()) if((b instanceof Floor || b instanceof StaticWall) && b.itemDrop == item) ores.add(b.localizedName);
            if(ores.isEmpty() && Minerals.isMined(Minerals.metalOf(item))) return Core.bundle.format("eclipse-wiki.mineral.vanilla-ores", Minerals.metalOf(item).localizedName);
            String from = ores.isEmpty() ? "-" : ores.toString(", ");
            Item metal = Minerals.metalOf(item);
            int yield = Minerals.basicYield(item);
            return yield > 0 ? Core.bundle.format("eclipse-wiki.mineral.crushed", from, metal.localizedName, yield)
                : Core.bundle.format("eclipse-wiki.mineral.chemistry", from, metal.localizedName);
        }
        Seq<Item> minerals = Minerals.minerals().select(m -> Minerals.metalOf(m) == item);
        if(minerals.isEmpty() || Minerals.isMined(item)) return null; //mined as the metal with "Vanilla ores drop metal"
        boolean crushable = minerals.contains(m -> Minerals.basicYield(m) > 0);
        return Core.bundle.format(crushable ? "eclipse-wiki.mineral.metal" : "eclipse-wiki.mineral.metal-chemistry", minerals.map(m -> m.localizedName).toString(", "), item.localizedName);
    }

    /** An entry's text, or null if it has none. */
    public static @Nullable String text(UnlockableContent c){
        String translated = Languages.get("wiki." + Definitions.wikiOwner(c).name);
        return translated != null ? translated : Definitions.wiki(c);
    }

    /** How to beat an enemy unit, from its unit line; null if it doesn't say. */
    public static @Nullable String counter(UnlockableContent c){
        String translated = Languages.get("wiki." + c.name + ".counter");
        return translated != null ? translated : Definitions.counter(c);
    }

    /** Whether c has a text of its own (a module tier shares its family's). */
    public static boolean hasOwnText(UnlockableContent c){
        return Definitions.hasOwnWiki(c);
    }

    static Fi dir(){
        if(root == null) root = EclipseMod.loaded().root.child("wiki");
        return root;
    }
}
