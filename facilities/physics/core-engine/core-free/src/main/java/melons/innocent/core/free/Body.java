package melons.innocent.core.free;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;

/**
 * Whatever is free to go and turn any way, as one body while a tick of it is worked out: pushed at any spot of it,
 * pushed all it is for a step, and moved on. For one tick only, and by one thread.
 */
public final class Body {

    private final double mass;
    private final Spot turning;
    private Spot at;
    private Turn turned;
    private Spot goes;
    private Spot spins;
    private Spot push = new Spot(0, 0, 0);
    private Spot twist = new Spot(0, 0, 0);

    /** As heavy as {@code mass}, and as hard to turn about each of its own ways as {@code turning} says. */
    public Body(final double mass, final Spot turning, final Moves moves) {
        this.mass = mass;
        this.turning = turning;
        this.at = moves.at();
        this.turned = moves.turned();
        this.goes = moves.goes();
        this.spins = moves.spins();
    }

    public Moves moves() {
        return new Moves(at, turned, goes, spins);
    }

    public Spot goes() {
        return goes;
    }

    public Spot spins() {
        return spins;
    }

    /** A spot of the vehicle, from its middle, as it is in the world. */
    public Spot out(final Spot own) {
        return at.plus(turned.turned(own));
    }

    /** A way of the vehicle's own, in the world. */
    public Spot way(final Spot own) {
        return turned.turned(own);
    }

    /** How fast the vehicle goes at a spot of the world. */
    public Spot goes(final Spot where) {
        return goes.plus(spins.cross(where.minus(at)));
    }

    /** Pushed with {@code force} at a spot of the world, till the step ends. */
    public void pushed(final Spot force, final Spot where) {
        push = push.plus(force);
        twist = twist.plus(where.minus(at).cross(force));
    }

    /** Turned with {@code by}, in newton metres about the line that lies along, till the step ends. */
    public void wrung(final Spot by) {
        twist = twist.plus(by);
    }

    /** Pushed at its middle. */
    public void pushed(final Spot force) {
        push = push.plus(force);
    }

    /** What all it was pushed with since the last step does to how it goes and turns, in {@code seconds}. */
    public void hastened(final double seconds) {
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
    public double gives(final Spot where, final Spot way) {
        final Spot from = where.minus(at);
        return 1 / mass + spun(from.cross(way)).cross(from).dot(way);
    }

    /** How much faster it goes at a spot, and which way, struck there with {@code blow}. */
    public Spot answers(final Spot where, final Spot blow) {
        final Spot from = where.minus(at);
        return blow.times(1 / mass).plus(spun(from.cross(blow)).cross(from));
    }

    /** How much faster it turns about {@code axis}, for each newton metre second it is wrung with about that. */
    public double yields(final Spot axis) {
        return spun(axis).dot(axis);
    }

    /** Wrung with {@code by}, in newton metre seconds: at once. */
    public void wrenched(final Spot by) {
        spins = spins.plus(spun(by));
    }

    private Spot spun(final Spot twist) {
        return turned.turned(eased(turned.back().turned(twist)));
    }

    /** It going so much faster, all of it alike: as whoever goes along with something else sees it. */
    public void seen(final Spot faster) {
        goes = goes.plus(faster);
    }

    /** Struck at a spot with {@code blow}, in newton seconds: at once. */
    public void struck(final Spot blow, final Spot where) {
        goes = goes.plus(blow.times(1 / mass));
        spins = spins.plus(spun(where.minus(at).cross(blow)));
    }

    /** Gone on for {@code seconds} as fast as {@code by} on the way, and turned as it turns. */
    public void moved(final Spot by, final double seconds) {
        at = at.plus(by.times(seconds));
        final double turns = spins.length();
        if (turns > 0) {
            turned = turned.then(new Turn(spins, turns * seconds));
        }
    }
}
