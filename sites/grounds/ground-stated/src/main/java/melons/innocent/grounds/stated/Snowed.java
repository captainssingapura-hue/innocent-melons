package melons.innocent.grounds.stated;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.climate.Snow;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.real.Settled;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * The snow of a month over a land: where it covers the ground, as deep as it lies at that height and as steep as the
 * ground is. None lies on water.
 *
 * @param clime   what the month comes to; nothing, where none is said
 * @param base    how high over the sea their nothing is, in metres
 * @param raised  how far up the climate is moved, in metres
 * @param settled where snow so deep stays on the ground
 */
record Snowed(Supplier<Optional<Clime>> clime, double base, double raised, Settled settled) {

    /** How deep it is where it matters no more how much deeper: it has long covered the ground, in centimetres. */
    private static final double AMPLE = 30;
    /** How far to either side the land's lie is measured, where it does not know it, centimetres. */
    private static final double ASIDE = 1_500;

    /** Which way the land of {@code heights} faces at a spot, one long. */
    Spot facing(final Heights heights, final double across, final double along) {
        return heights.faces(across, along).orElseGet(() -> new Spot(heights.high(across - ASIDE, along) - heights
                .high(across + ASIDE, along), 2 * ASIDE, heights.high(across, along - ASIDE) - heights.high(across,
                along + ASIDE)).unit());
    }

    /** Whether it covers the ground of {@code heights} at a spot so high, in centimetres, that faces so much upward. */
    boolean covers(final Heights heights, final double across, final double along, final double high,
                   final double upward) {
        final Optional<Snow> snow = clime.get().map(Clime::snow);
        if (snow.isEmpty()) {
            return false;
        }
        final double metres = base + high / 100 - raised;
        if (snow.get().at(metres + Settled.HIGHER) == 0) {
            return false;
        }
        final double lies = snow.get().at(snow.get().at(metres - Settled.HIGHER) >= AMPLE ? metres : metres + settled
                .higher(across, along, facing(heights, across, along)));
        return lies > 0 && settled.covers(across, along, lies, upward, heights::high) && !heights.wet(across, along,
                high, upward);
    }
}
