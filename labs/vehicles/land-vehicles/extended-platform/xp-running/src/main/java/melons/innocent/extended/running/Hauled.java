package melons.innocent.extended.running;

import melons.innocent.powertrain.running.Stood;

/**
 * An engine hauling through its gearbox at a moment.
 *
 * @param stood  how the engine is, and how hard the gearbox holds it back
 * @param box    how the gearbox is
 * @param speed  how fast what it hauls goes, in metres a second
 * @param pushes how hard the wheels push it, in newtons; less than nought where the engine holds it back
 */
public record Hauled(Stood stood, Box box, double speed, double pushes) {

    /** What a gearbox is doing. */
    public enum Stage {
        /** It is in gear: its clutch closed, or slipping as it moves off or stops. */
        IN,
        /** It is about to change: the engine is being eased off. */
        EASING,
        /** One gear out, the next to go in: the engine is brought to the speed for it, by itself. */
        MATCHING,
        /** The next gear is in, and its clutch closing. */
        CLOSING,
        /** Going over from one gear to the next, the engine never let go of. */
        CROSSING
    }

    /**
     * The gearbox.
     *
     * @param gear   the gear it is in, or was in last
     * @param next   the one it is going into, the same where it is not changing
     * @param stage  what it is doing
     * @param since  for how long, in seconds
     * @param closed how far its clutch is closed, a share of one
     * @param locked whether that no longer slips
     * @param turned how fast its first shaft turns, in turns a minute
     */
    public record Box(int gear, int next, Stage stage, double since, double closed, boolean locked, double turned) {

        /** In first, nothing turning. */
        public Box() {
            this(1, 1, Stage.IN, 0, 0, false, 0);
        }

        /** Whether it is changing gear. */
        public boolean changing() {
            return stage != Stage.IN;
        }

        /** Doing something else from now on, {@code in} one gear and on its way to {@code next}. */
        Box to(final Stage now, final int in, final int then) {
            return new Box(in, then, now, 0, closed, locked, turned);
        }

        /** The same, {@code seconds} on. */
        Box on(final double seconds) {
            return new Box(gear, next, stage, since + seconds, closed, locked, turned);
        }

        /** The same, its clutch closed so far. */
        Box closed(final double share) {
            return new Box(gear, next, stage, since, share, locked, turned);
        }

        /** The same, its clutch holding or not, its first shaft turning so fast. */
        Box joined(final boolean holds, final double shaft) {
            return new Box(gear, next, stage, since, holds ? 1 : locked ? 0 : closed, holds, shaft);
        }
    }

    /** Standing, the engine off. */
    public Hauled() {
        this(new Stood());
    }

    /** Standing, the engine as {@code stood} has it. */
    public Hauled(final Stood stood) {
        this(stood, new Box(), 0, 0);
    }

    /** How fast it goes, in kilometres an hour. */
    public double kmh() {
        return speed * 3.6;
    }
}
