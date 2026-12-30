package melons.innocent.core.flying;

import java.util.Optional;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Flown;

/**
 * It gathers speed the way it is told, as hard as it is told, and let go it keeps going as it does, whichever way it
 * points. Let go when it hardly goes, it stands still over that spot.
 */
public record KeepsGoing() implements OverGround {

    /** Slower than this, let go, it is stopped, in metres a second. */
    private static final double SLOW = 1.5;
    /** How hard it gathers speed, of how hard it could leant as far as it may. */
    private static final double HARD = 0.8;
    /** How far what it is kept going at may be from how it goes, in metres a second. */
    private static final double OFF = 6;

    @Override
    public Spot hurries(final Moment now, final Asked asked) {
        if (stops(now, asked)) {
            return new GroundSpeed().hurries(now, new Asked());
        }
        return now.kept().goes().map(goes -> goes.minus(now.level()).times(now.craft().nimble().goes())).orElse(new
                Spot(0, 0, 0)).plus(gathers(now, asked));
    }

    private boolean stops(final Moment now, final Asked asked) {
        return asked.ahead() == 0 && asked.aside() == 0 && (now.kept().there().isPresent() || now.level().length()
                < SLOW);
    }

    private Spot gathers(final Moment now, final Asked asked) {
        final double hard = HARD * now.pull();
        final Spot left = now.left(asked);
        return now.ahead().times(left.along() * hard * Math.tan(now.craft().flown().leans())).plus(now.right().times(
                left.across() * hard * Math.tan(now.craft().flown().banks())));
    }

    @Override
    public Kept keeps(final Moment now, final Asked asked, final double seconds) {
        if (stops(now, asked)) {
            return new GroundSpeed().keeps(now, new Asked(), seconds);
        }
        final Spot level = now.level();
        final Spot told = now.kept().goes().orElse(level).plus(gathers(now, asked).times(seconds));
        final Spot off = within(now, told).minus(level);
        return now.kept().over(Optional.empty(), now.kept().makes()).going(off.length() > OFF ? level.plus(off.unit()
                .times(OFF)) : level.plus(off));
    }

    /** {@code goes}, no faster than it is let go. */
    private Spot within(final Moment now, final Spot goes) {
        final Flown flown = now.craft().flown();
        return now.ahead().times(Math.clamp(goes.dot(now.ahead()), -flown.back(), flown.ahead())).plus(now.right()
                .times(Math.clamp(goes.dot(now.right()), -flown.aside(), flown.aside())));
    }
}
