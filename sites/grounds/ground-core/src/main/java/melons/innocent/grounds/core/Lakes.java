package melons.innocent.grounds.core;

import java.util.List;

/**
 * The lakes that are a part of a land's own shape: nobody dug them, so their beds are in its heights and not among what
 * is cut in it. What is left to tell is where they are and how their water lies.
 */
public interface Lakes {

    /** How far beyond a shore other water drawn is still taken to be the lake's own, in centimetres. */
    double OWN = 2_500;

    /** Whether a spot so far across and along is in one of them, or no more than {@code beyond} from its shore. */
    boolean holds(double across, double along, double beyond);

    /** The water of each, level at its top. */
    List<Still.Lying> waters();

    /**
     * As much of {@code waters}, had from elsewhere, as is not one of the lakes said over again, or a stream drawn on
     * into one.
     */
    default List<Still.Lying> others(final List<Still.Lying> waters) {
        return waters.stream().map(water -> new Still.Lying(water.middle(), water.pieces().stream().filter(piece ->
                !piece.corners().stream().allMatch(corner -> holds(corner.across(), corner.along(), OWN))).toList()))
                .filter(water -> !water.pieces().isEmpty()).toList();
    }
}
