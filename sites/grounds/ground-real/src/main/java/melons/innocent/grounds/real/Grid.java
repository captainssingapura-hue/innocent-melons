package melons.innocent.grounds.real;

/**
 * A grid a country lays over its ground to survey it: metres east and north on a map of its own, of which each file of
 * a survey says which it is on.
 */
sealed interface Grid permits Utm, BritishGrid {

    /** A spot of the map, in metres. */
    record On(double east, double north) {
    }

    /** Where a latitude and longitude, in degrees as the whole Earth is measured now, is on it. */
    On on(double north, double east);
}
