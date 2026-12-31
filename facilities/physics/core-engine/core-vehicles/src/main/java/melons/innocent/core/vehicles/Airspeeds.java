package melons.innocent.core.vehicles;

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
 */
public record Airspeeds(double stalls, double lands, double climbs, double cruises, double never,
                        double sonic) {

    /** One that comes nowhere near as fast as sound. */
    public Airspeeds(final double stalls, final double lands, final double climbs, final double cruises,
                     final double never) {
        this(stalls, lands, climbs, cruises, never, 1);
    }

    public Airspeeds {
        if (!(lands > 0 && stalls >= lands && climbs > stalls && cruises >= climbs && never > cruises && sonic > 0)) {
            throw new IllegalArgumentException("each is faster than the one before: " + lands + ", " + stalls + ", "
                    + climbs + ", " + cruises + ", " + never);
        }
    }
}
