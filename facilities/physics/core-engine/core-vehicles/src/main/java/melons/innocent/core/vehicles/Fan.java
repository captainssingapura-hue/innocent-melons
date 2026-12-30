package melons.innocent.core.vehicles;

import melons.innocent.core.motion.Spot;

/**
 * A rotor made fast to an aircraft, turned by a motor of its own, whose blades are fixed: how fast it turns is all that
 * changes how hard it lifts. In metres, kilograms, newtons and radians.
 *
 * @param at     where its hub is, from the aircraft's own nought
 * @param faces  which way it lifts, one long
 * @param reach  how far a blade reaches from the hub
 * @param blades how many blades it has
 * @param blade  how wide all its blades are together
 * @param pitch  how far they are turned up against the way they go
 * @param way    which way round it turns seen from over it: one, to the right; less one, to the left
 * @param mass   how heavy it is with its motor
 * @param heavy  how hard it is to get turning, in kilogram square metres
 * @param wrings how hard its motor turns it at the most, in newton metres
 */
public record Fan(Spot at, Spot faces, double reach, int blades, double blade, double pitch, int way, double mass,
                  double heavy, double wrings) {

    public Fan {
        if (!(reach > 0 && blades > 0 && blade > 0 && mass > 0 && heavy > 0 && wrings > 0 && Math.abs(way) == 1)) {
            throw new IllegalArgumentException("a rotor reaches some way, weighs something and is turned one way or the"
                    + " other: " + reach + ", " + mass + ", " + way);
        }
    }
}
