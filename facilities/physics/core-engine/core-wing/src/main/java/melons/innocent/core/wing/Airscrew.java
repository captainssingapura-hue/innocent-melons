package melons.innocent.core.wing;

import melons.innocent.core.air.Blades;
import melons.innocent.core.air.Turned;
import melons.innocent.core.motion.Spot;

/**
 * A propeller whose blades turn themselves so that it goes round at one speed, whatever power it is given: what that
 * power pulls with, which is the less the faster it goes already.
 *
 * @param by     its blades, their own pitch not asked for
 * @param faces  which way it pulls, one long, in the aircraft's own ways
 * @param turns  how fast it goes round, in radians a second
 */
public record Airscrew(Blades by, Spot faces, double turns) {

    /** How often what lies between too hard and not hard enough is halved. */
    private static final int HALVES = 22;
    /** How hard it holds back at the most, its power gone, as a share of how hard it pulls at the most. */
    private static final double HOLDS = 0.12;
    /** How much more it takes than one with no losses of its own, for what it pulls with. */
    private static final double LOSES = 1.04;

    /**
     * What it does.
     *
     * @param pulls how hard it pulls, in newtons; less than nothing, it holds back
     * @param blows how much faster the air goes back behind it, once it has narrowed, in metres a second
     */
    public record Does(double pulls, double blows) {
    }

    /** It given {@code watts}, its hub going through the air as {@code goes}, that so {@code thick}. */
    public Does does(final double watts, final Spot goes, final double thick) {
        final Turned blades = new Turned(by, thick, goes, faces, turns);
        double low = -HOLDS * blades.most();
        double high = blades.most();
        for (int half = 0; half < HALVES; half++) {
            final double between = (low + high) / 2;
            if (takes(blades, between) < watts) {
                low = between;
            } else {
                high = between;
            }
        }
        final double pulls = (low + high) / 2;
        return new Does(pulls, 2 * blows(pulls, goes, thick));
    }

    private double takes(final Turned blades, final double pulls) {
        return -LOSES * blades.lift(pulls).wrung() * turns;
    }

    /** How fast it blows the air back as that goes through it. */
    private double blows(final double pulls, final Spot goes, final double thick) {
        final double comes = Math.max(0, goes.dot(faces));
        final double hard = pulls / (2 * thick * Math.PI * by.reach() * by.reach());
        return pulls <= 0 ? 0 : (Math.sqrt(comes * comes + 4 * hard) - comes) / 2;
    }
}
