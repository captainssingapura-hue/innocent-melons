package melons.innocent.grounds.core;

import java.util.List;
import java.util.function.DoubleBinaryOperator;

/**
 * The woods of a land whose trees' heights are known: how high they reach over the ground, for whoever sees them from
 * so far off that a wood is a surface of its own; and each of their trees, for whoever is near. A land may be far too
 * large for a list of all its trees, so they are only ever asked for about a spot.
 */
public interface Woods {

    /** How high over the ground the tops of the trees about a spot are, in centimetres; nothing where none stand. */
    double over(double across, double along);

    /**
     * The trees whose feet are within {@code reach} of a spot, across or along, standing where {@code high} says the
     * land is: the same ones every time, whichever spot near them is asked about.
     */
    List<Grown> standing(double across, double along, double reach, DoubleBinaryOperator high);

    /**
     * What grows low within {@code reach} of a spot, across or along, in the woods and on the open ground about them,
     * lying where {@code high} says the land is: the same every time, too. Nothing, unless the woods know of any.
     */
    default List<Grown> low(final double across, final double along, final double reach,
                            final DoubleBinaryOperator high) {
        return List.of();
    }
}
