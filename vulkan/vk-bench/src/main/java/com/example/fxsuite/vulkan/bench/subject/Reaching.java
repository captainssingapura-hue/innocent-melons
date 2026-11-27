package com.example.fxsuite.vulkan.bench.subject;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.Foot;
import melons.innocent.core.posture.OnFeet;

/**
 * How the bot's legs reach for its feet, where a posture says the feet are: ahead of its middle or behind, on
 * their own ground or lifted over it. The figure has a thigh and a shin of one length, so a leg is a line from
 * hip to ankle folded at the knee, and where its ankle must be says both how its thigh is swung and how its knee
 * is bent.
 *
 * <p>Its hips are as high as its legs let them be: standing straight, less its crouch; and no higher than a foot
 * that bears can be reached from, so with one foot far ahead and the other far behind it comes down between them,
 * and rises again as it passes over one. A foot that bears less holds it down less. A sole is laid on its ground
 * as much as its foot bears.
 *
 * @param times how many times its own size the figure is drawn
 */
record Reaching(double times) {

    /** How far its hips come down when it is crouched as far as it goes, at its own size. */
    private static final double CROUCH = 22;
    /** How nearly straight a leg may be drawn: its reach, of the whole of thigh and shin. */
    private static final double STRAIGHT = 0.995;

    /** It on its feet as {@code on} says, its body leaning forward {@code lean} degrees. */
    Reached of(final OnFeet on, final double lean) {
        final double leg = Joints.THIGH + Joints.SHIN;
        final double standing = Joints.HIP - leg * (1 - STRAIGHT) - on.crouch() * CROUCH;
        double hips = standing;
        for (final Foot foot : new Foot[] {on.left(), on.right()}) {
            final double from = ankle(foot) + Math.sqrt(Math.max(0, leg * STRAIGHT * leg * STRAIGHT
                    - foot.ahead() / times * foot.ahead() / times));
            hips = Math.min(hips, standing + (from - standing) * foot.bears());
        }
        final double[] left = held(on.left(), hips, lean);
        final double[] right = held(on.right(), hips, lean);
        return new Reached(new Legs(left[0], left[1], right[0], right[1]),
                new Soles(pitch(on.left().faces()), roll(on.left().faces()), on.left().bears(),
                        pitch(on.right().faces()), roll(on.right().faces()), on.right().bears()),
                Joints.HIP - hips);
    }

    /** How high the ankle of {@code foot} is over the ground under the figure's middle, at its own size. */
    private double ankle(final Foot foot) {
        return (foot.rise() + foot.lifted()) / times + Joints.HIP - Joints.THIGH - Joints.SHIN;
    }

    /**
     * How the leg of {@code foot} is held, its hips so high: its thigh's swing against a body leaning {@code lean}
     * degrees, and its knee's bend. Thigh and shin being as long as each other, the knee's bend is twice the angle
     * either makes with the line from hip to ankle.
     */
    private double[] held(final Foot foot, final double hips, final double lean) {
        final double leg = Joints.THIGH + Joints.SHIN;
        final double down = hips - ankle(foot);
        final double ahead = foot.ahead() / times;
        final double reach = Math.max(Joints.SHORTEST, Math.min(leg * STRAIGHT, Math.hypot(down, ahead)));
        final double fold = 2 * Math.acos(reach / leg);
        return new double[] {Math.toDegrees(Math.atan2(ahead, down) + fold / 2) + lean, Math.toDegrees(fold)};
    }

    /** How far the ground that faces as {@code faces} says rises ahead, in degrees: nothing, where it is level. */
    private double pitch(final Spot faces) {
        return Math.toDegrees(Math.atan(-faces.along() / faces.up()));
    }

    /** How far the ground that faces as {@code faces} says rises to the right, in degrees. */
    private double roll(final Spot faces) {
        return Math.toDegrees(Math.atan(-faces.across() / faces.up()));
    }
}
