package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How something of a road changes along it: over so far, to what it comes to; or stays, if that is what it was.
 *
 * @param length how far, in centimetres
 * @param to     what it comes to
 * @param going  how fast it is still changing there, for each centimetre, if that is said of it: nothing, where it has
 *               come to rest. It is said of how a road falls across, which changes gently; what changes evenly has no
 *               need of it
 */
public record Step(double length, double to, double going) implements Scalar {

    public Step {
        if (!(length >= 0) || !Double.isFinite(length) || !Double.isFinite(to) || !Double.isFinite(going)) {
            throw new IllegalArgumentException("something changes over some way to something, not over " + length
                    + " to " + to + ", going on by " + going);
        }
    }

    /** One that comes to rest at what it comes to. */
    public Step(final double length, final double to) {
        this(length, to, 0);
    }
}
