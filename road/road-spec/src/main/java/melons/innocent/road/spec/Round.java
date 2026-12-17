package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * What traffic goes round at a junction, from one of its arms to another: the ground's edge is a circle between the
 * roads that come to it from outside, and an island is left between those that go on round from inside of that.
 *
 * @param x      how far across the map the middle of it is from the junction's middle, in centimetres
 * @param z      and how far along it
 * @param radius how far from there the ground's outer edge is
 */
public record Round(double x, double z, double radius) implements Scalar {

    public Round {
        Measure.INSTANCE.some(x, "the middle of a round across from its junction's middle");
        Measure.INSTANCE.some(z, "the middle of a round along from its junction's middle");
        if (!(radius > 0) || !Double.isFinite(radius)) {
            throw new IllegalArgumentException("a round is some way round: " + radius);
        }
    }
}
