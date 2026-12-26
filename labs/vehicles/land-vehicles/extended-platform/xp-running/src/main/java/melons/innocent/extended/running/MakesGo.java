package melons.innocent.extended.running;

/**
 * What makes a vehicle go, whatever gearbox is in it, stepped a moment at a time. What it is at a moment is its own
 * kind of {@link Moment}: it goes on from none but those it has given.
 */
public interface MakesGo {

    /** Parked, its engine off. */
    Moment parked();

    /** {@code seconds} on from {@code was}, driven as {@code driver} does, with {@code road} to move. */
    Moment stepped(Moment was, Driver driver, Road road, double seconds);

    /** How fast its wheels turn at {@code speed}, in turns a minute; less than nought going backward. */
    double wheels(double speed);

    /** How fast its propeller shafts turn then. */
    double propeller(double speed);
}
