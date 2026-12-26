package melons.innocent.figures.posed;

import com.example.fxsuite.life.body.Dof;
import com.example.fxsuite.life.body.Part;
import com.example.fxsuite.life.body.Pose;
import com.example.fxsuite.life.body.Rig;
import com.example.fxsuite.life.body.Rot;
import com.example.fxsuite.life.body.V3;
import melons.innocent.core.posture.Foot;
import melons.innocent.core.posture.OnFeet;

/**
 * A figure's legs reaching for where a posture says its feet are, and its pelvis as high as they let it be. Each
 * leg is a thigh and a shin, two bones reaching its ankle ({@link Reach}), its knee sticking out the way the figure
 * faces; the ankle is put over its foot's spot as high as it stands over the ground with its sole laid on level
 * ground, and higher by however much higher the foot's ground is and however far the foot is lifted over it.
 *
 * <p>The pelvis is as high as straight legs hold it, less its crouch; and no higher than each foot that bears can
 * be reached from, a foot that bears less holding it down less, so between two feet far apart it comes down and
 * rises again as it passes over one; but never lower than a fifth of its leg under standing straight, so a foot
 * left further off than that, as the first step from a stand leaves one, is reached toward, the leg straight. A
 * sole is laid on its ground as much as its foot bears, and otherwise held as the gait holds a foot swinging
 * through; its toes bend as the gait bends them only as it bears less.
 *
 * @param built what is measured of the figure
 */
record Legged(Built built) {

    /** How nearly straight a leg may be held, of all its length. */
    private static final double STRAIGHT = 0.995;
    /** How far below standing straight its hips may come to reach a foot that bears, of its leg's length. */
    private static final double SAG = 0.2;
    /** How far the hips come down when crouched as far as it goes, for a figure 188 cm tall. */
    private static final double CROUCH = 22;
    private static final double TALL = 188;

    /** How high its pelvis is, standing straight on level ground. */
    double standing() {
        return built.ankle() + (built.thigh() + built.shin()) * STRAIGHT;
    }

    /**
     * {@code pose}, its legs reaching for the feet {@code on} says and its pelvis put as high as they let it be;
     * {@code still} being the figure so posed with its pelvis at the frame's middle, which says where its hips are.
     */
    Pose of(final Pose pose, final OnFeet on, final Rig still) {
        final Rot pelvis = still.frame(Part.PELVIS).turn();
        final V3 right = still.frame(Part.RIGHT_THIGH).at();
        final V3 left = still.frame(Part.LEFT_THIGH).at();
        final double leg = (built.thigh() + built.shin()) * STRAIGHT;
        final double crouched = standing() - on.crouch() * CROUCH * built.sizes().tall() / TALL;
        final double high = Math.max(standing() - SAG * leg,
                held(held(crouched, on.right(), right, leg), on.left(), left, leg));
        final V3 up = new V3(0, high, 0);
        return reached(reached(pose, on.right(), right.plus(up), pelvis, false), on.left(), left.plus(up), pelvis,
                true).rooted(up);
    }

    /**
     * {@code high}, or lower where {@code foot}, bearing, could not be reached from it by a leg {@code leg} long
     * from its hip at {@code hip}: the lower the more it bears.
     */
    private double held(final double high, final Foot foot, final V3 hip, final double leg) {
        final V3 ankle = ankle(foot);
        final double across = ankle.x() - hip.x();
        final double along = ankle.z() - hip.z();
        final double reached = ankle.y() - hip.y() + Math.sqrt(Math.max(0, leg * leg - across * across
                - along * along));
        return Math.min(high, standing() + (Math.min(reached, standing()) - standing()) * foot.bears());
    }

    /** Where the ankle of {@code foot} is put: over its spot, as high as its sole laid on its ground puts it. */
    V3 ankle(final Foot foot) {
        return new V3(foot.aside(), foot.rise() + foot.lifted() + built.ankle(), foot.ahead());
    }

    /** {@code pose} with the leg of {@code foot} reaching it from its hip at {@code hip}, its sole laid. */
    private Pose reached(final Pose pose, final Foot foot, final V3 hip, final Rot pelvis, final boolean left) {
        final Part thigh = left ? Part.LEFT_THIGH : Part.RIGHT_THIGH;
        final Part shin = left ? Part.LEFT_SHIN : Part.RIGHT_SHIN;
        final Part sole = left ? Part.LEFT_FOOT : Part.RIGHT_FOOT;
        final Part toes = left ? Part.LEFT_TOES : Part.RIGHT_TOES;
        final Bent bent = new Reach(built.thigh(), built.shin(), STRAIGHT, true)
                .toward(hip, ankle(foot), V3.Z, pelvis, left);
        final Pose held = pose.with(thigh, Dof.HIP_SIDEWAYS, bent.sideways()).with(thigh, Dof.HIP_FORWARD,
                bent.forward()).with(thigh, Dof.HIP_ROTATION, bent.rotation()).with(shin, Dof.KNEE, bent.bend());
        // the shin as it is held, the turns being no further than the rig lets them go
        final Rot own = Rot.aboutZ(held.get(thigh, Dof.HIP_SIDEWAYS))
                .then(Rot.aboutX(-held.get(thigh, Dof.HIP_FORWARD)))
                .then(Rot.aboutY(held.get(thigh, Dof.HIP_ROTATION)));
        final Rot turned = pelvis.then(left ? own.mirrored() : own).then(Rot.aboutX(held.get(shin, Dof.KNEE)));
        final V3 ground = new V3(foot.faces().across(), foot.faces().up(), foot.faces().along());
        final V3 faced = turned.back().apply(ground);
        final V3 lies = left ? new V3(-faced.x(), faced.y(), faced.z()) : faced;
        final double laid = Math.toDegrees(Math.atan2(lies.z(), lies.y())) + built.pitch();
        final double roll = Math.toDegrees(Math.asin(Math.max(-1, Math.min(1, lies.x()))));
        final double swung = pose.get(sole, Dof.ANKLE);
        final double bears = foot.bears();
        return held.with(sole, Dof.ANKLE, swung + (laid - swung) * bears).with(sole, Dof.ANKLE_ROLL, roll * bears)
                .with(toes, Dof.TOES, pose.get(toes, Dof.TOES) * (1 - bears));
    }
}
