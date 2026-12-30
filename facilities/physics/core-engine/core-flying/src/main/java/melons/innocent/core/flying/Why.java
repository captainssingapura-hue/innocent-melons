package melons.innocent.core.flying;

import melons.innocent.core.driving.Machine;
import melons.innocent.core.step.Explanation;

/** What the flying engine worked out for a tick. */
public sealed interface Why extends Explanation<Machine> {

    /**
     * All of it, explaining on.
     *
     * @param lifts   how hard its rotors lifted together, in newtons
     * @param scrapes how many places of it are on something
     * @param struck  how hard those pushed at the hardest, in newtons
     * @param rests   whether it stands still and was not worked out at all
     */
    record Worked(double lifts, int scrapes, double struck, boolean rests) implements Why {
    }

    /** Nothing, explaining off: the one empty explanation. */
    enum Unsaid implements Why {
        UNSAID
    }
}
