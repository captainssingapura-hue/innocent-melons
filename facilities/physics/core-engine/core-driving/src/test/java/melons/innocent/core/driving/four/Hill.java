package melons.innocent.core.driving.four;

import melons.innocent.core.driving.Course;
import melons.innocent.core.driving.Lie;

/**
 * A straight road along the world climbing evenly, a kilometre long and 20 m wide, and falling evenly across to the
 * right.
 *
 * @param climb how much it rises for a metre along: below nought going down
 * @param tilt  how much it falls for a metre to the right
 */
record Hill(double climb, double tilt) implements Course {

    @Override
    public double length() {
        return 1_000;
    }

    @Override
    public Lie at(final double along) {
        return new Lie(0, along, along * climb, 0, 0, climb, tilt, 10, 10);
    }
}
