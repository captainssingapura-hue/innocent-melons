package melons.innocent.core.driving.balance;

import melons.innocent.core.driving.Course;
import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Driven;
import melons.innocent.core.driving.Facts;
import melons.innocent.core.driving.Going;
import melons.innocent.core.driving.Lie;

/**
 * A motorcycle as the balance engine is handed it and gives it back: the motorcycle as it is described, the road it
 * is kept on, what every driving engine shares of it, its drivetrain, the world's facts, and what this engine keeps.
 *
 * @param bike   the motorcycle
 * @param course the road it is on
 * @param going  where it is, which way it heads, how fast it goes and how far it has rolled
 * @param drive  its drivetrain
 * @param facts  the world's facts at it
 * @param own    what this engine keeps of it
 */
public record Balanced(Bike bike, Course course, Going going, Drive drive, Facts facts, Leant own) implements Driven {

    /** How many centimetres to the metre: what every driving engine shares is in centimetres, this engine in metres. */
    private static final double CM = 100;

    /** Set down at rest and upright on {@code course}, so far {@code along} and {@code aside}, heading along it. */
    public Balanced(final Bike bike, final Course course, final double along, final double aside, final Drive drive,
                    final Facts facts) {
        this(bike, course, new Leant(along, aside).going(course, 0, 0), drive, facts, new Leant(along, aside));
    }

    /** How fast it goes, in metres a second. */
    public double speed() {
        return going.speed() / CM;
    }

    @Override
    public Lie lie() {
        return course.at(own.along());
    }

    /** How far it leans from the road under it, which may fall across: as its balance has it, not as it is drawn. */
    public double leanOnTheRoad() {
        return own.lean() - Math.atan(lie().tilt());
    }

    /** It set on the road's middle where it is, facing along it, upright and still. */
    public Balanced recovered() {
        return recovered(own.along());
    }

    /** It set on the road's middle so far {@code along}, facing along it, upright and still. */
    public Balanced recovered(final double along) {
        final Leant set = new Leant(along, 0);
        return new Balanced(bike, course, set.going(course, 0, going.rolled()), drive, facts, set);
    }

}
