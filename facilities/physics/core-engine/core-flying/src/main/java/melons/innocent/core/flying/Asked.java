package melons.innocent.core.flying;

import melons.innocent.core.driving.Machine;
import melons.innocent.core.step.Event;

/**
 * What the engine is told at a tick: how the aircraft is to go, and never how it is to lean for that. Each a share of
 * the most its sheet lets it, less one to one; nothing of all of them, it is to stand still in the air.
 *
 * @param ahead  how fast ahead; less than nothing, back
 * @param aside  how fast to its right
 * @param climbs how fast up; less than nothing, down
 * @param turns  how fast round to its right
 */
public record Asked(double ahead, double aside, double climbs, double turns) implements Event<Machine> {

    public Asked {
        if (!(Math.abs(ahead) <= 1 && Math.abs(aside) <= 1 && Math.abs(climbs) <= 1 && Math.abs(turns) <= 1)) {
            throw new IllegalArgumentException("an aircraft is told amounts within their reach: " + ahead + ", " + aside
                    + ", " + climbs + ", " + turns);
        }
    }

    /** To stay as it is. */
    public Asked() {
        this(0, 0, 0, 0);
    }
}
