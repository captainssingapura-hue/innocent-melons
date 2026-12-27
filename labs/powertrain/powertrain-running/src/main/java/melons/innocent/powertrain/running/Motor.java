package melons.innocent.powertrain.running;

/**
 * An engine as what it drives knows it.
 *
 * @param name    what it is called
 * @param pulling how hard it pulls, wide open
 * @param idle    how fast it idles, in turns a minute
 * @param limit   how fast its limiter lets it turn
 * @param drags   what turns it against its own friction and its shut throttle, in newton metres, standing
 * @param rising  how much more of that for each turn a minute
 * @param heavy   how hard it is to speed up, in kilogram square metres
 * @param starter what it is started by
 */
public record Motor(String name, Pulling pulling, double idle, double limit, double drags, double rising,
                    double heavy, Starter starter) {

    /** How much sooner than evenly the throttle opens with the pedal; how soon it no longer holds the engine back. */
    private static final double SOONER = 1.5;
    private static final double FREED = 4;

    public Motor {
        if (!(idle > 0 && limit > idle && drags > 0 && rising >= 0 && heavy > 0)) {
            throw new IllegalArgumentException(name + ": it idles, and turns faster than that");
        }
    }

    /** One started as a car's or a pickup's is. */
    public Motor(final String name, final Pulling pulling, final double idle, final double limit, final double drags,
                 final double rising, final double heavy) {
        this(name, pulling, idle, limit, drags, rising, heavy, new Starter());
    }

    /** What it takes to turn it at {@code revs}, its throttle shut and no fuel in it. */
    public double drag(final double revs) {
        return drags + rising * revs;
    }

    /** How much of all its fuel it is given, the pedal {@code down}. */
    public double fuel(final double down) {
        return 1 - Math.pow(1 - down, SOONER);
    }

    /** How hard it is held back at {@code revs}, given {@code fuel} of all it could have: less the more it has. */
    public double held(final double fuel, final double revs) {
        return Math.pow(1 - fuel, FREED) * drag(revs);
    }

    /** How hard it pulls at {@code revs}, so much given; less than nought where it is turned rather than turns. */
    public double made(final double fuel, final double revs) {
        return fuel * pulling.pull(revs) - held(fuel, revs);
    }
}
