package melons.innocent.core.offroad;

import melons.innocent.core.free.Body;
import melons.innocent.core.motion.Spot;

/**
 * Two vehicles joined while a tick of them is worked out: struck at once, and each as hard as the other, so that what
 * joins them stays at one spot and lets them turn against each other no way but those it does. For one tick only, and
 * by one thread.
 */
final class Coupled {

    /** How much of what has come apart is put right in a step, and how fast at most, in metres and radians a second. */
    private static final double RIGHT = 0.15;
    private static final double FASTEST = 1.5;
    /** What a turning they are kept from is under, the other way round no turning of its own: as good as nothing. */
    private static final double NONE = 1e-6;
    private final Body ahead;
    private final Body behind;
    private final Coupling by;
    private Spot at;
    private Spot apart;
    private final Turning leaning = new Turning();
    private final Turning swinging = new Turning();
    private final Turning rocking = new Turning();

    /** One way they turn against each other, kept within what it may. */
    private final class Turning {
        private Spot axis = new Spot(0, 0, 0);
        private double room;
        private double wrung;
        private boolean on;

        /** About {@code about}, turned {@code by} so far and let go {@code most} either way. */
        private void begun(final Spot about, final double by, final double most) {
            wrung = 0;
            on = about.length() > NONE;
            axis = on ? about.unit().times(by < 0 ? -1 : 1) : axis;
            room = most - Math.abs(by);
        }

        /** Wrung so that it goes no further than there is room for. */
        private void struck(final double seconds) {
            if (!on) {
                return;
            }
            final double lets = room > 0 ? room / seconds : Math.max(-FASTEST, room * RIGHT / seconds);
            final double turns = behind.spins().minus(ahead.spins()).dot(axis);
            final double all = Math.min(0, wrung + (lets - turns) / (behind.yields(axis) + ahead.yields(axis)));
            wrench(all - wrung);
            wrung = all;
        }

        /** Wrung so that it turns only as puts it right: it is let go no way at all. */
        private void held(final double off, final double seconds) {
            if (on) {
                final double turns = behind.spins().minus(ahead.spins()).dot(axis);
                final double lets = -Math.clamp(off * RIGHT / seconds, -FASTEST, FASTEST);
                wrench((lets - turns) / (behind.yields(axis) + ahead.yields(axis)));
            }
        }

        private void wrench(final double by) {
            behind.wrenched(axis.times(by));
            ahead.wrenched(axis.times(-by));
        }
    }

    Coupled(final Body ahead, final Body behind, final Coupling by) {
        this.ahead = ahead;
        this.behind = behind;
        this.by = by;
    }

    /** A step begun, the two where they are. */
    void begun() {
        final Spot one = ahead.out(by.ahead());
        final Spot other = behind.out(by.behind());
        at = one.plus(other).times(0.5);
        apart = other.minus(one);
        final Spot right = ahead.way(new Spot(1, 0, 0));
        final Spot up = ahead.way(new Spot(0, 1, 0));
        final Spot on = ahead.way(new Spot(0, 0, 1));
        final Spot over = behind.way(new Spot(0, 1, 0));
        final Spot points = behind.way(new Spot(0, 0, 1));
        // the plate leans only as the one it is on does, so what lies on it faces no way to that one's side
        leaning.begun(by.rolls() ? new Spot(0, 0, 0) : over.cross(right), 1, 0);
        leans = over.dot(right);
        swinging.begun(up, Math.atan2(points.dot(right), points.dot(on)), by.swings());
        rocking.begun(right, Math.atan2(over.dot(on), over.dot(up)), by.rocks());
    }

    private double leans;

    /** Both struck: gone over again, for each undoes some of the others. */
    void struck(final double seconds) {
        leaning.held(leans, seconds);
        swinging.struck(seconds);
        rocking.struck(seconds);
        // whatever strikes it anywhere, the one spot goes as fast on both
        final Spot back = apart.times(RIGHT / seconds);
        final Spot wants = (back.length() > FASTEST ? back.times(FASTEST / back.length()) : back).plus(behind.goes(at)
                .minus(ahead.goes(at)));
        final Spot blow = solved(wants);
        ahead.struck(blow, at);
        behind.struck(blow.times(-1), at);
    }

    /** The blow that has the two go as much nearer as {@code wants} says, there where they are joined. */
    private Spot solved(final Spot wants) {
        final Spot one = both(new Spot(1, 0, 0));
        final Spot two = both(new Spot(0, 1, 0));
        final Spot three = both(new Spot(0, 0, 1));
        final Spot past = two.cross(three);
        final double all = one.dot(past);
        return new Spot(wants.dot(past) / all, wants.dot(three.cross(one)) / all, wants.dot(one.cross(two)) / all);
    }

    private Spot both(final Spot blow) {
        return ahead.answers(at, blow).plus(behind.answers(at, blow));
    }
}
