package melons.innocent.core.onboard;

import melons.innocent.core.air.Air;
import melons.innocent.core.flying.Controls;

/**
 * What moves an aeroplane's controls so that it goes as it is wanted to. From how it is to lean and climb it works out
 * how fast it is to roll and its nose to come up; from that how hard it is to be turned; and from that how far each
 * control is to be moved, the less the faster the air goes over the surfaces. What each has to be held at for the
 * aeroplane to go straight on it finds out as it goes ({@link Trims}).
 *
 * @param of what it knows of the aeroplane
 */
public record Hands(Figures of) {

    private static final double G = 9.81;
    /** How quickly it comes to lean as it is to, a second, and how fast it rolls at the most. */
    private static final double LEANS = 1.3;
    private static final double ROLLS = 0.45;
    /** How quickly it comes to climb as it is to, and how fast its nose goes at the most. */
    private static final double BENDS = 0.9;
    private static final double NOSES = 0.12;
    /** So near to stalling, of all it takes, an airliner's nose is brought up no more; and how quickly it is let
     * there. */
    private static final double NEAR = 0.9;
    private static final double KEEPS = 0.5;
    /** How easily it comes to that: one, never past it; and over how long it is seen how its way bends, in seconds. */
    private static final double EASY = 0.8;
    private static final double LATELY = 0.3;
    /** Going down faster than this near the ground, its nose is brought up faster. */
    private static final double SINKS = 3;
    private static final double HARDER = 1.6;
    /** How quickly it comes to turn as fast as it is to about each of its ways. */
    private static final double ROLLING = 6;
    private static final double PITCHING = 6;
    private static final double YAWING = 2.5;
    /** How quickly its nose is brought round to where it is to point, and how fast it goes at the most. */
    private static final double POINTS = 1.8;
    private static final double SWINGS = 0.35;
    /** How quickly its nose is brought to where it goes. */
    private static final double SLIPS = 0.8;
    /** How quickly it comes to its speed, and how hard it is hurried for that at the most, a second each second. */
    private static final double HURRIES = 0.3;
    private static final double HARDEST = 1.5;
    /** How quickly its nose is brought up, and how hard the pedals keep it from turning otherwise. */
    private static final double NODS = 1.5;
    private static final double STEADY = 3;
    /** How quickly it finds out how far they are to be pushed for it to go straight, the wind at its side. */
    private static final double HOLDS = 3;
    /** How far its wheel is turned by them, and how fast it rolls for half of that. */
    private static final double STEERS = 0.6;
    private static final double HALF = 7;
    /** How quickly it finds out where a control is to stand, and the power. */
    private static final double FINDS = 0.8;
    /** And how many times as quickly on its wheels, whose weight is on them till it lifts. */
    private static final double LIFTS = 3;
    private static final double FINDS_POWER = 0.12;
    /** With less of its power on than this it is not to go on. */
    private static final double IDLES = 0.05;

    /**
     * What they do at a moment.
     *
     * @param controls where the controls are to be
     * @param trims    what has been found out
     */
    public record Does(Controls controls, Trims trims) {
    }

    /** What they do, the aeroplane going as {@code now}, for it to go as {@code wanted}, a step of {@code seconds}. */
    public Does done(final Wanted wanted, final Readings now, final Trims trims, final double seconds) {
        final double blown = Math.max(now.speed(), 0.6 * of.speeds().lands());
        final double fast = Math.max(now.fast(), blown);
        final double hard = 0.5 * Air.USUAL * blown * blown;
        final double roll = roll(wanted, now, hard, fast);
        final double went = trims.went().orElse(now.path());
        final double pitch = pitch(wanted, now, (now.path() - went) / LATELY, hard, fast);
        final double yaw = yaw(wanted, now, hard, fast);
        final double power = power(wanted, now);
        final Trims next = new Trims(found(trims.pitch(), pitch, FINDS * seconds), found(trims.roll(), roll, FINDS / 4
                * seconds), found(trims.yaw(), yaw, FINDS / 2 * seconds), foundPower(trims.power(), power, (wanted
                        .speed() - now.speed()) / wanted.speed(), seconds)).gone(went + (now.path() - went) * Math.min(
                                1, seconds / LATELY));
        return new Does(new Controls(over(pitch + next.pitch()), over(roll + next.roll()), over(yaw + next.yaw()), Math
                .clamp(power + next.power(), 0, 1), wanted.flaps(), 0), next);
    }

    /**
     * What they do for it to go so along the ground: its wings kept level, its nose brought up so far, and turned by
     * its wheel and its rudder together.
     */
    Does rolled(final Rolling wanted, final Readings now, final Trims trims, final double seconds) {
        final double blown = Math.max(now.speed(), 0.6 * of.speeds().lands());
        final double fast = Math.max(now.fast(), blown);
        final double hard = 0.5 * Air.USUAL * blown * blown;
        final double noses = Math.clamp(NODS * (wanted.pitch() - now.pitch()), -NOSES, NOSES);
        final double pitch = of.turning().across() * PITCHING * (noses - now.noses()) / of.turned(hard).across();
        // a rotor that still lifts is laid flat, or it would draw it back
        final boolean flat = of.swings() > 0 && wanted.power() < IDLES && now.speed() < of.speeds().lands();
        final double level = roll(new Wanted(0, 0, 0, 0), now, hard, fast);
        final Trims next = new Trims(found(trims.pitch(), pitch, LIFTS * FINDS * seconds), trims.roll(),
                found(trims.yaw(), wanted.turns() - now.yaws(), HOLDS * seconds), Math.max(0.5, wanted.power()));
        return new Does(new Controls(flat ? -1 : over(pitch + next.pitch()), over(level + next.roll()),
                over(steered(wanted, now) + next.yaw()), wanted.power(), wanted.flaps(), wanted.brakes()), next);
    }

    /** How far the pedals are to be pushed: as its wheel would turn it at that speed, and more while it does not. */
    private double steered(final Rolling wanted, final Readings now) {
        final double rolls = Math.max(2, now.over());
        final double wheel = rolls * STEERS / (1 + Math.pow(rolls / HALF, 2)) / Math.max(1, Math.abs(of.wheels()));
        return wanted.turns() / Math.max(0.15, wheel) + STEADY * (wanted.turns() - now.yaws());
    }

    private double over(final double control) {
        return Math.clamp(control, -1, 1);
    }

    private double roll(final Wanted wanted, final Readings now, final double hard, final double fast) {
        final double rolls = Math.clamp(LEANS * Math.IEEEremainder(wanted.bank() - now.bank(), 2 * Math.PI), -ROLLS,
                ROLLS);
        return (of.turning().along() * ROLLING * (rolls - now.rolls()) + hard * of.damps().along() * rolls / fast) / of
                .turned(hard).along();
    }

    /**
     * Its nose brought up as fast as bends its way to where it is to climb, and as it has to come up in a bend; held
     * back while its way is {@code bent} there already, or what is long in coming after its nose would go past.
     */
    private double pitch(final Wanted wanted, final Readings now, final double bent, final double hard,
                         final double fast) {
        final double path = Math.asin(Math.clamp(wanted.climbs() / fast, -0.5, 0.5));
        final double bends = G / fast * Math.tan(now.bank()) * Math.sin(now.bank());
        final double eases = Math.max(0, 2 * EASY * Math.sqrt(BENDS * of.late(hard, fast)) - 1);
        final double noses = Math.clamp(BENDS * (path - now.path()) - eases * bent, -NOSES, near(now) ? HARDER * NOSES
                : NOSES) + bends;
        // an airliner's wing is kept from stalling, whatever is asked of it
        final double kept = of.slippery() ? Math.min(noses, KEEPS * (NEAR - now.nears())) : noses;
        return (of.turning().across() * PITCHING * (kept - now.noses()) + hard * of.damps().across() * bends / fast)
                / of.turned(hard).across();
    }

    private boolean near(final Readings now) {
        return now.under().far() < Double.POSITIVE_INFINITY && now.climbs() < -SINKS;
    }

    /** Its nose brought round as fast as the bend it leans for goes, and to where it goes, or to where it is to point.
     * */
    private double yaw(final Wanted wanted, final Readings now, final double hard, final double fast) {
        final double yaws = wanted.points().isPresent() ? Math.clamp(POINTS * Math.IEEEremainder(wanted.points()
                .getAsDouble() - now.heading(), 2 * Math.PI), -SWINGS, SWINGS) : G / fast * Math.sin(now.bank()) *
                        Math.cos(now.pitch()) + SLIPS * now.slips();
        return of.turning().up() * YAWING * (yaws - now.yaws()) / hard / of.gives().up();
    }

    /** What it takes to climb so and to come to its speed, of all its power, beside what it takes to go on. */
    private double power(final Wanted wanted, final Readings now) {
        final double hurries = Math.clamp(HURRIES * (wanted.speed() - now.speed()), -HARDEST, HARDEST);
        return of.mass() * (G * wanted.climbs() / Math.max(1, now.fast()) + hurries) / of.pulls().all(now);
    }

    private double found(final double trim, final double more, final double share) {
        return over(trim + share * Math.clamp(more, -0.5, 0.5));
    }

    /** Not while it can give no more, nor less: that says nothing of what it takes. */
    private double foundPower(final double trim, final double more, final double slow, final double seconds) {
        final double all = trim + more;
        final boolean spent = all > 1 && slow > 0 || all < 0 && slow < 0;
        return spent ? trim : Math.clamp(trim + FINDS_POWER * Math.clamp(5 * slow, -1, 1) * seconds, 0, 1);
    }
}
