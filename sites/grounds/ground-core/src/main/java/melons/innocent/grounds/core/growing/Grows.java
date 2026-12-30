package melons.innocent.grounds.core.growing;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.grounds.core.Grown;

import java.util.List;

/**
 * What grows on a block's own ground, as the block says when it is asked: it knows how high its ground is, so nobody
 * tells it. Only ever asked for about a spot, since a block may be far too large for a list of all that is on it.
 */
public interface Grows extends Scalar {

    /** How high over the ground the tops of the trees about a spot are, in centimetres; nothing where none stand. */
    double over(double across, double along);

    /** The trees whose feet are within {@code reach} of a spot, across or along: the same every time. */
    List<Grown> standing(double across, double along, double reach);

    /** What grows low there, the same every time too. */
    List<Grown> low(double across, double along, double reach);
}
