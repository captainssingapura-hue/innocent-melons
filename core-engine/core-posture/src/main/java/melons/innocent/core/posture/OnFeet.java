package melons.innocent.core.posture;

import melons.innocent.core.motion.Spot;

/**
 * A humanoid on its feet: standing, walking or running, and gathering itself for a jump or not. Its feet are where
 * its stride has them: each ahead of its middle and then behind as it bears, and lifted as it swings forward again.
 *
 * @param left   its left foot
 * @param right  its right foot
 * @param going  how it goes, in its own frame
 * @param strode how many turns of its gait it has gone
 * @param pace   how near a run it goes, of one: nothing standing, one at its running pace
 * @param crouch how far it is crouched, of one: how much of a jump it has gathered
 * @param leads  which leg leads when it is next in the air
 */
public record OnFeet(Foot left, Foot right, Spot going, double strode, double pace, double crouch, Leg leads)
        implements Upright {

    @Override
    public Upright toward(final Upright next, final double share) {
        if (!(next instanceof OnFeet on)) {
            return share < 0.5 ? this : next;
        }
        return new OnFeet(left.toward(on.left, share), right.toward(on.right, share),
                going.plus(on.going.minus(going).times(share)), strode + (on.strode - strode) * share,
                pace + (on.pace - pace) * share, crouch + (on.crouch - crouch) * share,
                share < 0.5 ? leads : on.leads);
    }
}
