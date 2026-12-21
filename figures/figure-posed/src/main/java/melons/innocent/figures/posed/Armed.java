package melons.innocent.figures.posed;

import com.example.fxsuite.life.body.Dof;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Pose;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.Rot;
import com.example.fxsuite.life.body.V3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Arm;
import melons.innocent.core.posture.Hands;

/**
 * A figure's arms where its hands are held: each arm whose hand a movement holds at a place is brought there, its
 * palm at the place; an arm left free is as the gait swings it. The place is said against the chest, from the
 * middle of the line between the shoulders, to the body's right, up and ahead, so the arm is reached in the
 * chest's own frame and rides whatever the trunk does. The upper arm and the forearm are two bones reaching the
 * palm ({@link Reach}), the elbow sticking out back, down and a little out; the palm not being quite on the
 * forearm's line, the reach is made again from where the palm came to until it comes to the place.
 *
 * @param built what is measured of the figure
 */
record Armed(Built built) {

    /** How nearly straight an arm may be held, of all its length. */
    private static final double STRAIGHT = 0.995;
    /** How many times the reach is made again, the palm brought nearer each time. */
    private static final int AGAIN = 4;
    /** Which way an elbow sticks out, in the chest's frame, as a right arm has it: out, down and back. */
    private static final double OUT = 0.6;
    private static final double DOWN = -0.3;
    private static final double BACK = -1;

    /** {@code pose}, its arms held as {@code hands} say; {@code still} being the figure so posed. */
    Pose of(final Pose pose, final Rig still, final Hands hands) {
        final Pose right = held(pose, still, hands.right(), false);
        return held(right, still, hands.left(), true);
    }

    /** {@code pose} with the {@code left} or right arm held as {@code arm} says: free as it is, or at its place. */
    private Pose held(final Pose pose, final Rig still, final Arm arm, final boolean left) {
        if (arm.at().isEmpty()) {
            return pose;
        }
        final Part upper = left ? Part.LEFT_UPPER_ARM : Part.RIGHT_UPPER_ARM;
        final Part fore = left ? Part.LEFT_FOREARM : Part.RIGHT_FOREARM;
        final Rot chest = still.frame(Part.CHEST).turn();
        final Rot girdle = still.frame(left ? Part.LEFT_GIRDLE : Part.RIGHT_GIRDLE).turn();
        final V3 shoulder = still.frame(upper).at();
        final V3 middle = still.frame(Part.RIGHT_UPPER_ARM).at().plus(still.frame(Part.LEFT_UPPER_ARM).at())
                .times(0.5);
        final Spot said = arm.at().get();
        final V3 place = middle.plus(chest.apply(new V3(said.across(), said.up(), said.along())));
        final V3 pole = chest.apply(new V3(left ? -OUT : OUT, DOWN, BACK));
        final Reach reach = new Reach(built.upper(), built.palm().length(), STRAIGHT, false);
        V3 aim = place;
        Pose held = pose;
        for (int again = 0; again < AGAIN; again++) {
            final Bent bent = reach.toward(shoulder, aim, pole, girdle, left);
            held = pose.with(upper, Dof.RAISE_SIDEWAYS, bent.sideways()).with(upper, Dof.RAISE_FORWARD,
                    bent.forward()).with(upper, Dof.ARM_ROTATION, bent.rotation()).with(fore, Dof.ELBOW, bent.bend());
            aim = aim.plus(place.minus(palm(held, shoulder, girdle, left)));
        }
        return held;
    }

    /** Where the palm of the {@code left} or right arm is, {@code pose} holding it so from its shoulder. */
    V3 palm(final Pose pose, final V3 shoulder, final Rot girdle, final boolean left) {
        final Part upper = left ? Part.LEFT_UPPER_ARM : Part.RIGHT_UPPER_ARM;
        final Rot own = Rot.aboutZ(pose.get(upper, Dof.RAISE_SIDEWAYS))
                .then(Rot.aboutX(-pose.get(upper, Dof.RAISE_FORWARD)))
                .then(Rot.aboutY(pose.get(upper, Dof.ARM_ROTATION)));
        final Rot arm = girdle.then(left ? own.mirrored() : own);
        final V3 elbow = shoulder.plus(arm.apply(new V3(0, -built.upper(), 0)));
        final Rot forearm = arm.then(Rot.aboutX(-pose.get(left ? Part.LEFT_FOREARM : Part.RIGHT_FOREARM, Dof.ELBOW)));
        final V3 palm = built.palm();
        return elbow.plus(forearm.apply(left ? new V3(-palm.x(), palm.y(), palm.z()) : palm));
    }
}
