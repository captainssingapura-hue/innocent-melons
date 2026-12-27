package melons.innocent.extended.running;

import melons.innocent.powertrain.running.EngineNow;

/**
 * A vehicle's works at a moment.
 *
 * @param engine how its engine is
 * @param box    how its gearbox is
 * @param speed  how fast its wheels' treads go, in metres a second; less than nought backward
 * @param pushes how hard they push, in newtons; less than nought where the engine holds back
 */
public record Going(EngineNow engine, Box box, double speed, double pushes) implements Moment {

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
        this(new EngineNow(), new Box(), 0, 0);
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
