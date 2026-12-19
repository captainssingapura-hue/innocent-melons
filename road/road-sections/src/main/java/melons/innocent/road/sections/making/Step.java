package melons.innocent.road.sections.making;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How something of a road changes along it: evenly, over so far, to what it comes to; or stays, if that is what it was.
 *
 * @param length how far, in centimetres
 * @param to     what it comes to
 */
public record Step(double length, double to) implements Scalar {

    public Step {
        if (!(length >= 0) || !Double.isFinite(length) || !Double.isFinite(to)) {
            throw new IllegalArgumentException("something changes over some way to something, not over " + length
                    + " to " + to);
        }
    }
}
