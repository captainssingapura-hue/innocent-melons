package melons.innocent.demos.aotai.ride;

import melons.innocent.core.driving.Facts;
import melons.innocent.core.driving.balance.Balanced;
import melons.innocent.core.driving.rider.Rider;

/**
 * Everything a ride of the road is made with, once: the road as it states itself, the motorcycle, the rider who
 * follows the speed planned along it, and what carries the road where.
 *
 * @param ridge the road as a motorcycle rides it
 * @param read  it, read
 * @param bike  the motorcycle
 * @param rider the rider
 * @param works what carries the road where
 */
record Riding(Ridge ridge, Stated.Read read, Glm bike, Rider rider, Works works) {

    /** On a land whose height of nothing is {@code datum} centimetres over the sea. */
    Riding(final double datum) {
        final Ridge ridge = new Ridge(datum);
        final Stated.Read read = ridge.read();
        this(ridge, read, new Glm(), ridge.rider(read), new Works());
    }

    /** The motorcycle set down at rest on the road's middle {@code along} metres along it, its gearbox in first. */
    Balanced first(final double along) {
        return new Balanced(bike.bike(), read.sampled(), along, 0, new Geared(), new Facts());
    }

    /** Where on the road {@code now} is. */
    String at(final Balanced now) {
        return ridge.at(read, now.own().along(), works);
    }
}
