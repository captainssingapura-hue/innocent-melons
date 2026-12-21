package melons.innocent.figures.posed;

import com.example.fxsuite.life.body.Dof;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Pose;
import melons.innocent.core.posture.InTheAir;
import melons.innocent.core.posture.Leg;
import melons.innocent.core.posture.OnJets;

/**
 * How a figure carries itself off the ground, as the walks' bot does. In the air its arms are up and out, the more
 * the faster it rises, the leg the posture says leads raised and its knee well bent, and the other trailing. On its
 * jets it tips toward where it goes, the more the faster, and both legs trail. Its legs are said from its pelvis,
 * which leans as the posture has it; its feet are held level with its shins.
 */
record Aloft() {

    /** In the air: the leading leg's thigh and knee, and the trailing leg's, in degrees. */
    private static final double RAISED = 24;
    private static final double RAISED_KNEE = 70;
    private static final double TRAILED = -10.5;
    private static final double TRAILED_KNEE = 25;
    /** In the air: how far it leans, and how fast a jump leaves the ground, for how far its arms go up in one. */
    private static final double LEANS = 4;
    private static final double JUMP = 300;
    /** On its jets: how far its knees are bent, how fast is flat out, and how fast it climbs at the most. */
    private static final double JET_KNEE = 18;
    private static final double FLAT_OUT = 2_000;
    private static final double CLIMB = 800;

    /** It in the air as {@code in} says. */
    Pose air(final InTheAir in) {
        final double rising = Math.max(-1, Math.min(1, in.going().up() / JUMP));
        final boolean right = in.leads() == Leg.RIGHT;
        final Pose arms = arms(Pose.REST.with(Part.PELVIS, Dof.TILT, LEANS), 30 + 15 * rising, 28, 25);
        return legs(legs(arms, Part.RIGHT_THIGH, Part.RIGHT_SHIN, right ? RAISED : TRAILED,
                right ? RAISED_KNEE : TRAILED_KNEE), Part.LEFT_THIGH, Part.LEFT_SHIN, right ? TRAILED : RAISED,
                right ? TRAILED_KNEE : RAISED_KNEE);
    }

    /** It on its jets as {@code jets} says: leaning the way it goes, its legs trailing. */
    Pose jets(final OnJets jets) {
        final double pace = Math.max(-0.3, Math.min(1, jets.going().along() / FLAT_OUT));
        final double up = Math.max(-1, Math.min(1, jets.going().up() / CLIMB));
        final double trailed = (-4 - 8 * pace) * 0.75;
        final Pose arms = arms(Pose.REST.with(Part.PELVIS, Dof.TILT, 28 * pace - 4 * up), 8 - 14 * pace, 14, 15);
        return legs(legs(arms, Part.RIGHT_THIGH, Part.RIGHT_SHIN, trailed, JET_KNEE), Part.LEFT_THIGH, Part.LEFT_SHIN,
                trailed, JET_KNEE);
    }

    /** {@code pose} with both arms raised forward and out so far, and bent at the elbow so far. */
    private Pose arms(final Pose pose, final double forward, final double out, final double elbow) {
        return pose.with(Part.RIGHT_UPPER_ARM, Dof.RAISE_FORWARD, forward)
                .with(Part.RIGHT_UPPER_ARM, Dof.RAISE_SIDEWAYS, out).with(Part.RIGHT_FOREARM, Dof.ELBOW, elbow)
                .with(Part.LEFT_UPPER_ARM, Dof.RAISE_FORWARD, forward)
                .with(Part.LEFT_UPPER_ARM, Dof.RAISE_SIDEWAYS, out).with(Part.LEFT_FOREARM, Dof.ELBOW, elbow);
    }

    /** {@code pose} with one leg's thigh swung so far forward and its knee bent so far, its foot as its shin. */
    private Pose legs(final Pose pose, final Part thigh, final Part shin, final double forward, final double knee) {
        return pose.with(thigh, Dof.HIP_FORWARD, forward).with(shin, Dof.KNEE, knee);
    }
}
