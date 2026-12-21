package melons.innocent.demos.aotai.ride;

import java.util.Locale;
import melons.innocent.core.driving.Pulling;
import melons.innocent.core.driving.balance.Bike;
import melons.innocent.core.driving.rider.Plan;
import melons.innocent.core.driving.rider.Rider;
import melons.innocent.maps.aotai.road.RidgeRoads;
import melons.innocent.road.sections.MapWorks;

/**
 * The Ao-Tai road as a motorcycle rides it: its one course there and back, from where it comes on at its west end to
 * the top of 拔仙台, where it turns back, and back again, as it states itself; the GLM motorcycle; and a rider who
 * follows a speed planned along it, no faster than 100 km an hour, at 85 in a hundred of the most it could lean.
 *
 * @param datum how high over the sea the land's height of nothing is, in centimetres
 */
public record Ridge(double datum) {

    /** How many ticks to a second the ride is stepped at: the walks' own. */
    public static final int RATE = 120;
    private static final double FASTEST = 100 / 3.6;
    private static final double PACE = 0.85;
    private static final double G = 9.81;

    /** The road read, once. */
    public Stated.Read read() {
        final MapWorks map = new MapWorks(new RidgeRoads().map());
        return new Stated(map, map.courses(RidgeRoads.NAME).getFirst(), datum).read();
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
        return new Rider(new Plan(bike(), read.sampled(), G, pulls(), PACE, FASTEST), pulls(), G);
    }

    /** Where {@code along} the road is: the section, how far along it, and what carries it there. */
    public String at(final Stated.Read read, final double along, final Works under) {
        for (final Stated.Leg leg : read.legs()) {
            if (along <= leg.to()) {
                final double within = leg.within(along);
                return String.format(Locale.ROOT, "%s, %.0f m along (%s)", leg.section(), within, under.under(leg
                        .section(), within));
            }
        }
        return "the road's end";
    }
}
