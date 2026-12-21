package melons.innocent.demos.roads.ride;

import java.util.Optional;
import melons.innocent.core.driving.Across;

/**
 * A place on the line a rider keeps to, and how the road lies across there. In metres, in the world's frame, height
 * counted up.
 *
 * @param x     how far across the world it is
 * @param z     and how far along
 * @param up    how high
 * @param sideX which way the right of it is, a metre long, across the world
 * @param sideZ and along
 * @param left  how far the pavement goes to the left of it
 * @param right and to the right
 * @param tilt  how much it falls for a metre to the right
 * @param told  the road across there as a section states it, word for word, as long as nothing of it is changed
 */
record Place(double x, double z, double up, double sideX, double sideZ, double left, double right, double tilt,
             Optional<Across> told) {

    /** Where no section states the road across so. */
    Place(final double x, final double z, final double up, final double sideX, final double sideZ, final double left,
          final double right, final double tilt) {
        this(x, z, up, sideX, sideZ, left, right, tilt, Optional.empty());
    }

    /** How far another is from it, over the map. */
    double off(final Place other) {
        return Math.hypot(x - other.x, z - other.z);
    }

    /** How far to the right of it another is. */
    double aside(final Place other) {
        return (other.x - x) * sideX + (other.z - z) * sideZ;
    }

    /** The place so far to the right of it, on the same road. */
    Place moved(final double aside) {
        return new Place(x + aside * sideX, z + aside * sideZ, up - aside * tilt, sideX, sideZ, left + aside, right
                - aside, tilt);
    }

    /** The same with no more to either side of it than so much. */
    Place within(final double most, final double least) {
        return most >= left && least >= right ? this : new Place(x, z, up, sideX, sideZ, Math.min(left, most), Math
                .min(right, least), tilt);
    }

    Across across() {
        return told.orElseGet(() -> new Across(x - left * sideX, z - left * sideZ, up + left * tilt, x + right
                * sideX, z + right * sideZ, up - right * tilt, x, z));
    }
}
