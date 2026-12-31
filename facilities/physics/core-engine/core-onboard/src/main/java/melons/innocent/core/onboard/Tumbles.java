package melons.innocent.core.onboard;

import melons.innocent.core.air.Air;
import melons.innocent.core.flying.Controls;

/**
 * The hands of whoever flies an aeroplane made to be flown any way up: the stick says how fast it is rolled and its
 * nose brought round, whichever way up it is, and let go it stays as it then points. No more is asked of its wings than
 * they bear, nor than they lift with as fast as it goes.
 *
 * @param of what is known of it
 */
record Tumbles(Figures of) {

    /** Bearing at least so many times its weight, it is made for that. */
    private static final double MADE = 6;
    /** Lower than this over the ground, in metres, upright and slow, it is flown as any other, to be landed. */
    private static final double LEANS = Math.toRadians(40);
    private static final double SLOW = 1.7;
    /** How fast it is rolled at the most, and its nose brought round, in radians a second. */
    private static final double ROLLS = 6.8;
    private static final double PITCHES = 2.2;
    /** How much of what its wings bear, and of what they lift with, is asked of them. */
    private static final double BEARS = 0.8;
    private static final double LIFTS = 0.85;
    /** How hard each is come to, a second; and how quickly what holds it so is found, and lost. */
    private static final double HARD = 7;
    private static final double FINDS = 3.5;
    private static final double STEADY = 0.35;
    private static final double SLIPS = 1.5;
    private static final double G = 9.81;

    /** Whether it is flown so, going as {@code now}. */
    boolean flies(final Readings now) {
        return of.bears() >= MADE && !(now.under().far() < Double.POSITIVE_INFINITY && Math.abs(now.bank()) < LEANS
                && now.speed() < SLOW * of.speeds().stalls());
    }

    /** What the stick and the pedals do, moved so, its power's lever so far on, a step of {@code seconds}. */
    Hands.Does done(final Moved moved, final Readings now, final Trims trims, final double lever,
                    final double seconds) {
        final double blown = Math.max(now.speed(), 0.6 * of.speeds().lands());
        final double fast = Math.max(now.fast(), blown);
        final double hard = 0.5 * Air.USUAL * blown * blown;
        final double lifts = Math.pow(now.speed() / of.speeds().stalls(), 2);
        final double most = Math.min(BEARS * of.bears(), LIFTS * lifts) * G / fast;
        final double noses = moved.pitch() * Math.min(PITCHES, most);
        final double rolls = moved.roll() * Math.min(ROLLS, of.gives().along() * fast / of.damps().along());
        final double pitch = (HARD * of.turning().across() * (noses - now.noses()) / hard + of.damps().across() * noses
                / fast) / of.gives().across();
        final double roll = (HARD * of.turning().along() * (rolls - now.rolls()) / hard + of.damps().along() * rolls
                / fast) / of.gives().along();
        final double yaw = of.turning().up() * HARD * SLIPS * now.slips() / hard / of.gives().up();
        final Trims next = new Trims(steady(noses - now.noses()) ? found(trims.pitch(), pitch, seconds) : trims.pitch(),
                moved.roll() == 0 && steady(rolls - now.rolls()) ? found(trims.roll(), roll, seconds) : trims.roll(), 0,
                lever);
        return new Hands.Does(new Controls(over(pitch + next.pitch()), over(roll + next.roll()), over(yaw + moved
                .yaw()), lever, 0, 0), next);
    }

    /** Whether it turns nearly as it is to; what it takes to get there says nothing of where the stick is to stand. */
    private boolean steady(final double off) {
        return Math.abs(off) < STEADY;
    }

    private double found(final double trim, final double more, final double seconds) {
        return Math.clamp(trim + FINDS * seconds * Math.clamp(more, -0.5, 0.5), -0.6, 0.6);
    }

    private double over(final double control) {
        return Math.clamp(control, -1, 1);
    }
}
