package melons.innocent.powertrain.gearing;

/** A gearbox that an engine hauls through, by how it goes from one gear to the next. */
public sealed interface Gears {

    /** Its gears. */
    Ladder ladder();

    /** The same, but for {@code other} gears in it. */
    Gears with(Ladder other);

    /** For how long nothing pulls while it changes, or as good as, in seconds. */
    double loses();

    /**
     * One clutch, let go of to change: the engine is eased off, the one gear taken out and the next put in, and the
     * engine taken up again.
     *
     * @param ladder its gears
     * @param clutch what joins it to the engine
     * @param moves  how long one gear takes to be out and the next in, at least, in seconds
     * @param closes how long the clutch takes to close after that, in seconds
     * @param waits  whether it waits for the engine to turn as the next gear has it, as one that changes by itself
     *                does; else the clutch brings it there, as a driver's foot lets it
     */
    record OneClutch(Ladder ladder, Clutch clutch, double moves, double closes, boolean waits) implements Gears {

        public OneClutch {
            if (!(moves > 0 && closes > 0)) {
                throw new IllegalArgumentException("some time to change in: " + moves + ", " + closes);
            }
        }

        @Override
        public OneClutch with(final Ladder other) {
            return new OneClutch(other, clutch, moves, closes, waits);
        }

        @Override
        public double loses() {
            return 2 * (moves + closes);
        }
    }

    /**
     * Two clutches, the odd gears behind one and the even behind the other: the next gear is in already, and the one
     * clutch hands over to the other, the engine never let go of.
     *
     * @param ladder  its gears
     * @param clutch  either clutch
     * @param crosses how long the one takes to hand over to the other, in seconds
     */
    record TwoClutches(Ladder ladder, Clutch clutch, double crosses) implements Gears {

        @Override
        public TwoClutches with(final Ladder other) {
            return new TwoClutches(other, clutch, crosses);
        }

        @Override
        public double loses() {
            return crosses;
        }
    }

    /**
     * An automatic: oil between it and the engine, until a clutch locks that; its gears always in mesh, one held as
     * another is let go.
     *
     * @param ladder    its gears
     * @param converter what the oil is in
     * @param crosses   how long the one takes to go over to the other, in seconds
     */
    record Automatic(Ladder ladder, Converter converter, double crosses) implements Gears {

        @Override
        public Automatic with(final Ladder other) {
            return new Automatic(other, converter, crosses);
        }

        @Override
        public double loses() {
            return crosses;
        }
    }
}
