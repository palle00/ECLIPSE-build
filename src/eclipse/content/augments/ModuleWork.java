package eclipse.content.augments;

import arc.util.*;

/** The build of a block that works on a module; {@link DrawModuleWork} shows it. */
public interface ModuleWork{
    /** The module being made or taken apart, null when there is none. */
    @Nullable AugmentModule module();

    /** Ticks one craft takes at normal speed. */
    float craftTime();
}
