package eclipse.content.turrets;

import arc.math.*;
import mindustry.entities.part.DrawPart.*;

/**
 * When the parts of a turret move. {@link PartParams#reload} is 1 right after a shot and falls to 0 while the turret
 * reloads, and a part stands where its sprite was drawn while its progress is 0.
 */
public class PartMotion{
    private PartMotion(){}

    /** 1 until the reload has fallen to {@code to}, then eases down to 0, which it reaches at {@code from}. */
    public static PartProgress reloading(float from, float to){
        return p -> Interp.smooth.apply(Mathf.clamp((p.reload - from) / (to - from)));
    }

    /** 1 from the shot until the reload has fallen to {@code point}, then 0 at once: for what the shot takes with it. */
    public static PartProgress gone(float point){
        return p -> p.reload > point ? 1f : 0f;
    }

    /** Eases in as the turret finds a target, and out again when it has none. */
    public static PartProgress opening(){
        return PartProgress.warmup.curve(Interp.smooth);
    }
}
