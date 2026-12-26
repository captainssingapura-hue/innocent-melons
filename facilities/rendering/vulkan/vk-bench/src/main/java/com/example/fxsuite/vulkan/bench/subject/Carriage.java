package com.example.fxsuite.vulkan.bench.subject;

import com.example.fxsuite.avatar.look.Pose;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.InTheAir;
import melons.innocent.core.posture.Leg;
import melons.innocent.core.posture.OnFeet;
import melons.innocent.core.posture.OnJets;
import melons.innocent.core.posture.Upright;

/**
 * How the bot carries itself in a posture: its lean, how its arms swing and bend, and, where its feet are not on
 * the ground, how its legs are held. It is the figure's own way of holding what the core says its body is doing,
 * worked out from the posture alone. On its feet its arms swing against its legs, each as far back as its own
 * side's foot is ahead; it leans into its pace, and into a step aside. In the air its arms are up and out, the leg
 * that leads raised and the other trailing. On its jets it tips toward where it goes and its legs trail.
 *
 * <p>The figures are its author's, taken to begin with from how the old engine's figure carried itself.
 *
 * @param build what differs across between a man's build and a woman's
 * @param times how many times its own size the figure is drawn
 */
record Carriage(Build build, double times) {

    /** How far its arms swing, of how far its legs do; and how much an arm swung forward bends its elbow more. */
    private static final double ARMS = 1.05;
    private static final double BENT_FORWARD = 0.5;
    /** In the air: the leading leg's thigh and knee, and the trailing leg's, in degrees. */
    private static final double RAISED = 24;
    private static final double RAISED_KNEE = 70;
    private static final double TRAILED = -10.5;
    private static final double TRAILED_KNEE = 25;
    /** On its jets: how far its knees are bent, how fast is flat out, and how fast it climbs at the most. */
    private static final double JET_KNEE = 18;
    private static final double FLAT_OUT = 2_000;
    private static final double CLIMB = 800;
    /** How fast a jump leaves the ground, for how far its arms go up in one. */
    private static final double JUMP = 300;

    /** How it holds its body, arms and head in {@code posture}: its legs are said apart. */
    Pose pose(final Upright posture) {
        return switch (posture) {
            case OnFeet on -> afoot(on);
            case InTheAir in -> {
                final double rising = Math.max(-1, Math.min(1, in.going().up() / (JUMP * times)));
                yield new Pose(4, 0, 0, 30 + 15 * rising, 30 + 15 * rising, 28, 28, 25, 25, 0, 0, 0, 0, 0, 0);
            }
            case OnJets jets -> {
                final double pace = pace(jets);
                final double up = Math.max(-1, Math.min(1, jets.going().up() / (CLIMB * times)));
                final double aside = Math.max(-1, Math.min(1, jets.going().across() / (FLAT_OUT * times)));
                yield new Pose(28 * pace - 4 * up, 18 * aside, 0, 8 - 14 * pace, 8 - 14 * pace, 14, 14, 15, 15,
                        0, 0, 4, 0, 0, 0);
            }
        };
    }

    /** Its legs in the air: the one that leads raised, its knee well bent, and the other trailing. */
    Legs aloft(final InTheAir in) {
        return in.leads() == Leg.LEFT ? new Legs(RAISED, RAISED_KNEE, TRAILED, TRAILED_KNEE)
                : new Legs(TRAILED, TRAILED_KNEE, RAISED, RAISED_KNEE);
    }

    /** Its legs on its jets: both trailing, the more the faster it goes ahead. */
    Legs jetted(final OnJets jets) {
        final double trailed = (-4 - 8 * pace(jets)) * 0.75;
        return new Legs(trailed, JET_KNEE, trailed, JET_KNEE);
    }

    /** How near flat out it goes ahead on its jets, of one: a little less than nothing, going backward. */
    private double pace(final OnJets jets) {
        return Math.max(-0.3, Math.min(1, jets.going().along() / (FLAT_OUT * times)));
    }

    /**
     * On its feet. Each arm is swung as far back as its own side's foot is ahead, and its elbow bent more the
     * harder it runs, most on the arm swung forward; it leans forward into its pace, less going backward, and
     * banks into a step aside; and its legs are spread as far as its feet are apart beyond its hips.
     */
    private Pose afoot(final OnFeet on) {
        final double leg = Joints.THIGH + Joints.SHIN;
        final Spot level = new Spot(on.going().across(), 0, on.going().along());
        final double ahead = level.length() > 1e-6 ? level.along() / level.length() : 1;
        final double aside = level.length() > 1e-6 ? level.across() / level.length() : 0;
        final double pace = on.pace();
        final double left = -ARMS * Math.toDegrees(Math.atan2(on.left().ahead() / times, leg));
        final double right = -ARMS * Math.toDegrees(Math.atan2(on.right().ahead() / times, leg));
        final double out = 3 + 10 * Math.abs(aside) * pace;
        final double apart = (on.right().aside() - on.left().aside()) / times / 2 - build.hips();
        return new Pose(ahead >= 0 ? 2 + 10 * pace * ahead : 2 + 5 * pace * ahead, aside * 7 * pace, 0,
                left, right, out, out,
                10 + 25 * pace + BENT_FORWARD * Math.max(0, left), 10 + 25 * pace + BENT_FORWARD * Math.max(0, right),
                0, 0, Math.toDegrees(Math.atan2(apart, leg)), 0, 0, 0);
    }
}
