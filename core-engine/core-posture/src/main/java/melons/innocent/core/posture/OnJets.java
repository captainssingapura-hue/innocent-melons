package melons.innocent.core.posture;

import melons.innocent.core.motion.Spot;

/**
 * A humanoid carried by its jets.
 *
 * @param going  how it goes, in its own frame: it leans the way it goes
 * @param thrust how hard its jets work, of one
 * @param strode how many turns of its gait it had gone when its jets took it up
 * @param leads  which leg leads when it is next in the air without them
 */
public record OnJets(Spot going, double thrust, double strode, Leg leads) implements Upright {

    @Override
    public Upright toward(final Upright next, final double share) {
        if (!(next instanceof OnJets on)) {
            return share < 0.5 ? this : next;
        }
        return new OnJets(going.plus(on.going.minus(going).times(share)), thrust + (on.thrust - thrust) * share,
                strode + (on.strode - strode) * share, share < 0.5 ? leads : on.leads);
    }
}
