package melons.innocent.core.flying;

import java.util.OptionalDouble;

import melons.innocent.core.motion.Spot;

/**
 * Going fast it points the way it goes: leant to a side, it goes round to it as an aeroplane does, and told to turn as
 * well, it slips by that. Slow, or going back, it turns as fast as it is told and let go keeps pointing as it does.
 */
public record AlongItsPath() implements RoundAbout {

    /** From how fast it begins to, and from how fast on it does so fully, in metres a second. */
    private static final double BEGINS = 8;
    private static final double FULLY = 20;
    /** How quickly it comes round to the way it goes, a second, and for no more than so far off it, in radians. */
    private static final double BACK = 0.8;
    private static final double OFF = 0.6;

    @Override
    public double turns(final Moment now, final Asked asked) {
        final double follows = follows(now);
        final double slow = new TurnSpeed().turns(now, asked);
        if (follows == 0) {
            return slow;
        }
        final Spot over = now.moves().turned().turned(new Spot(0, 1, 0));
        final Spot level = now.level();
        final double leans = now.pull() * over.dot(now.right()) / Math.max(0.2, over.up()) / level.length();
        final double off = Math.clamp(Math.atan2(level.dot(now.right()), level.dot(now.ahead())), -OFF, OFF);
        final double most = now.craft().flown().turns();
        return Math.clamp(slow + follows * (leans + BACK * off), -most, most);
    }

    /** How far it is to point the way it goes, nought to one. */
    private double follows(final Moment now) {
        final double ahead = now.level().dot(now.ahead());
        return Math.clamp((ahead - BEGINS) / (FULLY - BEGINS), 0, 1);
    }

    @Override
    public Kept keeps(final Moment now, final Asked asked) {
        return follows(now) > 0 ? now.kept().heading(OptionalDouble.empty()) : new TurnSpeed().keeps(now, asked);
    }
}
