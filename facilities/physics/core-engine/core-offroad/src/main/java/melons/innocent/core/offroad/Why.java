package melons.innocent.core.offroad;

import melons.innocent.core.driving.Machine;
import melons.innocent.core.step.Explanation;

/** What the off-road engine worked out for a tick. */
public sealed interface Why extends Explanation<Machine> {

    /**
     * All of it, explaining on.
     *
     * @param standing how many wheels are on something
     * @param scrapes  how many places of its bodywork are on something
     * @param struck   how hard those pushed at the hardest, in newtons
     * @param rests    whether it stands still and was not worked out at all
     */
    record Worked(int standing, int scrapes, double struck, boolean rests) implements Why {
    }

    /** Nothing, explaining off: the one empty explanation. */
    enum Unsaid implements Why {
        UNSAID
    }
}
