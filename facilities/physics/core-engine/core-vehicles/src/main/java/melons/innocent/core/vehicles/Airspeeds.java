package melons.innocent.core.vehicles;

/**
 * How fast an aeroplane goes through the air at what, in metres a second, as heavy as it is.
 *
 * @param stalls  slower than this, its flaps up, it does not fly
 * @param lands   and with them down
 * @param climbs  how fast it climbs best
 * @param cruises how fast it goes from place to place
 * @param never   how fast it is never to go
 */
public record Airspeeds(double stalls, double lands, double climbs, double cruises, double never) {

    public Airspeeds {
        if (!(lands > 0 && stalls >= lands && climbs > stalls && cruises >= climbs && never > cruises)) {
            throw new IllegalArgumentException("each is faster than the one before: " + lands + ", " + stalls + ", "
                    + climbs + ", " + cruises + ", " + never);
        }
    }
}
