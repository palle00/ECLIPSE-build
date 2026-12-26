package eclipse.content.machines;

import eclipse.content.machines.Polish.*;
import eclipse.defs.*;
import mindustry.type.*;
import mindustry.world.*;

/**
 * A production machine defined in one file (see {@link BlockDefinition}): besides its block, texts and places, the kind
 * of work that sets its working sound, light and effects. See docs/machines.md.
 */
public abstract class Machine extends BlockDefinition{
    /** Its kind of work: sets its working sound, light and effects ({@link eclipse.content.machines.Polish}). */
    public Kind kind;
    /** How fast its "-rotator" sprite turns, if slower than the default (0: the default). */
    public float rotorSpeed;
    /** Shown on the build menu's Chemistry tab instead of Crafting ({@link eclipse.ui.ChemistryTab}). */
    public boolean chemistry;

    @Override
    public void check(Block b){
        super.check(b);
        if(kind == null) throw new IllegalStateException("ECLIPSE: machine " + b.name + " needs a kind");
        if(chemistry && b.category != Category.crafting) throw new IllegalStateException("ECLIPSE: " + b.name + " is on the Chemistry tab, so its category must be crafting");
    }
}
