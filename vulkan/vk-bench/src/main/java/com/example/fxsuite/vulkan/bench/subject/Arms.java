package com.example.fxsuite.vulkan.bench.subject;

import com.example.fxsuite.avatar.look.Pose;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Arm;
import melons.innocent.core.posture.Hands;
import melons.innocent.core.posture.Holding;

/**
 * The bot's arms reaching: a hand that is held at a place is brought there, as a foot is brought to its ground.
 * The place is said against the chest, so the arm is solved in the trunk's own frame and rides whatever the
 * trunk does. Of the shoulder's two turns and the elbow's one, those are found that put the palm at the place,
 * by small steps from an arm half raised and half bent, which is how such an arm is easily held; a place
 * further off than the arm is long is reached toward as far as the arm goes. An arm left free is as the bot's
 * carriage has it.
 *
 * @param build how the bot is built: how far apart its shoulders are
 */
record Arms(Build build) {

    /** How far down the forearm the palm closes; how near all its length an arm reaches; steps, and their size. */
    static final double PALM = 37;
    private static final double STRAIGHT = 0.97;
    private static final int STEPS = 14;
    private static final double NUDGE = 0.5;

    /** {@code pose} with each arm that holds something turned to bring its palm where it is held. */
    Pose held(final Pose pose, final Hands hands, final double times) {
        final double[] left = turns(hands.left(), true, times, pose.leftArm(), pose.leftSpread(), pose.leftElbow());
        final double[] right = turns(hands.right(), false, times, pose.rightArm(), pose.rightSpread(),
                pose.rightElbow());
        return new Pose(pose.lean(), pose.bank(), pose.lift(), left[0], right[0], left[1], right[1], left[2],
                right[2], pose.leftLeg(), pose.rightLeg(), pose.legSpread(), pose.headYaw(), pose.headPitch(),
                pose.grip(), hands.left() instanceof Holding ? 0 : pose.leftTwist(),
                hands.right() instanceof Holding ? 0 : pose.rightTwist());
    }

    /** An arm's swing, spread and elbow: as they were, free; or those that bring its palm where it is held. */
    private double[] turns(final Arm arm, final boolean left, final double times, final double swung,
                           final double spread, final double elbow) {
        if (!(arm instanceof Holding holding)) {
            return new double[] {swung, spread, elbow};
        }
        final Spot at = holding.at().times(1 / times);
        final double side = left ? -build.shoulders() : build.shoulders();
        // the place from the shoulder, in the trunk's frame, where down is the way the second number grows
        Vec3 want = new Vec3(at.across() - side, -at.up(), at.along());
        final double reach = (Joints.UPPER_ARM + PALM) * STRAIGHT;
        if (want.length() > reach) {
            want = want.times(reach / want.length());
        }
        double[] turned = {40, 0, 50};
        for (int step = 0; step < STEPS; step++) {
            turned = nearer(turned, want, left);
        }
        return turned;
    }

    /** Where the palm is from the shoulder, the arm turned so. */
    private Vec3 palm(final double[] turned, final boolean left) {
        final Mat4 arm = about(1, 0, 0, turned[0]).times(about(0, 0, 1, left ? turned[1] : -turned[1]))
                .times(new Mat4(new Vec3(0, Joints.UPPER_ARM, 0))).times(about(1, 0, 0, turned[2]))
                .times(new Mat4(new Vec3(0, PALM, 0)));
        return new Vec3(arm.at(0, 3), arm.at(1, 3), arm.at(2, 3));
    }

    /** The turns one step nearer to putting the palm at {@code want}: Newton's, each way felt by a nudge. */
    private double[] nearer(final double[] turned, final Vec3 want, final boolean left) {
        final Vec3 now = palm(turned, left);
        final Vec3 miss = want.minus(now);
        final Vec3[] felt = new Vec3[3];
        for (int way = 0; way < 3; way++) {
            final double[] nudged = turned.clone();
            nudged[way] += NUDGE;
            felt[way] = palm(nudged, left).minus(now).times(1 / NUDGE);
        }
        final double det = felt[0].dot(felt[1].cross(felt[2]));
        if (Math.abs(det) < 1e-9) {
            return new double[] {turned[0] + 1, turned[1] + 1, turned[2] + 1};
        }
        final double[] next = {turned[0] + miss.dot(felt[1].cross(felt[2])) / det,
                turned[1] + felt[0].dot(miss.cross(felt[2])) / det,
                turned[2] + felt[0].dot(felt[1].cross(miss)) / det};
        next[2] = Math.max(4, Math.min(150, next[2]));
        return next;
    }

    private Mat4 about(final double x, final double y, final double z, final double degrees) {
        return new Turned(new Vec3(x, y, z), degrees).matrix();
    }
}
