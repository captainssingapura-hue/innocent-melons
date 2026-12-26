package melons.innocent.core.walk;

import melons.innocent.core.motion.Spot;

/**
 * How a march is made: what tells one drill's step from another's. A march is in step at its own pace whatever
 * it is asked, so many paces a minute, each so long; a foot is down so much of each turn; it is lifted so high
 * and kicked out so far beyond where it will come down, its highest so far through its swing; and each arm is
 * swung between a place before the body and a place behind it, evenly or snapped to each and held. Lengths are
 * for a body whose hips are 95 cm up; the lift and the kick are shares of the hips' height; a hand's place is
 * the right hand's, against the chest, the left's being its mirror. Where the arms would be swung is said here
 * and used by nothing yet: a march leaves its arms free, as a walk does, until a figure reaches steadily for a
 * nearly straight arm.
 *
 * @param paces how many paces a minute
 * @param pace  how long a pace is
 * @param down  how much of a turn a foot is down
 * @param lift  how high a foot is lifted
 * @param kick  how far beyond where it will come down a foot is thrown out at its highest
 * @param peak  how far through its swing a foot is highest, of one: a half, for an even step
 * @param fore  where the right hand is when it is swung forward
 * @param back  where it is when it is swung back
 * @param snap  how sharply an arm goes from the one to the other: nothing evenly, one snapped and held
 */
record Drill(double paces, double pace, double down, double lift, double kick, double peak, Spot fore, Spot back,
             double snap) {

    /** How fast it goes, for a body whose hips are 95 cm up. */
    double speed() {
        return paces / 60 * pace;
    }

    /** How far through its swing a foot's lift and kick are, {@code share} of the way through: half at its peak. */
    double risen(final double share) {
        return share < peak ? 0.5 * share / peak : 0.5 + 0.5 * (share - peak) / (1 - peak);
    }

    /** Where the right hand is, swung {@code forward} of the way from behind to before; the left, mirrored. */
    Spot hand(final double forward, final boolean left) {
        final double sharp = Math.max(0, Math.min(1, (forward - 0.5) * (1 + 3 * snap) + 0.5));
        final Spot right = back.plus(fore.minus(back).times(sharp));
        return left ? new Spot(-right.across(), right.up(), right.along()) : right;
    }
}
