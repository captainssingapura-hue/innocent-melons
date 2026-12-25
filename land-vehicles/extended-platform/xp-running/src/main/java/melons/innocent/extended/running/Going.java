package melons.innocent.extended.running;

/**
 * A vehicle's works at a moment.
 *
 * @param engine how its engine is
 * @param box    how its gearbox is
 * @param speed  how fast its wheels' treads go, in metres a second; less than nought backward
 * @param pushes how hard they push, in newtons; less than nought where the engine holds back
 */
public record Going(Engine engine, Box box, double speed, double pushes) implements Moment {

    /**
     * Its engine.
     *
     * @param revs  how fast it turns, in turns a minute
     * @param fires whether it runs by itself
     * @param open  how far its throttle is, a little behind the pedal
     * @param cut   how much longer the limiter keeps the fuel off, in seconds
     * @param fuel  the throttle as its cylinders get it: less while a gear is changed, none at the limiter
     * @param works how hard it works against the gearbox, a share of the most it could at those revs
     */
    public record Engine(double revs, boolean fires, double open, double cut, double fuel, double works) {

        /** Stopped. */
        public Engine() {
            this(0, false, 0, 0, 0, 0);
        }
    }

    /**
     * Its gearbox, and the transfer case behind it.
     *
     * @param lever  what the lever has it do
     * @param gear   the gear it is in, or is leaving: minus one reverse, nought none
     * @param next   the one it is going into, the same where it is not changing
     * @param left   how much longer that takes, in seconds
     * @param since  how long since it last changed
     * @param locked whether its converter is
     * @param turned how fast its first shaft turns, in turns a minute
     * @param axles  which axles are driven
     */
    public record Box(Lever lever, int gear, int next, double left, double since, boolean locked, double turned,
                      Axles axles) {

        /** Parked. */
        public Box() {
            this(Lever.P, 0, 0, 0, 0, false, 0, Axles.REAR);
        }

        /** Whether it is changing gear. */
        public boolean changing() {
            return left > 0;
        }

        /** What its instruments show: P, R or N; or the gear it is in or going into. */
        public String shown() {
            return lever.ahead() ? Integer.toString(next) : lever.name();
        }
    }

    /** Parked, its engine off. */
    public Going() {
        this(new Engine(), new Box(), 0, 0);
    }

    @Override
    public Going going() {
        return this;
    }

    /** How fast it goes, in kilometres an hour. */
    public double kmh() {
        return speed * 3.6;
    }

    /** What it does at its wheels, in kilowatts. */
    public double kilowatts() {
        return pushes * speed / 1_000;
    }
}
