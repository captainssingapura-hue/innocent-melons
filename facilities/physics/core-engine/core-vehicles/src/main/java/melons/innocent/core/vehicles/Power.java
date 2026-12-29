package melons.innocent.core.vehicles;

import melons.innocent.core.driving.Pulling;

/**
 * What drives a vehicle, as plainly as it can be said: enough to go by where its own engine and gears are not built.
 *
 * @param watts   its most power
 * @param most    how hard it can pull itself along from a stand at most, a second each second
 * @param drag    its drag area, in square metres
 * @param rolling how hard it is to roll, as a share of its weight
 * @param fastest how fast it is let go, or its gears let it, in metres a second; without end, where only the air stops
 *                it
 */
public record Power(double watts, double most, double drag, double rolling, double fastest) {

    public Power {
        if (!(fastest > 0)) {
            throw new IllegalArgumentException("what is driven goes: " + fastest);
        }
    }

    /** One that nothing but the air stops going faster. */
    public Power(final double watts, final double most, final double drag, final double rolling) {
        this(watts, most, drag, rolling, Double.POSITIVE_INFINITY);
    }

    /** The same, let go no faster than that. */
    public Power upTo(final double speed) {
        return new Power(watts, most, drag, rolling, speed);
    }

    /** The plainest drivetrain with this power, for a vehicle as heavy as {@code mass}. */
    public Pulling pulling(final double mass) {
        return new Pulling(watts, mass, drag, most, rolling);
    }
}
