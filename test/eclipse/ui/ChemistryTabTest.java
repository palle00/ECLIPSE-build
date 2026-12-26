package eclipse.ui;

import arc.struct.*;
import eclipse.content.machines.*;
import eclipse.content.machines.electrolyzer.*;
import eclipse.content.machines.gearpress.*;
import eclipse.defs.*;
import eclipse.test.*;
import mindustry.content.*;
import mindustry.world.*;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;

/** The build menu's Chemistry tab: what is on it, and how the arrow keys move through its grid. */
class ChemistryTabTest{

    @BeforeAll
    static void boot(){
        TestGame.boot();
    }

    @Test
    void everyMachineThatMixesLiquidsIsOnTheTab(){
        Seq<String> missing = new Seq<>();
        for(BlockDefinition def : Definitions.blocks){
            if(def instanceof Machine m && m.kind == Polish.Kind.chemical && !m.chemistry) missing.add(def.block.name);
        }
        assertTrue(missing.isEmpty(), () -> "chemical machines not on the Chemistry tab: " + missing);
        assertTrue(((Machine)Definitions.of(Electrolyzer.electrolyzer)).chemistry, "the Electrolyzer is not on the Chemistry tab");
        assertFalse(((Machine)Definitions.of(GearPress.gearPress)).chemistry, "the Gear Press is on the Chemistry tab");
    }

    @Test
    void arrowKeysMoveThroughTheGrid(){
        //four to a row, the last row half full: 0 1 2 3 / 4 5
        Seq<Block> grid = Seq.with(Blocks.duo, Blocks.scatter, Blocks.hail, Blocks.lancer, Blocks.arc, Blocks.wave);
        assertSame(Blocks.scatter, ChemistryTab.step(grid, Blocks.duo, 1));
        assertSame(Blocks.wave, ChemistryTab.step(grid, Blocks.duo, -1), "left from the first block wraps to the last");
        assertSame(Blocks.duo, ChemistryTab.step(grid, Blocks.wave, 1), "right from the last block wraps to the first");
        assertSame(Blocks.arc, ChemistryTab.step(grid, Blocks.duo, 4));
        assertSame(Blocks.scatter, ChemistryTab.step(grid, Blocks.wave, 4), "down from the last row wraps to the top of the column");
        assertSame(Blocks.wave, ChemistryTab.step(grid, Blocks.scatter, -4), "up from the top wraps to the bottom of the column");
        assertSame(Blocks.lancer, ChemistryTab.step(grid, Blocks.lancer, -4), "a column with one row stays");
        assertSame(Blocks.lancer, ChemistryTab.step(grid, Blocks.lancer, 4));
    }
}
