package melons.innocent.demos.roads.ride;

import com.example.fxsuite.avatar.sound.Driving;
import melons.innocent.core.driving.Facts;
import melons.innocent.core.driving.four.Gripped;

/**
 * Everything a drive of the road in the GLM car is made with, once: the road as it states itself, and the car.
 *
 * @param road the road
 * @param read it, read
 * @param car  the car
 */
record CarRiding(Ridable road, Stated.Read read, GlmCar car) {

    /** Of {@code road}, read now. */
    CarRiding(final Ridable road) {
        this(road, road.read(), new GlmCar());
    }

    /** The car set down at rest on the road's line {@code along} metres along it, its gearbox in first. */
    Gripped first(final double along) {
        return first(along, 0);
    }

    /** The car set down at rest {@code along} metres along the road's line and {@code aside} to its right. */
    Gripped first(final double along, final double aside) {
        return new Gripped(car.car(), read.sampled(), along, aside, new Geared(car.vehicle(), Driving.stopped(car
                .vehicle()), true), new Facts());
    }

    /** Where on the road {@code now} is. */
    String at(final Gripped now) {
        return road.at(read, now.own().along());
    }
}
