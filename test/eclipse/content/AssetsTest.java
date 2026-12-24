package eclipse.content;

import arc.*;
import arc.files.*;
import arc.graphics.g2d.*;
import arc.graphics.g2d.TextureAtlas.*;
import arc.struct.*;
import eclipse.defs.*;
import eclipse.test.*;
import mindustry.ctype.*;
import mindustry.entities.part.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.blocks.distribution.*;
import mindustry.world.blocks.environment.*;
import mindustry.world.blocks.liquid.*;
import mindustry.world.blocks.payloads.*;
import mindustry.world.blocks.production.*;
import mindustry.world.draw.*;
import org.junit.jupiter.api.*;

import javax.imageio.*;
import java.awt.image.*;
import java.io.*;

import static mindustry.Vars.*;
import static org.junit.jupiter.api.Assertions.*;

/** The sprites and texts ECLIPSE content asks for exist. */
class AssetsTest{
    /** Every sprite ECLIPSE ships, by file name without ".png": the UI sprites and the ones in the content folders. */
    static final ObjectMap<String, Fi> shipped = new ObjectMap<>();

    @BeforeAll
    static void boot(){
        TestGame.boot();
        for(Fi dir : new Fi[]{new Fi("assets/sprites"), new Fi("src/eclipse/content")}){
            dir.walk(f -> { if(f.extEquals("png")) shipped.put(f.nameWithoutExtension(), f); });
        }
    }

    static Seq<UnlockableContent> eclipseContent(){
        Seq<UnlockableContent> all = new Seq<>();
        for(Seq<Content> list : content.getContentMap()){
            for(Content c : list) if(c instanceof UnlockableContent u && u.name.startsWith("eclipse-")) all.add(u);
        }
        return all;
    }

    @Test
    void everySpriteTheContentAsksForIsShipped(){
        //load every ECLIPSE content's textures against an atlas that records each name asked for without a fallback
        ObjectSet<String> requested = new ObjectSet<>();
        Core.atlas = new TextureAtlas(){
            boolean optional;

            @Override
            public AtlasRegion find(String name){
                if(!optional && name.startsWith("eclipse-")) requested.add(name);
                AtlasRegion region = new AtlasRegion();
                region.name = name;
                return region;
            }

            @Override
            public TextureRegion find(String name, String def){
                optional = true;
                try{ return super.find(name, def); }finally{ optional = false; }
            }

            @Override
            public TextureRegion find(String name, TextureRegion def){
                optional = true;
                try{ return super.find(name, def); }finally{ optional = false; }
            }

            @Override
            public boolean has(String name){
                return false;
            }
        };

        ObjectSet<String> optional = new ObjectSet<>();
        for(UnlockableContent u : eclipseContent()){
            u.load();
            u.loadIcon();
            u.checkStats(); //runs setStats(), which the game only runs when the info panel opens
            optional.addAll(optionalSprites(u));
            //icons are looked up with a fallback, so require them explicitly
            if(u instanceof Item || u instanceof Liquid) requested.add(u.name);
        }
        Seq<String> missing = requested.toSeq().select(n -> !optional.contains(n) && !shipped.containsKey(n.substring("eclipse-".length()))).sort();
        assertTrue(missing.isEmpty(), () -> "sprites asked for but not shipped: " + missing);
    }

    @Test
    void iconLayersAreAllTheSameSize(){
        //the game puts an icon's layers on each other by their top left corners: a trimmed one sits askew in the build menu
        Core.atlas = new TextureAtlas(){
            @Override
            public AtlasRegion find(String name){
                AtlasRegion region = new AtlasRegion();
                region.name = name;
                return region;
            }

            @Override
            public boolean has(String name){
                return name.startsWith("eclipse-") && shipped.containsKey(name.substring("eclipse-".length()));
            }
        };
        Seq<String> bad = new Seq<>();
        for(Block b : content.blocks()){
            if(!b.name.startsWith("eclipse-")) continue;
            b.load();
            BufferedImage first = null;
            for(TextureRegion region : b.getGeneratedIcons()){
                Fi sprite = region instanceof AtlasRegion r && r.name.startsWith("eclipse-") ? shipped.get(r.name.substring("eclipse-".length())) : null;
                if(sprite == null) continue;
                BufferedImage layer = image(sprite);
                if(first == null) first = layer;
                else if(layer.getWidth() != first.getWidth() || layer.getHeight() != first.getHeight()) bad.add(sprite.name());
            }
        }
        assertTrue(bad.isEmpty(), () -> "icon layers smaller or bigger than their block: " + bad);
    }

    /** Sprites the game probes and does without, or generates itself (outlines, wrecks, tread frames), so they may be missing. */
    static Seq<String> optionalSprites(UnlockableContent u){
        String n = u.name;
        Seq<String> o = Seq.with(n + "-shadow", n + "-team", n + "1");
        //shallow waters are blended from the liquid and the floor under them when the game loads
        if(u instanceof ShallowLiquid) o.addAll(n, n + "2", n + "3");
        if(u instanceof StaticTree) o.add(n + "-large");
        if(u instanceof LiquidBlock) o.addAll(n + "-liquid", n + "-top", n + "-cap");
        if(u instanceof Conduit) o.add(n);
        if(u instanceof PayloadBlock) o.addAll(n + "-in", n + "-out");
        //the ECLIPSE cores draw their glow only when the sprite exists (glowRegion.found())
        if(u instanceof eclipse.content.cores.coreupgrades.EclipseCore) o.add(n + "-glow");
        if(u instanceof Turret t){
            o.addAll(n + "-base", n + "-liquid", n + "-top", n + "-outline");
            if(t.drawer instanceof DrawTurret d) for(DrawPart p : d.parts) o.addAll(partSprites(n, p));
        }
        //conveyors probe 7 shape variants; vanilla's only have 0-4
        if(u instanceof Conveyor) for(int v = 5; v < 7; v++) for(int f = 0; f < 4; f++) o.add(n + "-" + v + "-" + f);
        if(u instanceof UnitType type){
            o.addAll(n + "-base", n + "-foot", n + "-joint", n + "-joint-base", n + "-leg", n + "-outline", n + "-glow");
            for(int i = 0; i < 3; i++) o.add(n + "-wreck" + i);
            if(type.treadRects.length == 0) o.add(n + "-treads");
            for(int i = 0; i < type.treadRects.length; i++) for(int f = 0; f < 64; f++) o.add(n + "-treads" + i + "-" + f);
            for(Weapon w : type.weapons) o.addAll(w.name + "-heat", w.name + "-cell", w.name + "-outline");
            for(DrawPart p : type.parts) o.addAll(partSprites(n, p));
            //robots are flying: legs, treads and bases are never drawn
            if(n.endsWith("-drone")) o.addAll(n + "-treads", n + "-wreck0", n + "-wreck1", n + "-wreck2");
        }
        return o;
    }

    static Seq<String> partSprites(String owner, DrawPart part){
        if(!(part instanceof RegionPart rp)) return new Seq<>();
        String n = rp.name != null ? rp.name : owner + rp.suffix;
        return Seq.with(n + "-outline", n + "-r-outline", n + "-l-outline", n + "-light", n + "-heat");
    }

    @Test
    void seeThroughWindowsInCrafterSpritesAreFilledFromBelow(){
        //a see-through window in a crafter's sprite must be covered by a layer drawn under it ("-bottom", animation frames),
        //or the floor shows through
        Seq<String> bad = new Seq<>();
        for(Block b : content.blocks()){
            if(!b.name.startsWith("eclipse-") || !(b instanceof GenericCrafter g)) continue;
            Fi sprite = shipped.get(b.name.substring("eclipse-".length()));
            if(sprite == null) continue;
            BufferedImage main = image(sprite);
            Seq<Seq<BufferedImage>> under = layersUnder(b.name.substring("eclipse-".length()), g.drawer).map(layer -> layer.map(AssetsTest::image));
            int open = 0;
            for(int y = 4; y < main.getHeight() - 4; y++){
                for(int x = 4; x < main.getWidth() - 4; x++){
                    int px = x, py = y;
                    //covered when every image of some layer is opaque there (animation frames take turns)
                    if(alpha(main, x, y) == 0 && !under.contains(layer -> !layer.contains(img -> alpha(img, px, py) == 0))) open++;
                }
            }
            if(open > 0) bad.add(b.name + " (" + open + " pixels)");
        }
        assertTrue(bad.isEmpty(), () -> "the floor shows through: " + bad);
    }

    /** The layers a drawer draws before the block's own sprite, each as its images: a "-bottom" style region, or every frame of an animation. */
    static Seq<Seq<Fi>> layersUnder(String name, DrawBlock drawer){
        Seq<Seq<Fi>> under = new Seq<>();
        DrawBlock[] layers = drawer instanceof DrawMulti m ? m.drawers : new DrawBlock[]{drawer};
        for(DrawBlock d : layers){
            if(d instanceof DrawDefault) break;
            if(d instanceof DrawRegion r && shipped.containsKey(name + r.suffix)) under.add(Seq.with(shipped.get(name + r.suffix)));
            if(d instanceof DrawFrames f){
                Seq<Fi> frames = new Seq<>();
                for(int i = 0; i < f.frames; i++) if(shipped.containsKey(name + "-frame" + i)) frames.add(shipped.get(name + "-frame" + i));
                if(frames.size == f.frames) under.add(frames);
            }
        }
        return under;
    }

    static BufferedImage image(Fi file){
        try{
            return ImageIO.read(file.file());
        }catch(IOException e){
            throw new UncheckedIOException(file.path(), e);
        }
    }

    static int alpha(BufferedImage img, int x, int y){
        return x < img.getWidth() && y < img.getHeight() ? img.getRGB(x, y) >>> 24 : 0;
    }

    @Test
    void everyContentHasANameAndDescription(){
        //content defined in its own folder carries its texts there (Definitions checks them); the rest reads the bundle
        ObjectMap<String, String> bundle = TestGame.readProperties(new Fi("assets/bundles/bundle.properties"));
        Seq<String> missing = new Seq<>();
        for(UnlockableContent u : eclipseContent()){
            if(Definitions.defines(u)) continue;
            String key = u.getContentType().name() + "." + u.name;
            if(!bundle.containsKey(key + ".name")) missing.add(key + ".name");
            //ores and other terrain only need a name
            if(!(u instanceof Floor || u instanceof Prop) && !bundle.containsKey(key + ".description")) missing.add(key + ".description");
        }
        assertTrue(missing.isEmpty(), () -> "missing from assets/bundles/bundle.properties: " + missing);
    }

    @Test
    void everyBundleLineHasAKey(){
        //a line without "key =" is read as a junk key, so its text never shows (often a paragraph meant to continue the line above)
        Seq<String> bad = new Seq<>();
        for(String line : new Fi("assets/bundles/bundle.properties").readString("UTF-8").split("\n")){
            line = line.replace("\r", "");
            if(line.isBlank() || line.startsWith("#") || line.matches("^[a-zA-Z0-9_.@-]+ *=.*")) continue;
            bad.add(line.substring(0, Math.min(60, line.length())));
        }
        assertTrue(bad.isEmpty(), () -> "lines without a key: " + bad.toString("\n"));
    }
}
