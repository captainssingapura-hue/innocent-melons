package melons.innocent.demos.roads.ride;

import melons.innocent.parts.panels.DashboardSheet;

import java.util.Optional;

/**
 * Where a dashboard is over the picture: along its foot, in its middle, as large as leaves the upper half free; in the
 * picture's units, up from -1 at its foot to 1 at its top.
 *
 * @param sheet  it
 * @param aspect how many times as wide as high the picture is
 */
record DashPlaced(DashboardSheet sheet, double aspect) {

    /** How much of the picture's width it takes at most, and how high it is at most. */
    private static final double WIDE = 0.93;
    private static final double HIGH = 0.85;
    private static final double FOOT = -0.96;

    /** How many of the picture's units a centimetre of it is. */
    double size() {
        return Math.min(2 * WIDE * aspect / sheet.wide(), HIGH / sheet.high());
    }

    /** How far up its middle is. */
    double up() {
        return FOOT + size() * sheet.high() / 2;
    }

    /** What of it is there in the picture. */
    Optional<DashboardSheet.Touched> at(final double across, final double up) {
        return sheet.at(across / size(), (up - up()) / size());
    }
}
