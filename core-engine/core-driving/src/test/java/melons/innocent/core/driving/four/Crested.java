package melons.innocent.core.driving.four;

import melons.innocent.core.driving.Course;
import melons.innocent.core.driving.Lie;

/**
 * A straight road along the world going over a crest, or through a dip, of so great a radius at its middle, a
 * kilometre long: its climb turning over evenly along it.
 *
 * @param radius how great the crest's radius is: below nought a dip
 */
record Crested(double radius) implements Course {

    @Override
    public double length() {
        return 1_000;
    }

    @Override
    public Lie at(final double along) {
        final double from = along - length() / 2;
        final double angle = -from / radius;
        return new Lie(0, along, -from * from / (2 * radius), 0, 0, Math.tan(angle), 0, 10, 10);
    }
}
