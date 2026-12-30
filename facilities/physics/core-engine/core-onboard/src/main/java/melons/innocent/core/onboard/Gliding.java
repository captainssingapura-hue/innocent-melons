package melons.innocent.core.onboard;

import melons.innocent.core.flying.Asked;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.flying.MovedBy;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Flown;

/**
 * How what has large rotors and no engine is brought down: gliding ahead, so that the air coming up through them keeps
 * them turning; near the ground slowed down hard, which holds it up for as long as that lasts; and the last of it let
 * down softly by what they still turn with.
 *
 * @param of how it is flown
 */
record Gliding(Flown of) {

    /** How fast it glides, of how fast it goes at the most. */
    private static final double GLIDES = 0.45;
    /** How many times as fast is too fast for that; and how fast it is to sink, slowed down, in metres a second. */
    private static final double FAST = 1.12;
    private static final double SOFTLY = 1.5;
    /** From how high it slows down, in seconds as it sinks, and in metres at the least. */
    private static final double SLOWS = 4.2;
    private static final double LEAST = 14;
    /** How low it is held then, in metres, how quickly it comes to that, and till it goes no faster than what. */
    private static final double LOW = 6;
    private static final double HOLDS = 0.5;
    private static final double SLOW = 7;
    /** Nor longer than they still turn at this much of their speed. */
    private static final double TIRED = 0.86;
    /** How quickly it turns to where it is to come down, a second, and how fast at the most. */
    private static final double TURNS = 0.4;
    private static final double MOST = 0.25;

    /** How it is to go, going as {@code now}, so high {@code over} the ground, what it was sent to lying that way. */
    Asked asked(final Flight now, final double over, final double way) {
        final Spot goes = now.moves().goes();
        if (over < Math.max(LEAST, -SLOWS * goes.up())) {
            // held low till it hardly goes ahead, by what that turns its rotors with; then down
            final double climbs = goes.dot(now.ahead()) > SLOW && turns(now) > TIRED ? Math.clamp(HOLDS * (LOW - over),
                    -of.sinks(), SOFTLY) : -SOFTLY;
            return new Asked(0, 0, climbs / (climbs > 0 ? of.climbs() : of.sinks()), 0);
        }
        final Spot ahead = now.ahead();
        final double off = Math.IEEEremainder(way - Math.atan2(ahead.across(), ahead.along()), 2 * Math.PI);
        // faster than it glides, it first keeps up by that
        final boolean fast = goes.dot(ahead) > FAST * GLIDES * of.ahead();
        return new Asked(GLIDES, 0, fast ? 0 : -1, Math.clamp(TURNS * off, -MOST, MOST));
    }

    /** How fast its rotors turn, of how fast they are kept with power. */
    private double turns(final Flight now) {
        return switch (now.craft().by()) {
            case MovedBy.Tilting by -> now.spins().getFirst().turns() / by.main().turns();
            case MovedBy.Paired by -> now.spins().getFirst().turns() / by.front().turns();
            case MovedBy.Stacked by -> now.spins().getFirst().turns() / by.upper().turns();
            case MovedBy.Swivelled by -> now.spins().getFirst().turns() / by.right().turns();
            case MovedBy.Floating by -> 0;
            case MovedBy.Speeds by -> 0;
            case MovedBy.Winged by -> 0;
        };
    }
}
