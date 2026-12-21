package melons.innocent.glm.rider;

import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Pose;
import com.example.fxsuite.life.body.Proportions;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.V3;
import com.example.fxsuite.life.body.bone.hand.Digit;
import com.example.fxsuite.life.body.hand.HandPose;
import com.example.fxsuite.life.body.hand.HandRig;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * What a seated figure reaches for: a point of its body brought to a place, each its own frame's, how much it is
 * asked weighed. Each hand closed round its grip ({@link HandPose#gripping}): the line the bar runs through the
 * closed hand laid along the grip, its index finger's side toward the grip's inner end, its little finger's toward
 * its outer, the hand's middle at the grip's; the ball of each foot to its peg; and, asked little, a point far ahead
 * of its eyes as high as its eyes, so that it looks ahead, level; and each foot near level, its heel a little below
 * its ball. The points of its body estimates, in the papers' centimetres.
 */
final class Goals {

    /** Where the ball of a foot is, under and ahead. */
    private static final double BALL_DOWN = -6.5;
    private static final double BALL_AHEAD = 11.5;
    /** The eyes, in the head's frame; how far ahead of them it looks; how much looking ahead is asked. */
    private static final double EYES_UP = 3;
    private static final double EYES_AHEAD = 8;
    private static final double LOOKING = 100;
    private static final double LEVEL = 0.05;
    /** Where a foot's heel is, behind; how much lower than its ball it rests easily. */
    private static final double HEEL_BACK = -3;
    private static final double DROP = 1;
    /** How much a hand is asked to keep to the middle of its grip, along it, as against onto it. */
    private static final double SLIDE = 0.3;
    /** How much a hand is asked to lie on its grip, as against a foot on its peg: more, its fingers round it. */
    private static final double HOLD = 4;

    /**
     * A point {@code held} of {@code part}, in its own frame, brought to {@code to}, as {@code weight} asks; or, if
     * {@code along} is a way, onto the line through {@code to} along it, and only a little to {@code to} itself.
     */
    record Goal(String name, Part part, V3 held, V3 to, double weight, V3 along) {

        /** A point brought to a point. */
        Goal(final String name, final Part part, final V3 held, final V3 to, final double weight) {
            this(name, part, held, to, weight, null);
        }

        /** How far {@code at} is from where it is brought, weighed: its miss across the line, if onto a line. */
        V3 off(final V3 at) {
            final V3 off = to.minus(at);
            if (along == null) {
                return off.times(Math.sqrt(weight));
            }
            final V3 lengthways = along.times(off.dot(along));
            return off.minus(lengthways).plus(lengthways.times(SLIDE)).times(Math.sqrt(weight));
        }

        /** How far {@code at} misses: across the line, if onto a line. */
        double missed(final V3 at) {
            final V3 off = to.minus(at);
            return (along == null ? off : off.minus(along.times(off.dot(along)))).length();
        }
    }

    /**
     * What is asked of a figure {@code seating} puts on the seat, reaching where {@code places} says, the ball of each
     * foot resting on its peg through as much as {@code under} cm under its skin, in the papers' figure's: a sole.
     * Each hand's two points first, the right's and the left's, then each foot's.
     */
    List<Goal> of(final Seating seating, final Places places, final double under) {
        final List<Goal> goals = new ArrayList<>(hand("right", Part.RIGHT_HAND, seating, places.rightGrip(),
                places.rightBar()));
        goals.addAll(hand("left", Part.LEFT_HAND, seating, places.leftGrip(), places.leftBar()));
        final V3 ball = new V3(0, BALL_DOWN - under, BALL_AHEAD);
        goals.add(new Goal("right foot", Part.RIGHT_FOOT, ball, seating.own(places.rightPeg()), 1));
        goals.add(new Goal("left foot", Part.LEFT_FOOT, ball, seating.own(places.leftPeg()), 1));
        return goals;
    }

    /**
     * What is asked of {@code hand}, closed round the grip whose middle is at {@code grip} and inner end at
     * {@code bar}: its index finger's side of the bar's line through it toward the inner end, its little finger's
     * toward the outer, as far apart along the grip as they are in the hand.
     */
    private List<Goal> hand(final String side, final Part hand, final Seating seating, final Vec3 grip,
                            final Vec3 bar) {
        final HandRig closed = new HandRig(new HandPose().gripping());
        final V3[] axis = {closed.ring(Digit.INDEX), closed.ring(Digit.LITTLE)};
        final V3 k = new Rig(Proportions.MODEL, Pose.REST, false).frame(hand).scale();
        final V3 d = axis[0].minus(axis[1]);
        final double half = new V3(d.x() * k.x(), d.y() * k.y(), d.z() * k.z()).length() / 2;
        final V3 middle = seating.own(grip);
        final V3 inward = seating.own(bar).minus(middle).unit();
        return List.of(new Goal(side + " hand", hand, axis[0], middle.plus(inward.times(half)), HOLD, inward),
                new Goal(side + " hand", hand, axis[1], middle.minus(inward.times(half)), HOLD, inward));
    }

    /**
     * How far each of {@code goals} is missed by {@code rig}, each way, weighed; how far below its eyes the point far
     * ahead of them is, weighed little; and how far each foot's ball is below its heel, weighed {@code flat}, so
     * that it rests its feet on the pegs near level, not on tiptoe.
     */
    double[] misses(final List<Goal> goals, final Rig rig, final double flat) {
        final double[] miss = new double[3 * goals.size() + 3];
        for (int g = 0; g < goals.size(); g++) {
            final Goal goal = goals.get(g);
            final V3 off = goal.off(rig.place(goal.part(), goal.held()));
            miss[3 * g] = off.x();
            miss[3 * g + 1] = off.y();
            miss[3 * g + 2] = off.z();
        }
        final V3 eyes = rig.place(Part.HEAD, new V3(0, EYES_UP, EYES_AHEAD));
        final V3 ahead = rig.place(Part.HEAD, new V3(0, EYES_UP, EYES_AHEAD + LOOKING));
        miss[3 * goals.size()] = (eyes.y() - ahead.y()) * Math.sqrt(LEVEL);
        miss[3 * goals.size() + 1] = pitched(rig, Part.RIGHT_FOOT) * Math.sqrt(flat);
        miss[3 * goals.size() + 2] = pitched(rig, Part.LEFT_FOOT) * Math.sqrt(flat);
        return miss;
    }

    /** How far {@code foot}'s ball stands below its heel, as {@code rig} holds it, past how far it rests easily. */
    private double pitched(final Rig rig, final Part foot) {
        final V3 heel = rig.place(foot, new V3(0, BALL_DOWN, HEEL_BACK));
        final V3 ball = rig.place(foot, new V3(0, BALL_DOWN, BALL_AHEAD));
        return ball.y() - heel.y() + DROP;
    }

    /** How far each of {@code goals} is missed by {@code rig}, in the world cm {@code seating} has. */
    List<Double> reached(final List<Goal> goals, final Rig rig, final Seating seating) {
        return goals.stream().map(g -> seating.world(g.missed(rig.place(g.part(), g.held())))).toList();
    }
}
