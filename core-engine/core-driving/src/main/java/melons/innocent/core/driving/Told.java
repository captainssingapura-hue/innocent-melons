package melons.innocent.core.driving;

import melons.innocent.core.step.Event;

/**
 * What any driving engine is told at a tick, as amounts: how far the throttle is open and the brake on, how far the
 * steering is put over, how far the handbrake is pulled, and whether a gear up or down is asked. Keys are no part of
 * it: how held keys become these amounts is a layer before any engine ({@link Easing}), so an engine is told numbers
 * and does the same with them from a kept run.
 *
 * @param throttle how far it is open, nought to one
 * @param brake    how far it is on, nought to one
 * @param steer    how far it is put over, minus one to one, to the right as it is more
 * @param handbrake how far it is pulled, nought to one
 * @param gear     a gear up asked (one), down (minus one), or neither (nought)
 */
public record Told(double throttle, double brake, double steer, double handbrake, int gear) implements Event<Machine> {

    public Told {
        if (!(throttle >= 0 && throttle <= 1 && brake >= 0 && brake <= 1 && steer >= -1 && steer <= 1
                && handbrake >= 0 && handbrake <= 1) || gear < -1 || gear > 1) {
            throw new IllegalArgumentException("a machine is told amounts within their reach: " + throttle + ", "
                    + brake + ", " + steer + ", " + handbrake + ", " + gear);
        }
    }

    /** Nothing done: no throttle, no brake, the steering straight. */
    public Told() {
        this(0, 0, 0, 0, 0);
    }

    /** The throttle, the brake and the steering alone. */
    public Told(final double throttle, final double brake, final double steer) {
        this(throttle, brake, steer, 0, 0);
    }
}
