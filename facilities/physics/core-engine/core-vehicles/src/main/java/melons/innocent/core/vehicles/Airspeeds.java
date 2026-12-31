package melons.innocent.core.vehicles;

import java.util.List;

/**
 * How fast an aeroplane goes through the air at what, in metres a second, as heavy as it is.
 *
 * @param stalls  slower than this, its flaps up, it does not fly
 * @param lands   and with them down
 * @param climbs  how fast it climbs best
 * @param cruises how fast it goes from place to place
 * @param never   how fast it is never to go
 * @param sonic   how fast it cruises at the most, as a share of how fast sound goes: high up, sooner than it comes to
 *                the rest
 * @param stops   how far its flaps are down at each place their lever clicks into, of all the way, from the first to
 *                that; none, where they stand anywhere
 */
public record Airspeeds(double stalls, double lands, double climbs, double cruises, double never,
                        double sonic, List<Double> stops) {

    /** One that comes nowhere near as fast as sound. */
    public Airspeeds(final double stalls, final double lands, final double climbs, final double cruises,
                     final double never) {
        this(stalls, lands, climbs, cruises, never, 1, List.of());
    }

    public Airspeeds {
        stops = List.copyOf(stops);
        if (!(lands > 0 && stalls >= lands && climbs > stalls && cruises >= climbs && never > cruises && sonic > 0)) {
            throw new IllegalArgumentException("each is faster than the one before: " + lands + ", " + stalls + ", "
                    + climbs + ", " + cruises + ", " + never);
        }
    }

    /** Those of the same one, its flaps let down no further than lets it fly as slowly as {@code slowest}. */
    public Airspeeds landing(final double slowest) {
        return new Airspeeds(stalls, Math.min(stalls, slowest), climbs, cruises, never, sonic, stops);
    }

    /** Those of the same one so many times as heavy: it has to go faster for its wings to bear that. */
    public Airspeeds heavier(final double times) {
        final double faster = Math.sqrt(times);
        return new Airspeeds(stalls * faster, lands * faster, climbs * faster, Math.max(cruises, climbs * faster),
                never, sonic,
                stops);
    }
}
