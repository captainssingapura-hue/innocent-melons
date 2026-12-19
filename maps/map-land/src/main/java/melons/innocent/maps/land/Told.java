package melons.innocent.maps.land;

import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.Base;

import java.util.Locale;
import java.util.Optional;

/**
 * What is said of a spot of a base: how high it is over the sea, how steep, what covers it, and where on the Earth it
 * is if it is a place of the Earth.
 *
 * @param base the base
 */
record Told(Base base) {

    private static final double METRE = 100;

    /** What is said of the spot so many metres east and north of the middle: nothing, over the map's edge. */
    Optional<String> of(final double east, final double north) {
        final Relief land = base.natural();
        final double x = east * METRE;
        final double z = north * METRE;
        if (Math.abs(x) > land.side() / 2 || Math.abs(z) > land.deep() / 2) {
            return Optional.empty();
        }
        final double half = land.apart() / 2;
        final double rise = Math.hypot(land.high(x + half, z) - land.high(x - half, z), land.high(x, z + half)
                - land.high(x, z - half)) / land.apart();
        final Ground cover = land.cover(land.high(x, z), 1 / Math.sqrt(1 + rise * rise));
        final String said = String.format(Locale.ROOT, "%,.0f m   ·   %.0f° steep   ·   %s", (land.high(x, z)
                + base.called().datum()) / METRE, Math.toDegrees(Math.atan(rise)), cover.name().toLowerCase(
                Locale.ROOT));
        return Optional.of(said + base.over().apply(land::high).onEarth(x, z).map(earth -> String.format(Locale.ROOT,
                "   ·   %.4f° N  %.4f° E", earth[0], earth[1])).orElse(""));
    }
}
