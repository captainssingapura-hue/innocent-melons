package melons.innocent.core.driving;

import melons.innocent.core.motion.Spot;

/**
 * The state every driving engine shares, of any machine: where it is, which way it heads, how fast it goes and how far
 * it has rolled. In the world's frame, height counted up, in centimetres; a change of engine under a moving machine
 * keeps this and begins the rest at rest.
 *
 * @param at      where it is: the middle of where it meets the ground
 * @param heading which way it heads, in degrees round from along the world toward across it, as a compass goes
 * @param speed   how fast it goes, in centimetres a second
 * @param rolled  how far it has rolled since it was set down, in centimetres
 */
public record Going(Spot at, double heading, double speed, double rolled) {

    public Going {
        if (!Double.isFinite(heading) || !(speed >= 0) || !Double.isFinite(speed) || !(rolled >= 0)) {
            throw new IllegalArgumentException("a machine heads some way, at some speed, having rolled some way: "
                    + heading + ", " + speed + ", " + rolled);
        }
    }
}
