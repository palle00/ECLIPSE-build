package eclipse.ui;

import arc.*;
import arc.scene.*;
import arc.scene.ui.*;
import arc.scene.ui.layout.*;
import arc.struct.*;
import eclipse.content.machines.blastfurnace.*;
import eclipse.content.machines.electricheater.*;
import eclipse.content.units.tankline.*;
import eclipse.qol.common.*;
import eclipse.qol.production.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.gen.*;
import mindustry.ui.fragments.*;
import mindustry.world.*;
import org.junit.jupiter.api.*;

import static eclipse.test.TestGame.*;
import static org.junit.jupiter.api.Assertions.*;

/** The interface helpers whose logic can be checked without a screen: search, settings, the main menu and hints. */
class InterfaceTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    @Test
    void everySettingIsNamedAndResetPutsTheDefaultsBack(){
        ObjectSet<String> keys = new ObjectSet<>();
        for(EclipseSettings.Setting s : EclipseSettings.all){
            assertTrue(keys.add(s.key), () -> "setting key used twice: " + s.key);
            assertTrue(Core.bundle.has("setting." + s.key + ".name") && Core.bundle.has("setting." + s.key + ".description"), () -> "no name or description for " + s.key);
            assertTrue(arc.util.Structs.contains(EclipseSettings.sections, s.section), () -> s.key + " is in an unknown section " + s.section);
        }
        Core.settings.put(EclipseSettings.terrainParticles.key, false);
        Core.settings.put(EclipseSettings.darkness.key, 30);
        assertFalse(EclipseSettings.terrainParticles.on(), "a switched-off setting reads as on");
        assertEquals(0.3f, EclipseSettings.darkness.fraction(), 0.001f, "a percent setting as a fraction");
        EclipseSettings.resetAll();
        assertTrue(EclipseSettings.terrainParticles.on(), "reset didn't switch it back on");
        assertEquals(1f, EclipseSettings.darkness.fraction(), "reset didn't restore the percent setting");
    }

    @Test
    void theMainMenuCountsWavesAndTime(){
        //an eclipse may come every 5th wave, as the HUD counts
        assertEquals(5, MenuSaves.nextEclipseWave(1));
        assertEquals(35, MenuSaves.nextEclipseWave(34));
        assertEquals(35, MenuSaves.nextEclipseWave(35));
        assertEquals(40, MenuSaves.nextEclipseWave(36));
        long now = 1_000_000_000_000L, min = 60_000L;
        assertEquals("just now", MenuSaves.ago(now, now - 10_000L));
        assertEquals("12 min ago", MenuSaves.ago(now, now - 12 * min));
        assertEquals("3 h ago", MenuSaves.ago(now, now - 180 * min));
        assertEquals("yesterday", MenuSaves.ago(now, now - 30 * 60 * min));
        assertEquals("5 days ago", MenuSaves.ago(now, now - 5 * 24 * 60 * min));
        assertEquals("2 h 10 min", MenuSaves.playtime(130 * min));
        assertEquals("45 min", MenuSaves.playtime(45 * min));
        //vanilla's "@database.button" has no subtitle of its own
        var database = new MenuFragment.MenuButton("@database.button", null, () -> {});
        assertEquals("database", EclipseMenu.key(database));
        assertNotNull(EclipseMenu.subtitle(database), "the Database button has no subtitle");
    }

    @Test
    void theHeatPreviewFindsTheMachineAHeaterFaces(){
        //a 2x2 heater left of, right of and below a 3x3 furnace, facing it
        world(30, 30);
        Building furnace = place(BlastFurnace.blastFurnace, 12, 11);
        Block heater = ElectricHeater.electricHeater;
        assertSame(furnace, PlacementHints.heatTarget(heater, 9, 11, 0), "from the left");
        assertSame(furnace, PlacementHints.heatTarget(heater, 14, 11, 2), "from the right");
        assertSame(furnace, PlacementHints.heatTarget(heater, 12, 8, 1), "from below");
    }

    @Test
    void theCodexDamageTableCountsAlternatingWeaponsOnce(){
        //Colossus: 780 every 110 ticks and 135 every 70 (its two mortars alternate: the game doubles each side's reload)
        assertEquals(780f * 60f / 110f + 135f * 60f / 70f, WikiTables.dps(TankLine.colossus), 1f, "Colossus damage per second");
    }

    /** An element that asks for a fixed size, as a label or a link would. */
    static Element box(float w, float h){
        return new Element(){
            @Override
            public float getPrefWidth(){
                return w;
            }

            @Override
            public float getPrefHeight(){
                return h;
            }
        };
    }

    @Test
    void aListThatGotShorterIsNotLeftScrolledPastItsEnd(){
        //regression: a group of the Codex's list closed while scrolled down, and the sidebar stayed blank
        Table list = new Table();
        list.add(box(100f, 1000f));
        ScrollPane pane = new ScrollPane(list, new ScrollPane.ScrollPaneStyle());
        pane.setSize(100f, 200f);
        pane.validate();
        pane.setScrollY(800f);
        pane.updateVisualScroll();
        list.clear();
        list.add(box(100f, 300f));
        QolWidgets.clampScroll(pane);
        assertEquals(100f, pane.getScrollY(), 0.01f, "still scrolled past the shorter list");
        assertEquals(100f, pane.getVisualScrollY(), 0.01f, "still drawn past the shorter list");
        pane.setScrollY(40f);
        QolWidgets.clampScroll(pane);
        assertEquals(40f, pane.getScrollY(), 0.01f, "moved although it was inside the list");
    }

    @Test
    void linksStandInAsManyColumnsAsThePageHasRoomFor(){
        for(float[] c : new float[][]{{400f, 3}, {250f, 2}, {90f, 1}}){
            Table row = new Table();
            for(int i = 0; i < 7; i++) row.add(box(100f, 36f)).pad(2f);
            Table grid = WikiUI.columns(row, c[0], 3);
            assertEquals(7, grid.getChildren().size, "links lost");
            assertEquals((int)c[1], grid.getColumns(), "columns on a page " + c[0] + " wide");
        }
    }
}
