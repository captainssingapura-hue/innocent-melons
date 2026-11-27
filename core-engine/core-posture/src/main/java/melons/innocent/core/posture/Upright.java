package melons.innocent.core.posture;

import melons.innocent.core.motion.Spot;
import melons.innocent.physics.existences.BodyPlans;

/**
 * A humanoid's postures: all that the engine which walks one can say it is doing. It is on its feet, in the air or
 * on its jets, and whichever it is, it says how it goes, how far through its gait it is, and which of its legs
 * leads when it is next in the air. Whatever figure holds each of these can be walked by that engine.
 */
public sealed interface Upright extends Posture<BodyPlans.TwoLegged> permits OnFeet, InTheAir, OnJets {

    /** How it goes, in its own frame: across to its right, up, and along ahead, in centimetres a second. */
    Spot going();

    /** How many turns of its gait it has gone on its feet since it was set down: two steps to a turn. */
    double strode();

    /** Which leg leads when it is in the air: the other one at each jump. */
    Leg leads();

    /**
     * This posture so much of the way toward {@code next}, of one, for whoever draws between two ticks. Two of
     * one kind are told apart by the share; of two kinds it is one or the other.
     */
    Upright toward(Upright next, double share);
}
