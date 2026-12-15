package melons.innocent.core.posture;

import melons.innocent.core.motion.Spot;

import java.util.Optional;

/**
 * Something on two legs on its feet: standing, walking or running, and gathering itself for a jump or not. Each
 * foot is where its walk has it: down on its spot of the ground while the body goes on over it, then lifted and
 * brought forward to the next. The feet are said in the body's own frame, for whoever holds the posture; where
 * they are in the world, which is what keeps them where they were put, is its tread.
 *
 * @param left   its left foot
 * @param right  its right foot
 * @param going  how it goes against what it stands on, in its own frame
 * @param strode how many turns of its gait it has gone
 * @param pace   how near a run it goes, of one: nothing standing, one at its running pace
 * @param crouch how far it is crouched, of one: how much of a jump it has gathered
 * @param leads  which leg leads when it is next in the air
 * @param tread  where its feet are in the world; nothing, where nothing has said
 */
public record OnFeet(Foot left, Foot right, Spot going, double strode, double pace, double crouch, Leg leads,
                     Optional<Tread> tread) implements Upright {

    /** On its feet as said, with no memory of where they are in the world. */
    public OnFeet(final Foot left, final Foot right, final Spot going, final double strode, final double pace,
                  final double crouch, final Leg leads) {
        this(left, right, going, strode, pace, crouch, leads, Optional.empty());
    }

    @Override
    public Upright toward(final Upright next, final double share) {
        if (!(next instanceof OnFeet on)) {
            return share < 0.5 ? this : next;
        }
        return new OnFeet(left.toward(on.left, share), right.toward(on.right, share),
                going.plus(on.going.minus(going).times(share)), strode + (on.strode - strode) * share,
                pace + (on.pace - pace) * share, crouch + (on.crouch - crouch) * share,
                share < 0.5 ? leads : on.leads, share < 0.5 ? tread : on.tread);
    }
}
