package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A land's shape said by heights had from elsewhere, as measured ones are: how high it is at any spot, in centimetres
 * over its own lowest level, and what covers it there.
 */
public interface Heights extends Scalar {

    /** How high the land is at the spot so far across and along from its middle. */
    double high(double across, double along);

    /** What covers the land where it is so high and faces so much upward, of one. */
    Ground cover(double high, double upward);
}
