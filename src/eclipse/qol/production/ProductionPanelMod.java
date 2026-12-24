package eclipse.qol.production;

import arc.*;
import arc.scene.ui.layout.*;
import eclipse.qol.common.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.mod.*;

import static mindustry.Vars.*;

/**
 * The production panel, the stopped-machine marks and the placement hints as a mod of its own. ECLIPSE has them built in,
 * so with ECLIPSE on it does nothing.
 */
public class ProductionPanelMod extends Mod{

    public ProductionPanelMod(){
        if(Standalone.eclipseRunning()) return;
        //registered here, early, so the Controls menu lists the keys
        ProductionDialog.registerKey("production-panel");
        StallOverlay.registerKey("production-panel");
        PlacementHints.init();
        Events.on(ClientLoadEvent.class, e -> Standalone.install("Production Panel", () -> {
            ProductionDialog.install();
            //phones have no O key: the pause menu opens the panel, and the panel turns the marks on and off
            ui.paused.shown(() -> QolWidgets.addPauseButton(ui.paused.cont, QolWidgets.pauseButton("@eclipse-production", Icon.production, ProductionDialog::open)));
        }));
    }
}
