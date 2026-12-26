package melons.innocent.core.subworld;

import melons.innocent.core.motion.Spot;

/**
 * What a walk is told of a surface at a spot.
 *
 * @param high  how high the surface is there, in centimetres
 * @param grip  how well it grips, of one: how quickly a walker comes to the speed it is asked, and stops
 * @param faces which way the surface faces there, a way of length one: straight up, where it is level
 */
public record Footing(double high, double grip, Spot faces) {

    public Footing {
        if (!(grip > 0)) {
            throw new IllegalArgumentException("a surface that grips somewhat: " + grip);
        }
    }

    /** A level surface so high. */
    public Footing(final double high, final double grip) {
        this(high, grip, new Spot(0, 1, 0));
    }

    /** How steeply it rises going {@code way} along the ground, a way of length one: a rise for a run. */
    public double rises(final Spot way) {
        return -(faces.across() * way.across() + faces.along() * way.along()) / faces.up();
    }
}
