package melons.innocent.core.posture;

import melons.innocent.core.motion.Spot;

/**
 * Where one foot is through a walk, in the world: the memory that keeps a foot where it was put. Down, it is at a
 * spot of whatever it stands on and stays there while the body goes on over it. Lifted, it is on its way from the
 * spot it left to the spot it will be put down at, and how far on that way is read from how far the body has
 * gone since it lifted, never from a clock.
 *
 * @param at    where it is now, level: its spot while it is down, and under it while it is lifted
 * @param from  the spot it was last lifted from
 * @param since how many turns of the gait had been gone when it lifted
 * @param until how many will have been gone when it is put down
 * @param down  whether it is on the ground
 */
public record Step(Spot at, Spot from, double since, double until, boolean down) {

    /** A foot put down at {@code at}. */
    public Step(final Spot at) {
        this(at, at, 0, 0, true);
    }

    /** This foot carried {@code by}, as what it stands on goes. */
    public Step carried(final Spot by) {
        return new Step(at.plus(by), from.plus(by), since, until, down);
    }

    /** How far through its swing it is at {@code strode} turns of the gait, of one; one, down. */
    public double swung(final double strode) {
        return down || until <= since ? 1 : Math.max(0, Math.min(1, (strode - since) / (until - since)));
    }
}
