package melons.innocent.demos.roads.ride;

import melons.innocent.core.offroad.Drivetrain;
import melons.innocent.extended.running.Axles;
import melons.innocent.extended.running.Works;
import melons.innocent.powertrain.gearing.Load;
import melons.innocent.vehicles.driven.Behind;
import melons.innocent.vehicles.driven.Hauling;

/**
 * A made engine and gearbox, as a car has them on a road, turning its wheels off it: the very same.
 *
 * @param works the car and what drives it
 */
record OffRoadDrive(Works works) {

    /** They, the car standing and its engine idling. */
    Drivetrain drivetrain() {
        final Load load = works.vehicle().behind(works.through().box(), Axles.REAR, 0, 0);
        return new Hauling(new Behind(works.through().ahead(load), works.through().back(load), works.vehicle().last(
                works.through().box()), works.vehicle().wheel(), works.vehicle().passes(), works.vehicle().fastest(),
                Double.POSITIVE_INFINITY));
    }
}
