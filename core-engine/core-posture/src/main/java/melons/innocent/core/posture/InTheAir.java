package melons.innocent.core.posture;

import melons.innocent.core.motion.Spot;

/**
 * A humanoid in the air: jumped, fallen or thrown, with nothing under its feet.
 *
 * @param going   how it goes, in its own frame: rising where it goes upward, falling where downward
 * @param reached how far its feet are reached off the path of its jump, in its own frame
 * @param strode  how many turns of its gait it had gone when it left the ground
 * @param leads   which leg leads
 */
public record InTheAir(Spot going, Spot reached, double strode, Leg leads) implements Upright {

    /** Set down in the air, going nowhere, having gone nowhere: how a body is before its first tick. */
    public InTheAir() {
        this(new Spot(0, 0, 0), new Spot(0, 0, 0), 0, Leg.LEFT);
    }

    @Override
    public Upright toward(final Upright next, final double share) {
        if (!(next instanceof InTheAir in)) {
            return share < 0.5 ? this : next;
        }
        return new InTheAir(going.plus(in.going.minus(going).times(share)),
                reached.plus(in.reached.minus(reached).times(share)), strode + (in.strode - strode) * share,
                share < 0.5 ? leads : in.leads);
    }
}
