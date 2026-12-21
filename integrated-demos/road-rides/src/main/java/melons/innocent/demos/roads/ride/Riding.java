package melons.innocent.demos.roads.ride;

import melons.innocent.core.driving.Facts;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.core.driving.rider.Rider;
import melons.innocent.road.sections.MapWorks;

/**
 * Everything a ride of the road is made with, once: the road as it states itself, the motorcycle, the rider who
 * follows the speed planned along it, and what carries the road where.
 *
 * @param road  the road as a motorcycle rides it
 * @param read  it, read
 * @param bike  the motorcycle
 * @param rider the rider
 */
record Riding(Ridable road, Stated.Read read, Glm bike, Rider rider) {

    /** Of {@code road}, read now. */
    Riding(final Ridable road) {
        final Stated.Read read = road.read();
        this(road, read, new Glm(), road.rider(read));
    }

    /** The same motorcycle, another way over the same roads. */
    Riding along(final MapWorks.Course other) {
        final Ridable there = road.along(other);
        final Stated.Read told = there.read();
        return new Riding(there, told, bike, there.rider(told, bike.bike()));
    }

    /** The motorcycle set down at rest on the road's middle {@code along} metres along it, its gearbox in first. */
    Balanced first(final double along) {
        return new Balanced(bike.bike(), read.sampled(), along, 0, new Geared(), new Facts());
    }

    /** Where on the road {@code now} is. */
    String at(final Balanced now) {
        return road.at(read, now.own().along());
    }
}
