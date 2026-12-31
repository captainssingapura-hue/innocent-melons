package melons.innocent.maps.airfield;

/**
 * What is painted on a slab: a rectangle, in metres to the right of the slab's middle line and on from its near end.
 *
 * @param left  how far to the right its left side is
 * @param right and its right
 * @param near  how far on its near side
 * @param far   and its far
 */
record Mark(double left, double right, double near, double far) {

    Mark {
        if (!(left < right && near < far)) {
            throw new IllegalArgumentException("a mark takes up something: " + left + ", " + right + ", " + near + ", "
                    + far);
        }
    }

    /** Whether the middle of a spot of paint is on it. */
    boolean holds(final double across, final double on) {
        return across > left && across < right && on > near && on < far;
    }
}
