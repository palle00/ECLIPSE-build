package trailer;

import arc.*;
import arc.files.*;
import arc.graphics.*;
import arc.math.*;
import arc.math.geom.*;
import arc.scene.ui.*;
import arc.struct.*;
import arc.util.*;
import arc.util.serialization.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.input.*;
import mindustry.io.*;
import mindustry.maps.*;
import mindustry.mod.*;
import mindustry.type.*;

import java.io.*;
import java.nio.*;

import static mindustry.Vars.*;

/**
 * Records trailer shots from the running game, frame by frame. Started by a job file in the data folder
 * (eclipse-trailer-job.json, deleted when read): it loads a map, steps the game at a fixed rate, moves the camera
 * along each shot's keys and pipes every drawn frame into ffmpeg, one clip per shot. Then it quits.
 */
public class Capture extends Mod{
    static final String jobName = "eclipse-trailer-job.json";
    static final String[] mutedSettings = {"sfxvol", "musicvol", "ambientvol"};

    Jval job;
    Fi out;
    int phase, frame, shotIndex = -1, shotFrame, w, h;
    Jval shot;
    Process ffmpeg;
    OutputStream ffIn;
    ByteBuffer pixels;
    byte[] bytes;
    final Seq<Object[]> hubs = new Seq<>(), stores = new Seq<>();
    final Seq<Building> batteries = new Seq<>();
    Building core;
    final ObjectMap<String, Vec2> anchors = new ObjectMap<>();
    final ObjectMap<String, Object> saved = new ObjectMap<>();
    long started;

    public Capture(){
        Events.on(ClientLoadEvent.class, e -> {
            Fi f = dataDirectory.child(jobName);
            if(!f.exists()) return;
            try{
                job = Jval.read(f.readString());
                f.delete();
                start();
            }catch(Throwable t){
                fail(t);
            }
        });
    }

    void start(){
        out = new Fi(job.getString("out"));
        out.mkdirs();
        out.child("done.txt").delete();
        out.child("error.txt").delete();
        log("job read: " + job.get("shots").asArray().size + " shots");
        for(String s : mutedSettings){
            saved.put(s, Core.settings.getInt(s, 100));
            Core.settings.put(s, 0);
        }
        saved.put("blockstatus", Core.settings.getBool("blockstatus", true));
        Core.settings.put("blockstatus", false);
        saved.put("eclipse-intro", Core.settings.getBool("eclipse-intro", true));
        Core.settings.put("eclipse-intro", false);
        saved.put("skipcoreanimation", Core.settings.getBool("skipcoreanimation", false));
        Core.settings.put("skipcoreanimation", true);
        saved.put("lasersopacity", Core.settings.getInt("lasersopacity", 100));
        Core.settings.put("lasersopacity", job.getInt("lasers", 100));
        float step = 60f / job.getInt("fps", 60);
        Time.setDeltaProvider(() -> step);
        sizeWindow();
        started = Time.millis();
        Core.app.addListener(new ApplicationListener(){
            @Override
            public void update(){
                try{
                    tick();
                }catch(Throwable t){
                    fail(t);
                }
            }
        });
        phase = 1;
    }

    void sizeWindow(){
        if(job.getBool("fullscreen", false)){
            Core.graphics.setFullscreen(true);
        }else{
            Core.graphics.setFullscreen(false);
            if(Core.graphics instanceof arc.backend.sdl.SdlGraphics g) g.setWindowSize(job.getInt("width", 1920), job.getInt("height", 1080));
        }
    }

    void tick() throws IOException{
        frame++;
        switch(phase){
            case 1 -> {
                //the game applies its own window settings after loading: size again, then measure
                if(frame == 20 || frame == 50) sizeWindow();
                if(frame >= 90){
                    w = Core.graphics.getBackBufferWidth();
                    h = Core.graphics.getBackBufferHeight();
                    log("frame size " + w + "x" + h + " (window " + Core.graphics.getWidth() + "x" + Core.graphics.getHeight() + ")");
                    pixels = ByteBuffer.allocateDirect(w * h * 4).order(ByteOrder.nativeOrder());
                    bytes = new byte[w * h * 4];
                    Map map = MapIO.createMap(new Fi(job.getString("map")), true);
                    control.playMap(map, map.rules());
                    phase = 2;
                    frame = 0;
                }
            }
            case 2 -> {
                if(state.isGame() && world.width() > 0 && frame > 30){
                    setupWorld();
                    phase = 3;
                    frame = 0;
                }
            }
            case 3 -> {
                hold();
                if(frame >= job.getInt("warmup", 600)){
                    nextShot();
                }else if(frame == 1 || frame % 60 == 0){
                    aim(job.get("shots").asArray().first(), 0);
                }
            }
            case 4 -> {
                //this runs after the frame was drawn: keep it, then set up the next one
                grab();
                shotFrame++;
                if(shotFrame >= shot.getInt("frames", 60)){
                    endShot();
                    nextShot();
                }else{
                    hold();
                    aim(shot, shotFrame);
                    events(shot, shotFrame);
                }
            }
            default -> {}
        }
    }

    // ---- world ----

    void setupWorld(){
        renderer.minZoom = renderer.minZoomInGame = 0.05f;
        renderer.maxZoom = renderer.maxZoomInGame = 100f;
        StringMap tags = state.rules.tags;
        for(String s : tags.get("trailer.hubs", "").split(";")){
            if(s.isEmpty()) continue;
            String[] p = s.split(",");
            Building b = world.build(Integer.parseInt(p[0]), Integer.parseInt(p[1]));
            Liquid l = content.liquid(p[2]);
            if(b != null && l != null) hubs.add(new Object[]{b, l, Float.parseFloat(p[3])});
        }
        for(String s : tags.get("trailer.stores", "").split(";")){
            if(s.isEmpty()) continue;
            String[] p = s.split(",");
            Building b = world.build(Integer.parseInt(p[0]), Integer.parseInt(p[1]));
            Item i = content.item(p[2]);
            if(b != null && i != null) stores.add(new Object[]{b, i, Integer.parseInt(p[3])});
        }
        for(String s : tags.get("trailer.batteries", "").split(";")){
            if(s.isEmpty()) continue;
            String[] p = s.split(",");
            Building b = world.build(Integer.parseInt(p[0]), Integer.parseInt(p[1]));
            if(b != null) batteries.add(b);
        }
        String[] c = tags.get("trailer.core", "-1,-1").split(",");
        core = world.build(Integer.parseInt(c[0]), Integer.parseInt(c[1]));
        for(String s : tags.get("trailer.anchors", "").split(";")){
            if(s.isEmpty()) continue;
            String[] p = s.split(":");
            String[] xy = p[1].split(",");
            //the first of a name wins: later ones are numbered name#2, name#3...
            String key = p[0];
            for(int n = 2; anchors.containsKey(key); n++) key = p[0] + "#" + n;
            anchors.put(key, new Vec2(Float.parseFloat(xy[0]), Float.parseFloat(xy[1])));
        }
        //the game scatters ore over a custom map without any: clear what isn't under a building
        int cleared = 0;
        for(var t : world.tiles){
            if(t.overlay() != mindustry.content.Blocks.air && t.build == null){
                t.setOverlay(mindustry.content.Blocks.air);
                renderer.blocks.floor.recacheTile(t);
                cleared++;
            }
        }
        log("ore cleared: " + cleared + " tiles");
        log("world ready: " + hubs.size + " tanks, " + stores.size + " stores, " + batteries.size + " batteries, " + anchors.size + " anchors");
    }

    /** Every frame: steady stock, charged batteries, no player, no UI, the shot's light. */
    void hold(){
        for(Object[] o : hubs){
            Building b = (Building)o[0];
            b.liquids.clear();
            b.liquids.add((Liquid)o[1], b.block.liquidCapacity * (Float)o[2]);
        }
        for(Object[] o : stores) ((Building)o[0]).items.set((Item)o[1], (Integer)o[2]);
        for(Building b : batteries) if(b.power != null) b.power.status = 1f;
        if(core != null && core.items != null) core.items.clear();
        //no player unit: it is removed and never respawns
        if(!player.dead()){
            player.unit().remove();
            player.clearUnit();
        }
        player.deathTimer = -1e9f;
        if(control.input instanceof DesktopInput d) d.panning = true;
        Core.scene.root.visible = false;
        if(Core.scene.hasDialog()) Core.scene.getDialog().hide(null);
        Jval light = (shot != null ? shot : job.get("shots").asArray().first()).get("light");
        if(light == null) light = job.get("light");
        if(light != null){
            state.rules.lighting = true;
            state.rules.ambientLight.set(light.getFloat("r", 0f), light.getFloat("g", 0f), light.getFloat("b", 0f), light.getFloat("a", 0.5f));
        }else{
            state.rules.lighting = false;
        }
    }

    /** Camera at a shot's frame: keys {f, at (anchor), dx, dy (tiles), view (tiles tall)}, eased between. */
    void aim(Jval s, int f){
        Jval.JsonArray keys = s.get("keys").asArray();
        Jval a = keys.first(), b = keys.first();
        for(int i = 0; i < keys.size; i++){
            if(keys.get(i).getInt("f", 0) <= f) a = keys.get(i);
            if(keys.get(i).getInt("f", 0) >= f){
                b = keys.get(i);
                break;
            }
            b = keys.get(i);
        }
        int fa = a.getInt("f", 0), fb = b.getInt("f", 0);
        float t = fb == fa ? 0f : (f - fa) / (float)(fb - fa);
        String ease = s.getString("ease", "smooth");
        t = switch(ease){
            case "linear" -> t;
            case "out" -> Interp.pow2Out.apply(t);
            case "in" -> Interp.pow2In.apply(t);
            case "slow" -> Interp.smoother.apply(t);
            default -> Interp.smooth.apply(t);
        };
        Vec2 pa = point(a), pb = point(b);
        float view = Mathf.lerp(a.getFloat("view", 30f), b.getFloat("view", 30f), t);
        float scale = h / (view * tilesize);
        renderer.targetscale = renderer.camerascale = scale;
        Core.camera.position.set(Mathf.lerp(pa.x, pb.x, t) * tilesize, Mathf.lerp(pa.y, pb.y, t) * tilesize);
        player.set(Core.camera.position);
    }

    Vec2 point(Jval k){
        Vec2 base = k.has("at") ? anchors.get(k.getString("at"), Vec2.ZERO) : Vec2.ZERO;
        if(k.has("at") && !anchors.containsKey(k.getString("at"))) log("no anchor " + k.getString("at"));
        return new Vec2(base.x + k.getFloat("dx", 0f), base.y + k.getFloat("dy", 0f));
    }

    /** Shot events: {"off": anchor, "until": frame} keeps that building switched off until the frame. */
    void events(Jval s, int f){
        Jval ev = s.get("events");
        if(ev == null) return;
        for(Jval e : ev.asArray()){
            if(e.has("off")){
                Vec2 p = anchors.get(e.getString("off"));
                if(p == null) continue;
                Building b = world.buildWorld(p.x * tilesize, p.y * tilesize);
                if(b != null) b.enabled = f >= e.getInt("until", 0);
            }
        }
    }

    // ---- recording ----

    void nextShot(){
        Jval.JsonArray shots = job.get("shots").asArray();
        shotIndex++;
        if(shotIndex >= shots.size){
            finish();
            return;
        }
        shot = shots.get(shotIndex);
        shotFrame = 0;
        hold();
        aim(shot, 0);
        events(shot, 0);
        String name = shot.getString("name");
        try{
            ffmpeg = new ProcessBuilder(job.getString("ffmpeg"), "-y", "-loglevel", "error",
                "-f", "rawvideo", "-pix_fmt", "rgba", "-s", w + "x" + h, "-r", String.valueOf(job.getInt("fps", 60)), "-i", "-",
                "-vf", "vflip", "-c:v", "libx264", "-preset", job.getString("preset", "fast"), "-crf", String.valueOf(job.getInt("crf", 12)),
                "-pix_fmt", "yuv444p", out.child(name + ".mp4").absolutePath())
                .redirectErrorStream(true).redirectOutput(out.child(name + ".ffmpeg.txt").file()).start();
        }catch(IOException e){
            throw new RuntimeException(e);
        }
        ffIn = new BufferedOutputStream(ffmpeg.getOutputStream(), 1 << 22);
        phase = 4;
        log("shot " + name + " (" + shot.getInt("frames", 60) + " frames)");
    }

    void grab(){
        Gl.pixelStorei(Gl.packAlignment, 1);
        pixels.clear();
        Gl.readPixels(0, 0, w, h, Gl.rgba, Gl.unsignedByte, pixels);
        pixels.get(bytes);
        try{
            ffIn.write(bytes);
        }catch(IOException e){
            throw new RuntimeException(e);
        }
    }

    void endShot(){
        try{
            ffIn.close();
            ffmpeg.waitFor();
        }catch(Exception e){
            throw new RuntimeException(e);
        }
        ffmpeg = null;
    }

    void finish(){
        phase = 5;
        restore();
        out.child("done.txt").writeString("done in " + (Time.timeSinceMillis(started) / 1000) + " s");
        log("done");
        if(job.getBool("quit", true)) Core.app.exit();
    }

    void restore(){
        for(ObjectMap.Entry<String, Object> e : saved) Core.settings.put(e.key, e.value);
        Core.settings.forceSave();
        Core.scene.root.visible = true;
    }

    void fail(Throwable t){
        Log.err("[TRAILER] failed", t);
        try{
            if(ffIn != null) ffIn.close();
        }catch(Exception ignored){}
        if(out != null) out.child("error.txt").writeString(Strings.getStackTrace(t));
        restore();
        phase = 5;
        Core.app.exit();
    }

    void log(String s){
        Log.info("[TRAILER] " + s);
        if(out != null) out.child("log.txt").writeString(s + "\n", true);
    }
}
