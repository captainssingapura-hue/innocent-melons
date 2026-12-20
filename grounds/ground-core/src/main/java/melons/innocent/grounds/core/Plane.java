package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

/** A flat face, level or leaning: so high where across and along are nothing, and so much higher each way along. */
public record Plane(double byAcross, double byAlong, double at) {

    public double high(final double across, final double along) {
        return at + byAcross * across + byAlong * along;
    }

    /** Which way it faces, upward. */
    public Spot facing() {
        return new Spot(-byAcross, 1, -byAlong).unit();
    }

    /** How far over it a spot is, straight; less than nothing, under it. */
    double over(final Spot spot) {
        return (spot.up() - high(spot.across(), spot.along())) * facing().up();
    }
}
