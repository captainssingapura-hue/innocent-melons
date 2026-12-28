package melons.innocent.powertrain.gearing;

import melons.innocent.powertrain.running.Motor;
import melons.innocent.powertrain.running.Pulling;

/**
 * When a gearbox made for hauling changes, by where its engine is strong: up a little over where that first pulls its
 * hardest, or with the pedal down where it is most powerful; and over several gears at once. Claude's estimates.
 *
 * @param motor the engine it is set for
 */
record HaulingShifts(Motor motor) {

    /** When it changes, the pedal hardly down and all the way, by where the engine first pulls its hardest. */
    private static final double EASY = 1.25;
    private static final double LUGS = 0.95;
    private static final double SOONER = 1.1;
    /** As hard as this, of its hardest, is its hardest. */
    private static final double NEARLY = 0.98;
    /** How many of its gears it goes over at once at most. */
    private static final int OVER = 3;

    /** They. */
    Shifting shifting() {
        final Pulling pulling = motor.pulling();
        final double strong = pulling.at().stream().filter(a -> a.metres() > NEARLY * pulling.most()).findFirst()
                .orElseThrow().revs();
        final double powerful = pulling.at().stream().max((a, b) -> Double.compare(a.revs() * a.metres(), b.revs()
                * b.metres())).orElseThrow().revs();
        return new Shifting(EASY * strong, Math.max(EASY * strong, powerful), LUGS * strong, SOONER * strong, OVER, 1);
    }
}
