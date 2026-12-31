package melons.innocent.core.onboard;

import melons.innocent.core.flying.Asked;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.MovedBy;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Flown;

/**
 * How what gas holds up is taken along. Nothing much pushes it aside, and the air it goes through goes over the ground;
 * so it is pointed the way it has to go through that, and goes over the ground as it is to.
 *
 * @param of how it is flown
 */
record Drifting(Flown of) {

    /** How quickly it is turned where it is to point, a second. */
    private static final double TURNS = 0.3;
    /** Having to go more slowly than this through the air, in metres a second, it is left pointing as it does. */
    private static final double SLOWLY = 1.2;
    /** And more slowly than this, it goes back as well as ahead. */
    private static final double LITTLE = 3.5;

    /**
     * How hard it slows down, in metres a second each second: fast, its propellers pushing back; slower than so much,
     * when they hold it up and point no further back than that, hardly at all.
     */
    private static final double SLOWS = 0.17;
    private static final double HARDLY = 0.05;
    private static final double HELD = 4.5;

    /** From how far it slows down, going so {@code fast}. */
    double slowing(final double fast) {
        final double held = Math.min(HELD, fast);
        return held * held / 2 / HARDLY + (fast * fast - held * held) / 2 / SLOWS;
    }

    /** How fast it may go so {@code far} from where it is to stop. */
    double most(final double far) {
        final double held = slowing(HELD);
        return far < held ? Math.sqrt(2 * HARDLY * far) : Math.sqrt(HELD * HELD + 2 * SLOWS * (far - held));
    }

    /** Whether {@code now} is of such a kind. */
    boolean takes(final Flight now) {
        return now.craft().by() instanceof MovedBy.Floating;
    }

    /** To go over the ground as {@code goes}, level, and to climb so. */
    Asked asked(final Flight now, final Spot goes, final double climbs) {
        final Spot ahead = now.ahead();
        final Spot nose = new Spot(ahead.across(), 0, ahead.along()).unit();
        final Spot blows = now.air().goes();
        final Spot through = goes.minus(new Spot(blows.across(), 0, blows.along()));
        final double round = through.length() < SLOWLY ? 0 : Math.IEEEremainder(Math.atan2(through.across(), through
                .along()) - Math.atan2(nose.across(), nose.along()), 2 * Math.PI);
        // a little way, it goes back as well as ahead; else, turned well away from that, it first comes round
        final boolean back = through.length() < LITTLE && Math.cos(round) < 0;
        final double off = back ? round - Math.signum(round) * Math.PI : round;
        final double on = goes.dot(nose) * (through.length() < LITTLE ? 1 : Math.max(0, Math.cos(off)));
        return new Asked(share(on, on > 0 ? of.ahead() : of.back()), 0, share(climbs, climbs > 0 ? of.climbs() : of
                .sinks()), share(TURNS * off, of.turns()));
    }

    private double share(final double of, final double most) {
        return Math.clamp(of / most, -1, 1);
    }
}
