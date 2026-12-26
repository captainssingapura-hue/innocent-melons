package melons.innocent.bodyshop.spec;

/**
 * A windscreen's outside: where its foot and its top are in the middle and at its sides, in the cab's own frame, in
 * centimetres; between those it goes back as the square of how far out it is. Within a few centimetres of the
 * reference's side drawing, its foot moved back to clear the bonnet's edge.
 *
 * @param foot  its foot in the middle
 * @param side  and at its side, how far out that is left to the cab's
 * @param top   its top in the middle
 * @param head  and at its side
 * @param round how far from its corners it begins to go round
 * @param in    how far in from the skins at the cab's sides it ends
 */
public record ScreenLines(Place foot, Place side, Place top, Place head, double round, double in) {

    /** The day cab's and the sleeper's. */
    ScreenLines() {
        this(new Place(0, 87.6, 163.4), new Place(0, 88.7, 148.2), new Place(0, 157.4, 130.4),
                new Place(0, 156.0, 117.4), 5, 0.3);
    }

    /** Where it is {@code out} of the way to its side, right or left, and {@code high} of the way to its top. */
    Place on(final double out, final double high) {
        final double back = out * out;
        final Place low = foot.plus(side.minus(foot).times(back));
        return low.plus(top.plus(head.minus(top).times(back)).minus(low).times(high));
    }

    /** How far ahead its side is, {@code up}. */
    double ahead(final double up) {
        return side.along() + (up - side.up()) * (head.along() - side.along()) / (head.up() - side.up());
    }
}
