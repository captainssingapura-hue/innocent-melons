package melons.innocent.maps.offroad;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A piece of the park made to try one thing on, raised from its level field: how high it stands over the field at a
 * spot, and the ground of it that is to be marked, with what it is called there. In metres, from the park's middle.
 */
public interface Piece extends Scalar {

    /** What it is called where it is marked: how steep it is. */
    String called();

    /** How high it is over the field at the spot so far across and along: nought where it is not. */
    double high(double across, double along);

    /** The ground of it that is driven on, a rectangle: from where, and to where. */
    Plot plot();

    /** A rectangle of ground, its least and its most across and along. */
    record Plot(double west, double south, double east, double north) implements Scalar {
    }
}
