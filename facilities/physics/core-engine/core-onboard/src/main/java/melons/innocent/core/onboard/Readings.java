package melons.innocent.core.onboard;

import melons.innocent.core.flying.Flight;
import melons.innocent.core.motion.Spot;

/**
 * What an aeroplane's own instruments say of how it goes: in metres and radians, a second.
 *
 * @param speed   how fast it goes through the air
 * @param climbs  how fast it goes up
 * @param high    how high it is, as the world has heights
 * @param heading which way it points, to the right of the way along
 * @param pitch   how far its nose is up
 * @param bank    how far it leans to the right
 * @param noses   how fast its nose comes up
 * @param rolls   how fast it leans further to the right
 * @param yaws    how fast its nose goes to the right
 * @param slips   how far to the right of where it points it goes
 * @param at      where it is, as the world has it
 * @param goes    how fast it goes over the ground, and which way
 * @param rolling whether any of its wheels bears on the ground
 */
public record Readings(double speed, double climbs, double high, double heading, double pitch, double bank,
                       double noses, double rolls, double yaws, double slips, Spot at, Spot goes, boolean rolling) {

    /** Slower than this it is said to slip nowhere, in metres a second. */
    private static final double SLOW = 5;

    /** Those of {@code now}. */
    public Readings(final Flight now) {
        this(now, now.ahead(), now.moves().turned().turned(new Spot(1, 0, 0)), now.moves().turned().back().turned(now
                .moves().spins()), now.moves().goes());
    }

    private Readings(final Flight now, final Spot ahead, final Spot right, final Spot own, final Spot goes) {
        this(goes.length(), goes.up(), now.nought().up(), Math.atan2(ahead.across(), ahead.along()), Math.asin(Math
                .clamp(ahead.up(), -1, 1)), Math.atan2(-right.up(), now.over().up()), -own.across(), -own.along(), own
                        .up(), Math.atan2(goes.dot(right), Math.max(SLOW, goes.dot(ahead))), now.nought(), goes, now
                                .rolls().stream().anyMatch(wheel -> wheel.in() > 0));
    }

    /** How fast it goes over the ground. */
    public double over() {
        return Math.hypot(goes.across(), goes.along());
    }

    /** Which way it goes over the ground; hardly going, the way it points. */
    public double track() {
        return over() < SLOW ? heading : Math.atan2(goes.across(), goes.along());
    }

    /** How steeply it goes up. */
    public double path() {
        return Math.asin(Math.clamp(climbs / Math.max(SLOW, speed), -1, 1));
    }
}
