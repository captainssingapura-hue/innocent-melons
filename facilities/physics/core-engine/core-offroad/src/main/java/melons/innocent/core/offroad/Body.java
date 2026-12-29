package melons.innocent.core.offroad;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;

/**
 * A vehicle as one body while a tick of it is worked out: pushed at any spot of it, pushed all it is for a step, and
 * moved on. For one tick only, and by one thread.
 */
final class Body {

    private final double mass;
    private final Spot turning;
    private Spot at;
    private Turn turned;
    private Spot goes;
    private Spot spins;
    private Spot push = new Spot(0, 0, 0);
    private Spot twist = new Spot(0, 0, 0);

    Body(final Build build, final Moves moves) {
        this.mass = build.mass();
        this.turning = build.turning();
        this.at = moves.at();
        this.turned = moves.turned();
        this.goes = moves.goes();
        this.spins = moves.spins();
    }

    Moves moves() {
        return new Moves(at, turned, goes, spins);
    }

    Spot goes() {
        return goes;
    }

    Spot spins() {
        return spins;
    }

    /** A spot of the vehicle, from its middle, as it is in the world. */
    Spot out(final Spot own) {
        return at.plus(turned.turned(own));
    }

    /** A way of the vehicle's own, in the world. */
    Spot way(final Spot own) {
        return turned.turned(own);
    }

    /** How fast the vehicle goes at a spot of the world. */
    Spot goes(final Spot where) {
        return goes.plus(spins.cross(where.minus(at)));
    }

    /** Pushed with {@code force} at a spot of the world, till the step ends. */
    void pushed(final Spot force, final Spot where) {
        push = push.plus(force);
        twist = twist.plus(where.minus(at).cross(force));
    }

    /** Turned with {@code by}, in newton metres about the line that lies along, till the step ends. */
    void wrung(final Spot by) {
        twist = twist.plus(by);
    }

    /** Pushed at its middle. */
    void pushed(final Spot force) {
        push = push.plus(force);
    }

    /** What all it was pushed with since the last step does to how it goes and turns, in {@code seconds}. */
    void hastened(final double seconds) {
        goes = goes.plus(push.times(seconds / mass));
        // turned about its own three lines, of which each is as heavy to turn as it is
        final Spot own = turned.back().turned(spins);
        final Spot turns = new Spot(turning.across() * own.across(), turning.up() * own.up(), turning.along() * own
                .along());
        final Spot twisted = turned.back().turned(twist).minus(own.cross(turns));
        spins = turned.turned(own.plus(eased(twisted).times(seconds)));
        push = new Spot(0, 0, 0);
        twist = new Spot(0, 0, 0);
    }

    private Spot eased(final Spot own) {
        return new Spot(own.across() / turning.across(), own.up() / turning.up(), own.along() / turning.along());
    }

    /** How much faster it goes along {@code way} at a spot, for each newton second it is struck with there that way. */
    double gives(final Spot where, final Spot way) {
        final Spot from = where.minus(at);
        return 1 / mass + spun(from.cross(way)).cross(from).dot(way);
    }

    /** How much faster it goes at a spot, and which way, struck there with {@code blow}. */
    Spot answers(final Spot where, final Spot blow) {
        final Spot from = where.minus(at);
        return blow.times(1 / mass).plus(spun(from.cross(blow)).cross(from));
    }

    /** How much faster it turns about {@code axis}, for each newton metre second it is wrung with about that. */
    double yields(final Spot axis) {
        return spun(axis).dot(axis);
    }

    /** Wrung with {@code by}, in newton metre seconds: at once. */
    void wrenched(final Spot by) {
        spins = spins.plus(spun(by));
    }

    private Spot spun(final Spot twist) {
        return turned.turned(eased(turned.back().turned(twist)));
    }

    /** Struck at a spot with {@code blow}, in newton seconds: at once. */
    void struck(final Spot blow, final Spot where) {
        goes = goes.plus(blow.times(1 / mass));
        spins = spins.plus(spun(where.minus(at).cross(blow)));
    }

    /** Gone on for {@code seconds} as fast as {@code by} on the way, and turned as it turns. */
    void moved(final Spot by, final double seconds) {
        at = at.plus(by.times(seconds));
        final double turns = spins.length();
        if (turns > 0) {
            turned = turned.then(new Turn(spins, turns * seconds));
        }
    }
}
