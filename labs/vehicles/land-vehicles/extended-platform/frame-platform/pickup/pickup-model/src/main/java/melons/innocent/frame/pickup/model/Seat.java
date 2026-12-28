package melons.innocent.frame.pickup.model;

import melons.innocent.frame.pickup.spec.PickupFrame;

/**
 * Where a bracket sits against a rail: just clear of its top, its bottom and either side, over as much of the rail
 * as the bracket's sheet is thick.
 *
 * @param frame the frame the rail is of
 * @param thick how thick the bracket's sheet is
 */
record Seat(PickupFrame frame, double thick) {

    /** What is left between the two for the weld to run into. */
    private static final double GAP = 0.05;
    private static final int STEPS = 4;

    /** Over the rail's top at {@code along}. */
    double over(final double along) {
        double most = Double.NEGATIVE_INFINITY;
        for (int k = -STEPS; k <= STEPS; k++) {
            most = Math.max(most, frame.upright().at(along + thick * k / STEPS).far());
        }
        return most + GAP;
    }

    /** Under its bottom. */
    double under(final double along) {
        double least = Double.POSITIVE_INFINITY;
        for (int k = -STEPS; k <= STEPS; k++) {
            least = Math.min(least, frame.upright().at(along + thick * k / STEPS).near());
        }
        return least - GAP;
    }

    /** Inside its inner side. */
    double within(final double along) {
        double least = Double.POSITIVE_INFINITY;
        for (int k = -STEPS; k <= STEPS; k++) {
            least = Math.min(least, frame.across().at(along + thick * k / STEPS).near());
        }
        return least - GAP;
    }

    /** Outside its outer side. */
    double beside(final double along) {
        double most = Double.NEGATIVE_INFINITY;
        for (int k = -STEPS; k <= STEPS; k++) {
            most = Math.max(most, frame.across().at(along + thick * k / STEPS).far());
        }
        return most + GAP;
    }
}
