package melons.innocent.figures.posed;

import com.example.fxsuite.life.body.Dof;
import com.example.fxsuite.life.body.Gait;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Pose;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.Rot;
import com.example.fxsuite.life.body.V3;
import com.example.fxsuite.life.body.Walker;

import java.util.List;

/**
 * A simple gait for a Life figure: every joint, its legs too, straight from the body shop's gait at a point of its
 * stride and a speed, and the whole figure set as high as puts its sole on its ground. It is a stand-in until
 * each figure and each way of going are worked out together: <b>its feet are not planted</b>. They go as the gait
 * swings them, the body carried on by however far it has gone, so a foot down slips over the ground, as little as
 * the gait's own stride for the speed lets it ({@link #turns}). It stands on a foot the gait has down; in a
 * run's flight it is off the ground as high as its fall would bring it.
 *
 * <p>It is set on the foot the gait has down, on the lower ground where both are; then a leg whose foot would be in
 * its ground, on higher ground or swinging low over it, is folded at hip and knee to bring its ankle up by as
 * much, its foot keeping the slope the gait gives it, as the walks' bot folds a leg on a step. The figure's frame:
 * across to its right, up, ahead; the ground under its middle at height nothing.
 *
 * <p>How many turns of its stride a distance is, at a speed, is the body shop's own: as many as its feet, down,
 * carry it that far ({@link Walker#cadence}), worked out once for every 10 cm a second when it is made.
 */
public final class Strolling {

    /** Every how many centimetres a second the stride is worked out, and up to what speed. */
    private static final double EVERY = 10;
    private static final int FASTEST = 80;
    /** Slower than this, the figure's stride is taken as at this: a step is fading in from standing. */
    private static final double SLOWEST = 50;
    /** How fast things fall, in centimetres a second each second. */
    private static final double GRAVITY = 981;
    /** How far a sole may be in its ground before its leg is folded to bring it out. */
    private static final double CLEAR = 0.3;
    /** How much higher ground under a foot is folded for, at the most; and how nearly straight a leg may be. */
    private static final double HIGHEST = 45;
    private static final double STRAIGHT = 0.995;
    /** Of the points a foot meets the ground by, which is its heel: the first of each foot's five. */
    private static final int HEEL = 0;
    private static final int EACH = 5;

    private final Built built;
    private final double[] perCentimetre = new double[FASTEST + 1];

    /** The simple gait of {@code built}'s figure, its stride for every speed worked out now. */
    public Strolling(final Built built) {
        this.built = built;
        final Walker walker = new Walker(built.proportions());
        for (int at = 1; at <= FASTEST; at++) {
            perCentimetre[at] = walker.cadence(at * EVERY) / (at * EVERY);
        }
        perCentimetre[0] = perCentimetre[1];
    }

    /** How many turns of its stride going {@code distance} centimetres at {@code speed} centimetres a second is. */
    public double turns(final double distance, final double speed) {
        final double at = Math.max(SLOWEST, Math.min(FASTEST * EVERY, speed)) / EVERY;
        final int below = (int) Math.floor(at);
        final int above = Math.min(FASTEST, below + 1);
        final double share = at - below;
        return distance * (perCentimetre[below] + (perCentimetre[above] - perCentimetre[below]) * share);
    }

    /**
     * The figure {@code stride} turns through its stride, going {@code speed} centimetres a second, the ground under
     * its left foot {@code left} and under its right foot {@code right} centimetres higher than under its middle.
     */
    public Rig of(final double stride, final double speed, final double left, final double right) {
        final Pose gait = Gait.at(stride, speed, 0, false);
        final Rig free = new Rig(built.proportions(), gait, false);
        final boolean leftDown = down(stride, speed, true);
        final boolean rightDown = down(stride, speed, false);
        final double soleLeft = low(free, true) - left;
        final double soleRight = low(free, false) - right;
        // set on the foot the gait has down, the one on the lower ground of two; in a run's flight, off the ground
        final boolean onLeft = leftDown && (!rightDown || left <= right);
        final double lift = leftDown || rightDown ? -(onLeft ? soleLeft : soleRight)
                : flown(stride, speed) - Math.min(soleLeft, soleRight);
        final Pose set = gait.rooted(gait.root().plus(new V3(0, lift, 0)));
        final Rig stood = new Rig(built.proportions(), set, false);
        // a leg whose foot would be in its ground, on higher ground or swinging low, folded to bring it out
        final double inLeft = low(stood, true) - left;
        final double inRight = low(stood, false) - right;
        Pose pose = set;
        if (inLeft < -CLEAR) {
            pose = folded(pose, stood, true, Math.min(HIGHEST, -inLeft));
        }
        if (inRight < -CLEAR) {
            pose = folded(pose, stood, false, Math.min(HIGHEST, -inRight));
        }
        return pose == set ? stood : new Rig(built.proportions(), pose, false);
    }

    /**
     * Whether the gait has the {@code left} or right foot down {@code stride} turns through its stride at
     * {@code speed}: the right comes down at the turn's beginning, the left half a turn on, each down so much of a
     * turn as the gait says for the speed.
     */
    boolean down(final double stride, final double speed, final boolean left) {
        final double turn = stride + (left ? 0.5 : 0);
        return turn - Math.floor(turn) < Gait.stance(speed);
    }

    /** How high off the ground it is in a run's flight, {@code stride} turns through, as its fall would bring it. */
    private double flown(final double stride, final double speed) {
        final double flight = Gait.flight(speed) / 2;
        final double half = stride * 2 - Math.floor(stride * 2);
        final double into = (half * 0.5 - Gait.stance(speed)) / flight;
        if (flight <= 0 || into <= 0 || into >= 1) {
            return 0;
        }
        final double seconds = flight / (turns(speed, speed));
        return 4 * GRAVITY * seconds * seconds / 8 * into * (1 - into);
    }

    /** How low the sole of the {@code left} or right foot of {@code rig} comes, under its boot's heel or tread. */
    double low(final Rig rig, final boolean left) {
        final List<V3> touches = rig.contacts();
        final int from = left ? EACH : 0;
        double low = Double.POSITIVE_INFINITY;
        for (int at = from; at < from + EACH; at++) {
            low = Math.min(low, touches.get(at).y() - (at == from + HEEL ? built.footwear().heel()
                    : built.footwear().tread()));
        }
        return low;
    }

    /**
     * {@code pose} with the {@code left} or right leg folded at hip and knee to bring its ankle {@code up} higher,
     * its foot keeping the slope it had; {@code rig} being the figure so posed.
     */
    private Pose folded(final Pose pose, final Rig rig, final boolean left, final double up) {
        final Part thigh = left ? Part.LEFT_THIGH : Part.RIGHT_THIGH;
        final Part shin = left ? Part.LEFT_SHIN : Part.RIGHT_SHIN;
        final Part foot = left ? Part.LEFT_FOOT : Part.RIGHT_FOOT;
        final Rot pelvis = rig.frame(Part.PELVIS).turn();
        final Bent bent = new Reach(built.thigh(), built.shin(), STRAIGHT, true).toward(rig.frame(thigh).at(),
                rig.frame(foot).at().plus(new V3(0, up, 0)), V3.Z, pelvis, left);
        final double forward = pose.get(thigh, Dof.HIP_FORWARD);
        final double knee = pose.get(shin, Dof.KNEE);
        final Pose held = pose.with(thigh, Dof.HIP_SIDEWAYS, bent.sideways()).with(thigh, Dof.HIP_FORWARD,
                bent.forward()).with(thigh, Dof.HIP_ROTATION, bent.rotation()).with(shin, Dof.KNEE, bent.bend());
        // the foot's slope is its thigh's forward turn less its knee's bend and its ankle's: kept as it was
        return held.with(foot, Dof.ANKLE, pose.get(foot, Dof.ANKLE) + held.get(thigh, Dof.HIP_FORWARD) - forward
                - (held.get(shin, Dof.KNEE) - knee));
    }
}
