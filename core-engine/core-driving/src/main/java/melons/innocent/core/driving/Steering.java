package melons.innocent.core.driving;

/**
 * The layer before a driving engine that makes two held keys into a turn, for a machine that leans: a key held asks
 * a pull across the way it goes, a share of the world's own pull, the less the faster it goes; it comes to that over a
 * time, the longer the faster it goes, and comes back faster when the key is let go; and the lean that balances that
 * pull is what the engine is then told to lean to, as a share of the most it may. So a key held is a bend of a
 * sensible tightness at any speed and a key tapped a gentle one, where a key that asked the lean itself asked all the
 * machine could lean. It is no part of an engine, which is told only the amount. In metres and seconds.
 *
 * @param pull   how hard a key held all the way pulls across at a crawl, as a share of the world's pull
 * @param calm   how much less it pulls at the top speed, as a share of that
 * @param top    the speed at which it is calmest, and slowest to turn in
 * @param in     how long a key held takes to come to all the way at a crawl
 * @param slower how much longer it takes at the top speed
 * @param back   how many times as fast it comes back when let go, or asked the other way
 */
public record Steering(double pull, double calm, double top, double in, double slower, double back) {

    public Steering {
        if (!(pull > 0 && calm >= 0 && calm < 1 && top > 0 && in > 0 && slower >= 0 && back > 0)) {
            throw new IllegalArgumentException("a steering by keys must pull, turn in over a time and come back");
        }
    }

    /** A motorcycle's, to be set by eye: 0.7 of the world's pull at a crawl and half as much less at 50 m/s. */
    public Steering() {
        this(0.7, 0.5, 50, 0.5, 0.7, 2);
    }

    /** How hard a key held all the way pulls across going {@code speed}, as a share of the world's pull. */
    public double asks(final double speed) {
        final double share = Math.min(1, Math.abs(speed) / top);
        return pull * (1 - calm * share * share);
    }

    /** How long a key held takes to come to all the way going {@code speed}. */
    public double turnIn(final double speed) {
        final double share = Math.min(1, Math.abs(speed) / top);
        return in + slower * share * share;
    }

    /**
     * How far the keys have it turned a tick on from {@code now}, {@code less} or {@code more} held, going
     * {@code speed}, for {@code seconds}: minus one to one, to the side of {@code more} as it is more.
     */
    public double turned(final double now, final boolean less, final boolean more, final double speed,
                         final double seconds) {
        final int asked = (more ? 1 : 0) - (less ? 1 : 0);
        final boolean backing = Math.abs(asked) < Math.abs(now) || asked * now < 0;
        final double rate = (backing ? back : 1) / turnIn(speed) * seconds;
        return Math.clamp(now + Math.clamp(asked - now, -rate, rate), -1, 1);
    }

    /**
     * What an engine that is told a share of the most it may pull across is told, turned {@code turned} going
     * {@code speed}: the pull asked over the most it may pull to that side, {@code right} or {@code left}, each as a
     * share of the world's pull; minus one to one. A car is told so.
     */
    public double across(final double turned, final double speed, final double right, final double left) {
        final double asked = turned * asks(speed);
        final double room = asked >= 0 ? right : left;
        return room <= 0 ? 0 : Math.clamp(asked / room, -1, 1);
    }

    /** How far it leans from upright in balance, turned {@code turned} going {@code speed}, in radians. */
    public double lean(final double turned, final double speed) {
        return Math.atan(turned * asks(speed));
    }

    /**
     * What an engine that is told its lean is told, turned {@code turned} going {@code speed}: the lean that balances
     * the pull asked, as a share of the most it may lean from the road, {@code most}, the road falling {@code bank}
     * across to its right, both in radians; minus one to one.
     */
    public double told(final double turned, final double speed, final double most, final double bank) {
        final double lean = lean(turned, speed);
        final double room = lean >= 0 ? most + bank : most - bank;
        return room <= 0 ? 0 : Math.clamp(lean / room, -1, 1);
    }
}
