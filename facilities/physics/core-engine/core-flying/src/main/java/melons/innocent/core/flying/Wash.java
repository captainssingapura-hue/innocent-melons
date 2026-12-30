package melons.innocent.core.flying;

import melons.innocent.core.air.Disc;
import melons.innocent.core.motion.Spot;

/**
 * What a rotor blows down, and what becomes of its lift as it comes down into that.
 *
 * @param reach how far its blades reach
 */
record Wash(double reach) {

    /** How much of its lift it loses coming down as fast as its own wash, and from what share of that on till what. */
    private static final double LOSES = 0.45;
    private static final double FROM = 0.5;
    private static final double TILL = 1.6;

    /** How fast it blows the air down standing in it, lifting with {@code lifts}. */
    double blows(final double lifts) {
        return Math.sqrt(Math.max(1, lifts) / (2 * Craft.AIR * Math.PI * reach * reach));
    }

    /**
     * What is left of what it lifts with, coming down into what it has blown down itself: the air goes round and round
     * through its tips there, and out of it again going fast enough, or aside.
     */
    Disc.Lift left(final Disc.Lift clear, final Spot goes, final Spot faces) {
        final double blows = blows(clear.lifts());
        final double sinks = -goes.dot(faces) / blows;
        if (sinks <= FROM || sinks >= TILL) {
            return clear;
        }
        final double aside = goes.minus(faces.times(goes.dot(faces))).length() / blows;
        final double in = Math.sin(Math.PI * (sinks - FROM) / (TILL - FROM));
        final double left = 1 - LOSES * in * Math.max(0, 1 - aside);
        return new Disc.Lift(clear.lifts() * left, clear.holds(), clear.wrung());
    }
}
