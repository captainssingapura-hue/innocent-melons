package melons.innocent.demos.roads.ride;

import java.util.Locale;
import melons.innocent.core.driving.Pulling;
import melons.innocent.core.driving.balance.Bike;
import melons.innocent.core.driving.rider.Plan;
import melons.innocent.core.driving.rider.Rider;
import melons.innocent.road.sections.MapWorks;

/**
 * A way over a map of roads as a motorcycle rides it, from its first section to its last, as those state themselves;
 * the GLM motorcycle; and a rider who follows a speed planned along it, at 85 in a hundred of the most it could lean.
 *
 * @param map     the roads
 * @param course  the sections gone through, one after another
 * @param works   what carries them
 * @param datum   how high the land's height of nothing is as the roads are told, in centimetres
 * @param fastest how fast the rider goes at most, in km an hour
 */
public record Ridable(MapWorks map, MapWorks.Course course, Works works, double datum, double fastest) {

    /** How many ticks to a second the ride is stepped at: the walks' own. */
    public static final int RATE = 120;
    private static final double KMH = 1 / 3.6;
    private static final double PACE = 0.85;
    private static final double G = 9.81;

    /** Another way over the same roads. */
    Ridable along(final MapWorks.Course other) {
        return new Ridable(map, other, works, datum, fastest);
    }

    /** The road read, once. */
    public Stated.Read read() {
        return new Stated(map, course, datum).read();
    }

    /** The motorcycle as it is ridden. */
    public Bike bike() {
        return new Glm().bike();
    }

    /** How hard its drivetrain could pull, as the rider reckons it: a V twin of 50 kW on a cruiser of 470 kg. */
    public Pulling pulls() {
        return new Pulling(50_000, 470, 0.7, 9, 0.015);
    }

    /** The rider, over the road {@code read}. */
    public Rider rider(final Stated.Read read) {
        return rider(read, bike());
    }

    /** The rider of {@code bike}. */
    Rider rider(final Stated.Read read, final Bike bike) {
        return new Rider(new Plan(bike, read.sampled(), G, pulls(), PACE, fastest * KMH), pulls(), G);
    }

    /** Where {@code along} the road is: the section, how far along it, and what carries it there. */
    public String at(final Stated.Read read, final double along) {
        final Stated.Leg leg = read.at(along);
        final double within = leg.within(along);
        return String.format(Locale.ROOT, "%s, %.0f m along (%s)", leg.section(), within, works.under(leg.section(),
                within));
    }
}
