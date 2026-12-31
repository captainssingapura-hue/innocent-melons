package melons.innocent.core.onboard;

import melons.innocent.core.motion.Spot;

/**
 * A piece of a way to fly over the ground, straight or as round as a circle. In metres and radians.
 *
 * @param from    where it begins
 * @param heading which way it goes there, to the right of the way along
 * @param far     how long it is
 * @param bends   how much it turns to the right for each metre; nought, straight
 */
public record Piece(Spot from, double heading, double far, double bends) {

    /** Bending no more than this it is straight. */
    private static final double STRAIGHT = 1e-9;

    /** Which way it goes, so far along it. */
    public double heading(final double gone) {
        return heading + bends * gone;
    }

    /** Where it is, so far along it, as high as where it begins. */
    public Spot at(final double gone) {
        if (Math.abs(bends) < STRAIGHT) {
            return from.plus(new Spot(Math.sin(heading), 0, Math.cos(heading)).times(gone));
        }
        final double end = heading(gone);
        return from.plus(new Spot(Math.cos(heading) - Math.cos(end), 0, Math.sin(end) - Math.sin(heading)).times(1
                / bends));
    }

    /** How far along it the spot of it nearest {@code at} is, or would be were it to go on. */
    double gone(final Spot at) {
        final double across = at.across() - from.across();
        final double along = at.along() - from.along();
        if (Math.abs(bends) < STRAIGHT) {
            return across * Math.sin(heading) + along * Math.cos(heading);
        }
        final double side = Math.signum(bends);
        // which way it would go, were it beside the middle it goes round where that is
        final double x = across - Math.cos(heading) / bends;
        final double z = along + Math.sin(heading) / bends;
        final double way = Math.atan2(side * z, -side * x);
        final double round = side * (way - heading);
        final double least = Math.IEEEremainder(round - Math.abs(bends) * far / 2, 2 * Math.PI);
        return least / Math.abs(bends) + far / 2;
    }

    /** How far to the right of it {@code at} is. */
    double beside(final Spot at) {
        final double gone = gone(at);
        final Spot off = at.minus(at(gone));
        final double way = heading(gone);
        return off.across() * Math.cos(way) - off.along() * Math.sin(way);
    }
}
