package melons.innocent.maps.aotai.road.finding;

import melons.innocent.grounds.core.Relief;
import melons.innocent.maps.aotai.AoTai;
import melons.innocent.maps.land.Profile;

/**
 * The ridge as whoever looks for a line on it asks: how high the land is at a place, and where that is by the crest. In
 * metres, east and north of the map's middle, and over the sea.
 *
 * @param land  the land
 * @param datum how high over the sea its height of nothing is, in centimetres
 * @param crest the ridge's crest, from its west end to its east
 */
record Country(Relief land, double datum, Profile crest) {

    private static final double METRE = 100;

    Country(final AoTai ridge) {
        this(ridge.chart().base().natural(), ridge.chart().base().called().datum(), ridge.crest());
    }

    /**
     * A place by the crest.
     *
     * @param along how far along it the nearest place of it is
     * @param off   how far from that it is, above nothing to the north of whoever goes east, below to the south
     */
    record Near(double along, double off) {
    }

    /** How high the land is. */
    double ground(final double x, final double z) {
        return (land.high(x * METRE, z * METRE) + datum) / METRE;
    }

    Near near(final double x, final double z) {
        final var stops = crest.stops();
        double best = Double.POSITIVE_INFINITY;
        int nearest = 0;
        for (int k = 0; k < stops.size(); k++) {
            final double dx = stops.get(k).at().x() - x;
            final double dz = stops.get(k).at().z() - z;
            if (dx * dx + dz * dz < best) {
                best = dx * dx + dz * dz;
                nearest = k;
            }
        }
        final var at = stops.get(nearest).at();
        final var before = stops.get(Math.max(0, nearest - 1)).at();
        final var after = stops.get(Math.min(stops.size() - 1, nearest + 1)).at();
        final double left = (after.x() - before.x()) * (z - at.z()) - (after.z() - before.z()) * (x - at.x());
        return new Near(stops.get(nearest).gone(), left < 0 ? -Math.sqrt(best) : Math.sqrt(best));
    }
}
