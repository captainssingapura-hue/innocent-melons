package melons.innocent.core.flying;

import java.util.OptionalDouble;

import melons.innocent.core.vehicles.Flown;

/**
 * It climbs and comes down as fast as it is told, and softly onto whatever is under it. Let go, it stays as high as it
 * is.
 */
public record ClimbSpeed() implements UpAndDown {

    /** How hard it is made to rise or sink at the most, in metres a second each second. */
    private static final double HARD = 2.5;
    /** How fast it comes down at the most as it is about to stand, and how much faster for each metre over that. */
    private static final double SOFTLY = 0.45;
    private static final double SOFTER = 0.5;
    /** Slower than this, let go, it is kept as high as it is; how quickly it comes back to that, and how fast. */
    private static final double STOOD = 0.4;
    private static final double SPOT = 0.6;
    private static final double BACK = 2;

    @Override
    public double hurries(final Moment now, final Asked asked) {
        final Flown flown = now.craft().flown();
        final double told = asked.climbs() * (asked.climbs() > 0 ? flown.climbs() : flown.sinks());
        final double up = now.kept().high().isPresent() ? Math.clamp(SPOT * (now.kept().high().getAsDouble() - now
                .moves().at().up()), -BACK, BACK) : told;
        return Math.clamp(now.craft().nimble().rises() * (Math.max(up, -SOFTLY - SOFTER * now.high()) - now.moves()
                .goes().up()), -HARD, HARD);
    }

    @Override
    public Kept keeps(final Moment now, final Asked asked) {
        return now.kept().high(asked.climbs() != 0 ? OptionalDouble.empty() : now.kept().high().isPresent() || Math.abs(
                now.moves().goes().up()) > STOOD ? now.kept().high() : OptionalDouble.of(now.moves().at().up()));
    }
}
