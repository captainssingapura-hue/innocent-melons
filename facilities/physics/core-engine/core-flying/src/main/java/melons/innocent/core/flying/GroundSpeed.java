package melons.innocent.core.flying;

import java.util.Optional;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Flown;

/**
 * It goes as fast as it is told, the way it is told of its own. Let go it stops, and then stays over that spot. Turned
 * as it goes, it goes round with that and does not slip.
 */
public record GroundSpeed() implements OverGround {

    /** Slower than this, let go, it is kept where it is, in metres a second; and how fast it goes back there. */
    private static final double STOOD = 0.6;
    private static final double BACK = 3;
    /** How much of how quickly it follows is for coming back to its spot, and is for what is not reckoned with. */
    private static final double SPOT = 1.0 / 3;
    private static final double MADE = 0.2;
    /** Off by no more than this it is told what is not reckoned with, which is no more than that. */
    private static final double NEAR = 2;
    private static final double MOST = 1.5;

    @Override
    public Spot hurries(final Moment now, final Asked asked) {
        final Spot goes = now.level();
        final double round = now.round();
        final Spot made = now.right().times(now.kept().makes().across()).plus(now.ahead().times(now.kept().makes()
                .along()));
        return to(now, asked).minus(goes).times(now.craft().nimble().goes()).plus(made).plus(new Spot(round * goes
                .along(), 0, -round * goes.across()));
    }

    /** How fast it is to go. */
    private Spot to(final Moment now, final Asked asked) {
        final Flown flown = now.craft().flown();
        if (now.kept().there().isPresent()) {
            final Spot off = now.kept().there().get().minus(now.moves().at());
            final Spot back = new Spot(off.across(), 0, off.along()).times(now.craft().nimble().goes() * SPOT);
            return back.length() > BACK ? back.unit().times(BACK) : back;
        }
        return now.ahead().times(asked.ahead() * (asked.ahead() > 0 ? flown.ahead() : flown.back())).plus(now.right()
                .times(asked.aside() * flown.aside()));
    }

    @Override
    public Kept keeps(final Moment now, final Asked asked, final double seconds) {
        final boolean let = asked.ahead() == 0 && asked.aside() == 0;
        final Optional<Spot> there = !let ? Optional.empty() : now.kept().there().isPresent() || now.level().length()
                > STOOD ? now.kept().there() : Optional.of(now.moves().at());
        final Spot off = to(now, asked).minus(now.level());
        final Spot makes = now.kept().makes();
        if (off.length() > NEAR) {
            return now.kept().over(there, makes);
        }
        final double quick = now.craft().nimble().goes();
        final Spot more = makes.plus(new Spot(off.dot(now.right()), 0, off.dot(now.ahead())).times(MADE * quick * quick
                * seconds));
        return now.kept().over(there, more.length() > MOST ? more.unit().times(MOST) : more);
    }
}
