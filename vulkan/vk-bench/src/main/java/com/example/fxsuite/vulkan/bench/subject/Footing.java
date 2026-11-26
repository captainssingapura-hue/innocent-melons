package com.example.fxsuite.vulkan.bench.subject;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.posture.OnFeet;

/**
 * What a figure on its feet stands on and how low it holds itself: the ground under each foot, how far it is
 * crouched, which way the surface faces under each foot, in the figure's own frame (across to its right, up,
 * ahead), and whether its soles are laid on that surface or go as its legs take them.
 *
 * @param trodden how much higher the ground is under a spot than under the figure's middle
 * @param crouch  how far it is crouched, of one
 * @param left    which way the surface faces under its left foot: straight up, where it is level
 * @param right   which way the surface faces under its right foot
 * @param laid    whether a sole that bears is laid on its ground, to lie as the ground does
 */
record Footing(Trodden trodden, double crouch, Spot left, Spot right, boolean laid) {

    /** Ground as {@code trodden} says, the figure not crouched, its feet going as its legs take them. */
    Footing(final Trodden trodden) {
        this(trodden, 0, new Spot(0, 1, 0), new Spot(0, 1, 0), false);
    }

    /**
     * As a posture on its feet says: each foot on its own ground, which is as much higher as the posture says and
     * faces as it says, its sole laid on it; and the figure crouched as far as it says. A foot that bears nothing
     * has the ground under the figure's middle.
     */
    Footing(final OnFeet posture) {
        this((x, z) -> x < 0 ? posture.left().bears() * posture.left().rise()
                : posture.right().bears() * posture.right().rise(), posture.crouch(), posture.left().faces(),
                posture.right().faces(), true);
    }

    /** How far the ground that faces as {@code faces} says rises ahead, in degrees: nothing, where it is level. */
    double pitch(final Spot faces) {
        return Math.toDegrees(Math.atan(-faces.along() / faces.up()));
    }

    /** How far the ground that faces as {@code faces} says rises to the right, in degrees. */
    double roll(final Spot faces) {
        return Math.toDegrees(Math.atan(-faces.across() / faces.up()));
    }
}
