package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * Where a road's line is and which way it heads there. In centimetres, as the land has them.
 *
 * @param x       how far across the map
 * @param z       how far along it
 * @param up      how high, the road's top on its line
 * @param heading which way, in degrees round from along the map toward across it: turning right as it is more
 */
public record Pose(double x, double z, double up, double heading) implements Scalar {

    public Pose {
        Measure.INSTANCE.some(x, "across the map");
        Measure.INSTANCE.some(z, "along the map");
        Measure.INSTANCE.some(up, "a height");
        Measure.INSTANCE.some(heading, "a heading");
    }
}
