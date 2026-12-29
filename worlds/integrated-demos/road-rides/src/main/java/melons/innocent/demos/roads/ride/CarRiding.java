package melons.innocent.demos.roads.ride;

import melons.innocent.core.driving.Facts;
import melons.innocent.core.driving.four.Gripped;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;

/**
 * Everything a drive of the road in the GLM car is made with, once: the road as it states itself, and the car.
 *
 * @param road the road
 * @param read it, read
 * @param car  the car
 */
record CarRiding(Ridable road, Stated.Read read, CarOnRoad car) {

    /** Of {@code road}, read now. */
    CarRiding(final Ridable road) {
        this(road, road.read(), new CarAsked().car());
    }

    /** The car set down at rest on the road's line {@code along} metres along it, its engine idling. */
    Gripped first(final double along) {
        return first(along, 0);
    }

    /** The car set down at rest {@code along} metres along the road's line and {@code aside} to its right. */
    Gripped first(final double along, final double aside) {
        return new Gripped(car.car(), read.sampled(), along, aside, car.drive(), new Facts());
    }

    /** The frame of a spot {@code along} metres along the road's line and {@code aside} to its right, as the road lies. */
    Frame lying(final double along, final double aside) {
        final Frame middle = new Lying().frame(read.sampled().at(along));
        return new Frame(middle.outward(new Spot(aside * 100, 0, 0)), middle.turned());
    }

    /** Where on the road {@code now} is. */
    String at(final Gripped now) {
        return road.at(read, now.own().along());
    }
}
