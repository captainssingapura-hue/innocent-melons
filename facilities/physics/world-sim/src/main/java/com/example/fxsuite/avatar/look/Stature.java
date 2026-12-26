package com.example.fxsuite.avatar.look;

/**
 * The courier's measures that how it moves is worked out from and how it is drawn is built to, in centimetres: said
 * once here, for both.
 */
public final class Stature {

    /** The height of the joint the whole body tips about. */
    public static final double MIDDLE = 105;
    /** The height of the hips. */
    public static final double HIP = 80;
    /** Where the hand is, down the forearm from the elbow. */
    public static final double HAND = 32;
    /** Where the Gatling gun's lever is, in the forearm's frame, that the left hand holds: across it. */
    public static final double LEVER_ACROSS = -44;
    /** Down it. */
    public static final double LEVER_DOWN = HAND + 2;
    /** Out from its front. */
    public static final double LEVER_OUT = 14;

    private Stature() {
    }
}
