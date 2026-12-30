package melons.innocent.core.flying;

import java.util.OptionalDouble;

import melons.innocent.core.vehicles.Flown;

/**
 * It turns about as fast as it is told, but no faster going fast than it can lean for. Let go, it keeps pointing as it
 * does.
 */
public record TurnSpeed() implements RoundAbout {

    /** How much of how far it may lean it leans for a turn. */
    private static final double LEANS = 0.75;
    /** Slower than this, let go, it is kept pointing as it is; and how quickly it comes back to that. */
    private static final double STOOD = 0.04;
    private static final double BACK = 1.2;

    @Override
    public double turns(final Moment now, final Asked asked) {
        final Flown flown = now.craft().flown();
        final double most = Math.min(flown.turns(), now.pull() * Math.tan(LEANS * flown.banks()) / Math.max(1e-3, now
                .level().length()));
        if (now.kept().heading().isPresent()) {
            return Math.clamp(BACK * Math.IEEEremainder(now.kept().heading().getAsDouble() - now.heading(), 2
                    * Math.PI), -most, most);
        }
        return asked.turns() * most;
    }

    @Override
    public Kept keeps(final Moment now, final Asked asked) {
        return now.kept().heading(asked.turns() != 0 ? OptionalDouble.empty() : now.kept().heading().isPresent()
                || Math.abs(now.round()) > STOOD ? now.kept().heading() : OptionalDouble.of(now
                        .heading()));
    }
}
