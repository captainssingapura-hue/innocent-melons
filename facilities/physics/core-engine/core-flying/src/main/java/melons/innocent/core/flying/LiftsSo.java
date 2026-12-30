package melons.innocent.core.flying;

import melons.innocent.core.vehicles.Flown;

import java.util.OptionalDouble;

/**
 * It is lifted harder or less as it is told, and rises and sinks as that takes it. Let go it is just held up: it is
 * kept at no height, and nothing slows it over the ground.
 */
public record LiftsSo() implements UpAndDown {

    /** How quickly it comes to rise as fast as that takes it. */
    private static final double SLOWLY = 0.4;

    @Override
    public double hurries(final Moment now, final Asked asked) {
        final Flown flown = now.craft().flown();
        return SLOWLY * (asked.climbs() * (asked.climbs() > 0 ? flown.climbs() : flown.sinks()) - now.moves().goes()
                .up());
    }

    @Override
    public Kept keeps(final Moment now, final Asked asked) {
        return now.kept().high(OptionalDouble.empty());
    }
}
