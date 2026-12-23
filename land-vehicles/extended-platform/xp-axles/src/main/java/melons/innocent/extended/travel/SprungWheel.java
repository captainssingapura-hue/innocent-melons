package melons.innocent.extended.travel;

import java.util.function.DoubleBinaryOperator;

/**
 * One wheel on its own spring: how hard the spring pushes it down, by how much shorter the spring is made as the wheel
 * goes up, and how much of the wheel's way that is.
 *
 * @param spring   how long the spring is, by how far up the wheel is
 * @param pushes   how hard the spring pushes, by how hard it does standing and how much shorter it is than then
 * @param standing how hard the wheel is pushed down standing, in newtons
 * @param stops    what ends its travel
 */
public record SprungWheel(Tabled spring, DoubleBinaryOperator pushes, double standing, Stops stops) {

    /** How hard it is pushed down {@code up} centimetres from where it stands. */
    public double push(final double up) {
        final double own = standing / -spring.grows(0);
        final double shorter = spring.of(0) - spring.of(up);
        return Math.max(0, pushes.applyAsDouble(own, shorter)) * -spring.grows(up) + stops.push(up);
    }
}
