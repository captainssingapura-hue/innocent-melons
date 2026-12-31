package melons.innocent.core.onboard;

import java.util.stream.IntStream;

import melons.innocent.core.air.Air;
import melons.innocent.core.flying.Flight;
import melons.innocent.core.motion.Spot;

/**
 * What an aeroplane's own instruments say of how it goes: in metres and radians, a second.
 *
 * @param speed   how fast it goes through the air, as an instrument has it that is blown by that: what lifts it,
 *                however thin the air is
 * @param fast    how fast it truly goes through it
 * @param climbs  how fast it goes up
 * @param high    how high it is, as the world has heights
 * @param heading which way it points, to the right of the way along
 * @param pitch   how far its nose is up
 * @param bank    how far it leans to the right
 * @param noses   how fast its nose comes up
 * @param rolls   how fast it leans further to the right
 * @param yaws    how fast its nose goes to the right
 * @param slips   how far to the right of where it points it goes through the air
 * @param at      where it is, as the world has it
 * @param goes    how fast it goes over the ground, and which way
 * @param wind    how the air goes over the ground, and which way
 * @param under   what it is over, near the ground
 * @param rolling whether any of its wheels bears on the ground
 * @param ready   whether it may be let roll to take off
 * @param run     how many of its engines run, of all: one, they all do
 * @param mass    how heavy it is, in kilograms, by what it has burnt; nought, where that is not told
 * @param flaps   how far its flaps have come down, from nought to one; not told, all the way
 * @param nears   how near its wing is to stalling, of all it takes
 */
public record Readings(double speed, double fast, double climbs, double high, double heading, double pitch, double bank,
                       double noses, double rolls, double yaws, double slips, Spot at, Spot goes, Spot wind, Under
                               under, boolean rolling, boolean ready, double run,
                       double mass, double flaps, double nears) {

    /** Slower than this it is said to slip nowhere, in metres a second. */
    private static final double SLOW = 5;

    /** Of one that is always ready to, its engines running. */
    public Readings(final double speed, final double fast, final double climbs, final double high, final double heading,
                    final double pitch, final double bank, final double noses, final double rolls, final double yaws,
                    final double slips, final Spot at, final Spot goes, final Spot wind, final Under under,
                    final boolean rolling) {
        this(speed, fast, climbs, high, heading, pitch, bank, noses, rolls, yaws, slips, at, goes, wind, under, rolling,
                true, 1, 0, 1, 0);
    }

    /** Those of {@code now}. */
    public Readings(final Flight now) {
        this(now, now.ahead(), now.moves().turned().turned(new Spot(1, 0, 0)), now.moves().turned().back().turned(now
                .moves().spins()), now.through());
    }

    private Readings(final Flight now, final Spot ahead, final Spot right, final Spot own, final Spot goes) {
        this(goes.length() * Math.sqrt(now.air().thick() / Air.USUAL), goes.length(), now.moves().goes().up(),
                now.nought().up(), Math.atan2(ahead.across(), ahead.along()), Math.asin(Math .clamp(ahead.up(), -1,
                        1)), Math.atan2(-right.up(), now.over().up()), -own.across(), -own.along(), own .up(),
                                Math.atan2(goes.dot(right), Math.max(SLOW, goes.dot(ahead))), now.nought(),
                                        now.moves().goes(), now.air().goes(), new Under(now),
                                                now.rolls().stream().anyMatch(wheel -> wheel.in() > 0), now.ready(),
                                                        now.supply().steady() > 0 ? IntStream.range(0,
                                                                now.craft().fans().size())
                                                                        .filter(now.supply()::runs).count() / (double)
                                                                                now.craft().fans().size() : 0,
                                                                                        now.craft().mass(),
                                                                                                now.controls().flaps(),
                                                                                                        now.nears());
    }

    /** Whether any engine of it still runs. */
    public boolean powered() {
        return run > 0;
    }

    /** How fast it goes over the ground. */
    public double over() {
        return Math.hypot(goes.across(), goes.along());
    }

    /** Which way it goes over the ground; hardly going, the way it points. */
    public double track() {
        return over() < SLOW ? heading : Math.atan2(goes.across(), goes.along());
    }

    /** How fast it truly goes, as a share of how fast sound does there. */
    public double mach() {
        return fast / new Air(Air.USUAL * thin(), new Spot(0, 0, 0)).sound();
    }

    /** How heavy the air is, of what it is by the sea: as its two speeds tell. */
    double thin() {
        return fast > SLOW ? Math.clamp(speed * speed / fast / fast, 0.05, 1) : 1;
    }

    /** How steeply it goes up. */
    public double path() {
        return Math.asin(Math.clamp(climbs / Math.max(SLOW, fast), -1, 1));
    }
}
