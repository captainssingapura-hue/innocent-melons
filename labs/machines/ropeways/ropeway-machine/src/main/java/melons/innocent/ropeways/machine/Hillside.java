package melons.innocent.ropeways.machine;

import hue.captains.singapura.tao.ontology.Scalar;

/** The land a ropeway goes over, as far as a ropeway asks of it: how high it is. Whoever has the land says it. */
public interface Hillside extends Scalar {

    /** How high the land is so far across and along, in centimetres. */
    double high(double across, double along);
}
