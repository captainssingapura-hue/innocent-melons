package melons.innocent.core.offroad;

import melons.innocent.core.free.Body;
import melons.innocent.core.free.Round;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.touch.Hold;

import java.util.Optional;

/**
 * One wheel while a tick is worked out: pushed up by what is under it, down by its spring, holding with its tyre and
 * turned by what drives and brakes it. For one tick only, and by one thread.
 */
final class Rolling {

    /** How far a tyre is wound up, in metres, when it slips all it can: what makes it follow a turn a little late. */
    private static final double WINDS = 0.3;
    /** How well a tyre at a stand is damped, in newton seconds a metre, and the speed at which that has gone. */
    private static final double SETTLES = 2_000;
    private static final double SETTLED = 2;
    /** How little and how much of its usual hold it has left under a load that is not its usual one. */
    private static final double FADED = 0.5;
    private static final double FRESH = 1.15;
    /** How far of its way up its spring goes before the stop begins, and how much stiffer that is than the spring. */
    private static final double STOP = 0.8;
    private static final double STIFFER = 8;
    /** How much harder it rolls for each metre it has sunk, as a share of its radius. */
    private static final double SUNK = 0.7;
    /** How near to all it holds a tyre is steered to. */
    private static final double NEARLY = 0.97;

    private final Corner corner;
    private final Curve curve;
    private final Hold hold;
    private final double grip;
    private double up;
    private double rising;
    private double spins;
    private double round;
    private double along;
    private double aside;
    private double load;
    private double slides;
    private double lifted;
    private double pulls;
    private double slip;
    private Spot faces = new Spot(0, 1, 0);

    /** As {@code wheel} left it, on what holds so, its tyre holding {@code grip} on dry asphalt. */
    Rolling(final Corner corner, final Wheel wheel, final Hold hold, final double grip) {
        this.corner = corner;
        this.hold = hold;
        this.curve = new Curve(hold);
        this.grip = grip;
        this.up = wheel.up();
        this.rising = wheel.rising();
        this.spins = wheel.spins();
        this.round = wheel.round();
        this.along = wheel.along();
        this.aside = wheel.aside();
        this.load = wheel.load();
    }

    Wheel wheel() {
        return new Wheel(up, rising, spins, round, along, aside, load, slides, hold);
    }

    Corner corner() {
        return corner;
    }

    double up() {
        return up;
    }

    double rising() {
        return rising;
    }

    /** How hard what is under it pushes it up along its spring, as it was last found. */
    double lifted() {
        return lifted;
    }

    double spins() {
        return spins;
    }

    /** How hard its tyre pushes the vehicle ahead, which holds the wheel back, as it was last found. */
    double pulls() {
        return pulls;
    }

    /** How hard it is to roll, in newton metres. */
    double rolls() {
        final double sunk = hold.sinks() * load / corner.flat() / 1_000_000;
        return (hold.rolling() + SUNK * sunk / corner.radius()) * load * corner.radius();
    }

    /** How much its tyre slips along, of what it slips at the most it holds, as it was last found: braking below. */
    double slip() {
        return slip;
    }

    /** And how much it slips aside, of what it does at the most it holds. */
    double drift() {
        return aside / WINDS / (curve.aside() * corner.drifts());
    }

    /** How hard its tyre holds at the most, in newtons, on what it was last found on. */
    double holds() {
        return grip * hold.grip() * load;
    }

    /** Which way what it is on faces, as it was last found; up, till it is on anything. */
    Spot faces() {
        return faces;
    }

    /**
     * How far askew to the way it goes it has to point for its tyre to push {@code push} to its right, as the sine of
     * that; as far as is any use, where it cannot; not at all, on nothing.
     */
    double askew(final double push) {
        final double most = grip * hold.grip() * load;
        return most > 0 ? curve.aside() * corner.drifts() * curve.slips(Math.clamp(push / most, -NEARLY, NEARLY)) : 0;
    }

    /** Where its middle is, from the vehicle's. */
    Spot at() {
        return corner.at().plus(new Spot(0, up, 0));
    }

    /**
     * What is under it pushes it and holds it, for a step of {@code seconds}, it steered {@code by} so much and what it
     * is on tilting up so far for each metre to the right.
     */
    void stood(final Body body, final Round about, final double by, final double tilts, final double seconds) {
        final Spot middle = body.out(at());
        final Spot axle = body.way(new Spot(Math.cos(by), tilts, -Math.sin(by)).unit());
        final Optional<Ground> under = new Ground.Under(middle, axle, corner.round(), corner.width(), corner
                .rounded(), about.near(middle, corner.round())).ground();
        load = 0;
        lifted = 0;
        pulls = 0;
        slides = 0;
        if (under.isEmpty()) {
            along = 0;
            aside = 0;
            slip = 0;
            return;
        }
        final Ground on = under.get();
        faces = on.out();
        final Spot over = body.way(new Spot(0, 1, 0));
        final Spot goes = body.goes(on.at()).plus(over.times(rising));
        final double sinks = hold.sinks() / 1_000_000 / corner.flat();
        load = Math.max(0, corner.stiff() / (1 + corner.stiff() * sinks) * on.pressed() - corner.tyreDamped() * goes
                .dot(on.out()));
        lifted = load * on.out().dot(over);
        // what goes along its spring the spring hands on; the rest its arms do
        body.pushed(on.out().times(load).minus(over.times(lifted)), on.at());
        final Spot points = axle.cross(on.out());
        if (points.length() > 1e-6) {
            held(body, on, points.unit(), goes, seconds);
        }
    }

    /** The tyre holding, pointing along {@code ahead} on what it is on, which goes by it at {@code goes}. */
    private void held(final Body body, final Ground on, final Spot ahead, final Spot goes, final double seconds) {
        final Spot right = on.out().cross(ahead);
        final double going = goes.dot(ahead);
        final double across = goes.dot(right);
        final double turning = spins * corner.radius();
        final double past = Math.max(Math.abs(going), Math.max(Math.abs(turning), Math.abs(across)));
        // wound up by what it slips and let go by what it rolls: standing, it is a spring that stays where it is
        final double kept = 1 + past * seconds / WINDS;
        along = (along + (turning - going) * seconds) / kept;
        aside = (aside - across * seconds) / kept;
        slip = along / WINDS / curve.along();
        final double drift = drift();
        final double much = Math.hypot(slip, drift);
        slides = much;
        final double most = grip * hold.grip() * load * Math.clamp(1 - hold.fades() * (load / corner.usual() - 1),
                FADED, FRESH);
        final double share = much > 0 ? most * curve.holds(much) / much : 0;
        final double settles = SETTLES * Math.max(0, 1 - past / SETTLED);
        double drives = share * slip + settles * (turning - going);
        double holds = share * drift - settles * across;
        final double all = Math.hypot(drives, holds);
        if (all > most) {
            drives *= most / all;
            holds *= most / all;
        }
        pulls = drives;
        body.pushed(ahead.times(drives).plus(right.times(holds)), on.at());
    }

    /** Its spring pushing the vehicle up and it down, for a step of {@code seconds}, as {@link #spring} has it. */
    void sprung(final Body body, final double opposite, final double going, final double seconds) {
        final double spring = spring(opposite, going);
        moved(body, spring, (lifted - spring) / corner.heavy(), seconds);
    }

    /** How hard its spring pushes, the wheel opposite being up so far and {@code going} up so fast. */
    double spring(final double opposite, final double going) {
        final double together = (up + opposite) / 2;
        final double tilted = (up - opposite) / 2 * corner.tilting();
        final double moving = (rising + going) / 2 + (rising - going) / 2 * corner.tilting();
        final double past = Math.max(0, up - STOP * corner.up());
        return Math.max(0, corner.usual() + corner.rate() * (together + tilted + STIFFER * past)) + corner.damped()
                .held(moving) + corner.bar() * (up - opposite);
    }

    /**
     * On a beam that rocks about its middle, for a step of {@code seconds}, the wheel opposite being pushed up by
     * {@code opposite}: the beam hands on what pushes both, half on either side, and where they are pushed unlike it
     * rocks, the vehicle none the wiser till it comes to its stops.
     */
    void rocked(final Body body, final double opposite, final double seconds) {
        moved(body, (lifted + opposite) / 2, (lifted - opposite) / 2 / corner.heavy(), seconds);
    }

    /**
     * The vehicle pushed up by {@code hands}, and the wheel gathering {@code over} a second, in metres a second,
     * between the ends of its way.
     */
    void moved(final Body body, final double hands, final double over, final double seconds) {
        rising += over * seconds;
        final double next = up + rising * seconds;
        double stopped = 0;
        if (next > corner.up() && rising > 0 || next < -corner.down() && rising < 0) {
            // at the end of its way: what it still had is the vehicle's
            stopped = (corner.heavy() + corner.beam()) * rising / seconds;
            rising = 0;
        }
        up += rising * seconds;
        body.pushed(body.way(new Spot(0, hands + stopped, 0)), body.out(at()));
    }

    /** Turned by {@code drive} and held back by {@code brake}, both in newton metres, for {@code seconds}. */
    void turned(final double drive, final double brake, final double seconds) {
        spins += (drive - pulls * corner.radius()) / corner.turning() * seconds;
        final double back = (brake + rolls()) / corner.turning() * seconds;
        spins = Math.signum(spins) * Math.max(0, Math.abs(spins) - back);
        round += spins * seconds;
    }

    /** So far up, and going up so fast: where what it is on has it. */
    void put(final double high, final double fast) {
        up = high;
        rising = fast;
    }

    /** Turned {@code by} so much faster at once. */
    void joined(final double by) {
        spins += by;
    }
}
