package melons.innocent.core.air;

import melons.innocent.core.motion.Spot;

/**
 * A rotor whose blades are turned up as far as it is to lift, at a moment: the same air as {@link Disc} has round one
 * whose blades are not, gone through from the lift to what that takes, which holds good down to no lift at all.
 *
 * @param by    its blades, their own pitch not asked for
 * @param air   how heavy a cubic metre of the air is, in kilograms
 * @param goes  how its hub goes through the air, in metres a second
 * @param faces which way it lifts, one long
 * @param turns how fast it turns, in radians a second
 */
public record Turned(Blades by, double air, Spot goes, Spot faces, double turns) {

    private static final double LIFTS = 5.7;
    private static final double DRAGS = 0.011;
    private static final double STALLS = 0.15;
    private static final int TIMES = 12;
    private static final int HALVES = 24;
    private static final double LEAST = 0.5;

    /** How fast its blades' tips go. */
    private double tip() {
        return Math.max(1, turns * by.reach());
    }

    /** How fast the air comes up through it, but for what it blows down itself. */
    private double through() {
        return -goes.dot(faces);
    }

    /** How fast it comes at it from the side. */
    private double across() {
        return goes.plus(faces.times(through())).length();
    }

    private double area() {
        return Math.PI * by.reach() * by.reach();
    }

    /** How much of the ring they go round in its blades fill. */
    private double full() {
        return by.width() / (Math.PI * by.reach());
    }

    /** How hard the air would push all it goes round in, going as fast as its tips. */
    private double hard() {
        return air * area() * tip() * tip();
    }

    /** How fast it blows the air down, lifting with {@code lifts}. */
    private double down(final double lifts) {
        double down = 0;
        for (int time = 0; time < TIMES; time++) {
            down = (down + lifts / (2 * air * area() * Math.max(LEAST, Math.hypot(across(), through() - down)))) / 2;
        }
        return down;
    }

    /** How far its blades are turned up to lift with {@code lifts}, in radians. */
    public double pitch(final double lifts) {
        final double fast = across() / tip();
        return 3 / (1 + 1.5 * fast * fast) * (2 * lifts / (hard() * full() * LIFTS) - (through() - down(lifts)) / tip()
                / 2);
    }

    /** How hard it lifts at the most, before the air leaves its blades. */
    public double most() {
        return hard() * full() * STALLS;
    }

    /** How hard it lifts, wanted to with {@code lifts}, its blades going no further than from {@code least} up. */
    public double lifts(final double lifts, final double least, final double up) {
        final double pitch = pitch(lifts);
        if (pitch >= least && pitch <= up) {
            return Math.min(lifts, most());
        }
        final double to = Math.clamp(pitch, least, up);
        double low = 0;
        double high = most();
        for (int half = 0; half < HALVES; half++) {
            final double between = (low + high) / 2;
            if (pitch(between) < to) {
                low = between;
            } else {
                high = between;
            }
        }
        return (low + high) / 2;
    }

    /** What it comes to, lifting with {@code lifts}. */
    public Disc.Lift lift(final double lifts) {
        final double fast = across() / tip();
        final double drags = full() * DRAGS / 8 * hard() * (1 + 4.65 * fast * fast);
        return new Disc.Lift(lifts, full() * DRAGS / 4 * fast * hard(), (lifts * (through() - down(lifts)) / tip()
                - drags) * by.reach());
    }
}
