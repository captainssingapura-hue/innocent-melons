package melons.innocent.grounds.pictures;

/**
 * A perimeter drawn on the ground to look for an area within: one of a few common shapes, its middle so far east and
 * north, in metres, and lying square to the compass.
 */
public sealed interface Perimeter {

    /** Whether the spot so far east and north is within it. */
    boolean holds(double east, double north);

    /** The box round it: its west and east edges, then its south and north. */
    double[] box();

    /** The same shape about the same middle, a third as far out: what is surely of whatever was meant by it. */
    Perimeter heart();

    /** A circle. */
    record Round(double east, double north, double out) implements Perimeter {

        @Override
        public boolean holds(final double east, final double north) {
            return Math.hypot(east - this.east, north - this.north) <= out;
        }

        @Override
        public double[] box() {
            return new double[] {east - out, east + out, north - out, north + out};
        }

        @Override
        public Perimeter heart() {
            return new Round(east, north, out / 3);
        }
    }

    /** An oval, so far out east and west and so far out north and south. */
    record Oval(double east, double north, double across, double along) implements Perimeter {

        @Override
        public Perimeter heart() {
            return new Oval(east, north, across / 3, along / 3);
        }

        @Override
        public boolean holds(final double east, final double north) {
            return Math.pow((east - this.east) / across, 2) + Math.pow((north - this.north) / along, 2) <= 1;
        }

        @Override
        public double[] box() {
            return new double[] {east - across, east + across, north - along, north + along};
        }
    }

    /** An oblong, a square where it is as far out each way. */
    record Oblong(double east, double north, double across, double along) implements Perimeter {

        @Override
        public Perimeter heart() {
            return new Oblong(east, north, across / 3, along / 3);
        }

        @Override
        public boolean holds(final double east, final double north) {
            return Math.abs(east - this.east) <= across && Math.abs(north - this.north) <= along;
        }

        @Override
        public double[] box() {
            return new double[] {east - across, east + across, north - along, north + along};
        }
    }
}
