package melons.innocent.core.offroad;

import melons.innocent.core.driving.Machine;
import melons.innocent.core.step.Event;

/**
 * What the engine is told at a tick, as amounts and never as keys.
 *
 * @param drive     how far the throttle is open, nought to one; below nought, in reverse
 * @param brake     how far the brake is on, nought to one
 * @param steer     how far it is steered of its lock, minus one to one, to the right as it is more
 * @param handbrake how far the handbrake is pulled, nought to one
 */
public record Asked(double drive, double brake, double steer, double handbrake) implements Event<Machine> {

    public Asked {
        if (!(Math.abs(drive) <= 1 && brake >= 0 && brake <= 1 && Math.abs(steer) <= 1 && handbrake >= 0
                && handbrake <= 1)) {
            throw new IllegalArgumentException("a vehicle is told amounts within their reach: " + drive + ", " + brake
                    + ", " + steer + ", " + handbrake);
        }
    }

    /** Nothing. */
    public Asked() {
        this(0, 0, 0, 0);
    }
}
