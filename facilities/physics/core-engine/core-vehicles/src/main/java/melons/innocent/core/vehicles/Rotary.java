package melons.innocent.core.vehicles;

import melons.innocent.core.motion.Spot;

/**
 * What a vehicle on wheels flies by, if it flies as a gyroplane does: a rotor over it that no engine turns in the air,
 * but the air itself, coming up through it as it is pushed along leaning back; a propeller that pushes it; and a tail.
 * In metres, kilograms and radians, each spot from the vehicle's own nought.
 *
 * @param reach   how far a blade of the rotor reaches from its hub
 * @param blade   how wide all its blades are together
 * @param pitch   how far the blades are turned up against the way they go
 * @param heavy   how hard it is to get turning, in kilogram square metres
 * @param hub     where the middle of it is
 * @param tilts   how far whoever flies it can lean the rotor, any way, from how it leans flying level
 * @param readied how fast an engine turns it before it is let roll, in radians a second
 * @param pushed  where the propeller pushes
 * @param tail    where the middle of the tail is
 * @param fin     how large what stands up of the tail is, in square metres
 * @param plane   and what lies
 * @param cruise  how fast it flies best
 */
public record Rotary(double reach, double blade, double pitch, double heavy, Spot hub, double tilts, double readied,
                     Spot pushed, Spot tail, double fin, double plane, double cruise) {

    public Rotary {
        if (!(reach > 0 && blade > 0 && heavy > 0 && tilts > 0 && readied > 0 && cruise > 0)) {
            throw new IllegalArgumentException("what flies by a rotor has one, and flies: " + reach + ", " + cruise);
        }
    }
}
