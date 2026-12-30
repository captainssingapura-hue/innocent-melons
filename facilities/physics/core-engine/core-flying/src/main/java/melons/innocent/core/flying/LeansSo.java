package melons.innocent.core.flying;

import java.util.Optional;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Flown;

/**
 * It leans as far as it is told, and goes as that takes it. Let go it is level, and only the air slows it down: to
 * stop, it is leant back. Near as fast as it is let go it leans no further that way.
 */
public record LeansSo() implements OverGround {

    @Override
    public Spot hurries(final Moment now, final Asked asked) {
        final Flown flown = now.craft().flown();
        final Spot left = now.left(asked);
        return now.ahead().times(now.pull() * Math.tan(left.along() * flown.leans())).plus(now.right().times(now.pull()
                * Math.tan(left.across() * flown.banks())));
    }

    @Override
    public boolean goesOn() {
        return false;
    }

    @Override
    public Kept keeps(final Moment now, final Asked asked, final double seconds) {
        return now.kept().over(Optional.empty(), new Spot(0, 0, 0));
    }
}
