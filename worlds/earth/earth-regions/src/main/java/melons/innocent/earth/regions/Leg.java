package melons.innocent.earth.regions;

import melons.innocent.earth.globe.Spot;

/**
 * A straight piece of a border as it is drawn, on ground near enough to flat for the little it is of the Earth.
 *
 * @param from where it begins
 * @param to   where it ends
 */
record Leg(Spot from, Spot to) {

    private static final double DEGREE = Math.toRadians(1) * Spot.RADIUS_KM;

    private double narrow() {
        return Math.cos(Math.toRadians((from.north() + to.north()) / 2));
    }

    private double east() {
        return (to.east() - from.east()) * narrow() * DEGREE;
    }

    private double north() {
        return (to.north() - from.north()) * DEGREE;
    }

    /** How long it is, in kilometres. */
    double km() {
        return Math.hypot(east(), north());
    }

    /** How much of the way along it is nearest to a spot. */
    double along(final Spot spot) {
        final double east = (spot.east() - from.east()) * narrow() * DEGREE;
        final double north = (spot.north() - from.north()) * DEGREE;
        return km() == 0 ? 0 : Math.clamp((east * east() + north * north()) / (km() * km()), 0, 1);
    }

    /** How far a spot is from it, in kilometres. */
    double off(final Spot spot) {
        final Spot nearest = at(along(spot));
        return Math.hypot((spot.east() - nearest.east()) * narrow(), spot.north() - nearest.north()) * DEGREE;
    }

    /** The spot so many kilometres to the left of another, as one goes along it. */
    Spot left(final Spot spot, final double kilometres) {
        final double share = km() == 0 ? 0 : kilometres / km() / DEGREE;
        return new Spot(spot.north() + east() * share, spot.east() - north() * share / narrow());
    }

    /** The spot so much of the way along it. */
    Spot at(final double share) {
        return new Spot(from.north() + share * (to.north() - from.north()), from.east() + share * (to.east() - from
                .east()));
    }
}
