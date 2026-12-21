package melons.innocent.core.driving.balance;

import java.util.Optional;
import melons.innocent.core.driving.Machine;
import melons.innocent.core.step.Explanation;

/** What the balance engine worked out for a tick: how far it leaned and why, how it turned and sped, what it met. */
public sealed interface Why extends Explanation<Machine> {

    /**
     * All of it, explaining on.
     *
     * @param lean how far it leans, what was asked and what limits it
     * @param turn how fast it turns, and how much the wrong way
     * @param sped how fast it goes, and the grip left over
     * @param met  the edge it came to, if any
     */
    record Worked(Leaning.Lean lean, Turning.Turn turn, Speeding.Sped sped, Optional<Met> met) implements Why {
    }

    /** Nothing, explaining off: the one empty explanation. */
    enum Unsaid implements Why {
        UNSAID
    }
}
