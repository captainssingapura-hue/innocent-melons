package melons.innocent.core.vehicles;

import melons.innocent.core.driving.Pulling;

/**
 * What drives a vehicle, as plainly as it can be said: enough to go by where its own engine and gears are not built.
 *
 * @param watts   its most power
 * @param most    how hard it can pull itself along from a stand at most, a second each second
 * @param drag    its drag area, in square metres
 * @param rolling how hard it is to roll, as a share of its weight
 */
public record Power(double watts, double most, double drag, double rolling) {

    /** The plainest drivetrain with this power, for a vehicle as heavy as {@code mass}. */
    public Pulling pulling(final double mass) {
        return new Pulling(watts, mass, drag, most, rolling);
    }
}
