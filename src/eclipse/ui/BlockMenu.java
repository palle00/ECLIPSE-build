package eclipse.ui;

import arc.*;
import arc.math.geom.*;
import arc.scene.*;
import arc.scene.ui.layout.*;
import arc.util.*;
import mindustry.gen.*;
import mindustry.ui.*;

import static mindustry.Vars.*;

/**
 * Keeps an ECLIPSE block's menu usable on a phone held upright. The game puts a block's menu under the block without
 * keeping it on screen, and draws its build menu and the rest of the HUD over it, so a tall or wide menu ends up cut off
 * or hidden. Blocks with a menu call {@link #place} from updateTableAlign and {@link #restore} from onConfigureClosed.
 */
public class BlockMenu{
    static @Nullable Table lifted;
    static @Nullable Group home;

    /** Under the block like the game's menus, or over it when there is no room below; above the HUD and always on screen. */
    public static void place(Building b, Table table){
        if(table.parent != ui.hudGroup){
            home = table.parent;
            lifted = table;
            ui.hudGroup.addChild(table);
            table.background(Styles.black8); //darker than the game's menus: it may lie over the HUD
        }
        float edge = b.block.size * tilesize / 2f + 1f;
        Vec2 at = Core.input.mouseScreen(b.x, b.y - edge);
        if(at.y - Core.scene.marginBottom - table.getHeight() >= 0f){
            table.setPosition(at.x - Core.scene.marginLeft, at.y - Core.scene.marginBottom, Align.top);
        }else{
            at = Core.input.mouseScreen(b.x, b.y + edge);
            table.setPosition(at.x - Core.scene.marginLeft, at.y - Core.scene.marginBottom, Align.bottom);
        }
        table.keepInStage();
    }

    /** Back where the game keeps it, so other blocks' menus stay as they were (unless the game has since rebuilt its HUD). */
    public static void restore(){
        if(lifted != null && lifted.parent == ui.hudGroup && home != null && home.parent != null) home.addChild(lifted);
        lifted = null;
        home = null;
    }
}
