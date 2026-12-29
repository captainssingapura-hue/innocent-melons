package melons.innocent.demos.roads.ride;

import melons.innocent.core.driving.Steering;

/**
 * The vehicle that is driven just now, with what is asked of it at every step worked out once.
 *
 * @param car      it
 * @param steering what it is steered by from two keys
 * @param dares    how hard whoever steers it lets it be pushed across
 * @param cameras  what it is seen by
 */
record InHand(Driveable car, Steering steering, double dares, Cameras cameras) {

    InHand(final Driveable car) {
        this(car, car.steering(), car.dares(), new Cameras(car));
    }
}
