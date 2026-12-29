package melons.innocent.maps.offroad;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.grounds.core.Ground;

/**
 * A piece of the park made to try one thing on, on its level field: how high the land stands over the field at a spot
 * of it, what it is made of, and the ground of it that is to be marked, with what it is called there. In metres, from
 * the park's middle.
 */
public interface Piece extends Scalar {

    /** What it is called where it is marked: how steep it is, or what it is made of. */
    String called();

    /** How high it is over the field at the spot so far across and along: nought where it is not. */
    double high(double across, double along);

    /** What it is made of where it is driven on: grass, as the field is, unless it says otherwise. */
    default Ground ground() {
        return Ground.GRASS;
    }

    /** The ground of it that is driven on, a rectangle: from where, and to where. */
    Plot plot();

    /** A rectangle of ground, its least and its most across and along. */
    record Plot(double west, double south, double east, double north) implements Scalar {

        /** Whether the spot so far across and along is in it. */
        boolean has(final double across, final double along) {
            return across >= west && across < east && along >= south && along < north;
        }
    }
}
