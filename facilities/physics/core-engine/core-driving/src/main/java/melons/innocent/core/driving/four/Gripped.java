package melons.innocent.core.driving.four;

import melons.innocent.core.driving.Course;
import melons.innocent.core.driving.Drive;
import melons.innocent.core.driving.Driven;
import melons.innocent.core.driving.Facts;
import melons.innocent.core.driving.Going;
import melons.innocent.core.driving.Lie;

/**
 * A car as the car's engine is handed it and gives it back: the car as it is described, the road it is kept on, what
 * every driving engine shares of it, its drivetrain, the world's facts, and what this engine keeps.
 *
 * @param car    the car
 * @param course the road it is on
 * @param going  where it is, which way it heads, how fast it goes and how far it has rolled
 * @param drive  its drivetrain
 * @param facts  the world's facts at it
 * @param own    what this engine keeps of it
 */
public record Gripped(Car car, Course course, Going going, Drive drive, Facts facts, Held own) implements Driven {

    /** How many centimetres to the metre: what every driving engine shares is in centimetres, this engine in metres. */
    private static final double CM = 100;

    /** Set down at rest on {@code course}, so far {@code along} and {@code aside}, heading along it. */
    public Gripped(final Car car, final Course course, final double along, final double aside, final Drive drive,
                   final Facts facts) {
        this(car, course, new Held(along, aside).going(course, 0, 0), drive, facts, new Held(along, aside));
    }

    /** How fast it goes, in metres a second. */
    public double speed() {
        return going.speed() / CM;
    }

    @Override
    public Lie lie() {
        return course.at(own.along());
    }

    /** How the road slopes under it, its climb's turning over looked at a wheelbase ahead and behind. */
    public Slope slope() {
        return new Slope(course, own.along(), car.wheelbase());
    }

    /** What each wheel carries as it now goes. */
    public Loads loads() {
        return limits().loads(slope(), speed(), own.yaw(), own.pushed());
    }

    /** How far each spring is pressed in as it now goes. */
    public Travel travel() {
        return new Travel(car, loads(), pull());
    }

    /**
     * The most it may now turn to the {@code right}, or the left, as a pull toward the middle of the turn, a second
     * each second: what its steering is told a share of.
     */
    public double most(final boolean right) {
        return limits().most(slope(), speed(), own, right);
    }

    /** How hard the world pulls, a second each second. */
    public double pull() {
        return facts.gravity().pull() / CM;
    }

    /** It set on the road's middle where it is, facing along it, level and still. */
    public Gripped recovered() {
        return recovered(own.along());
    }

    /** It set on the road's middle so far {@code along}, facing along it, level and still. */
    public Gripped recovered(final double along) {
        final Held set = new Held(along, 0);
        return new Gripped(car, course, set.going(course, 0, going.rolled()), drive, facts, set);
    }

    private Limits limits() {
        return new Limits(car, pull());
    }
}
