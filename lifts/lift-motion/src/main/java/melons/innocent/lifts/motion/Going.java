package melons.innocent.lifts.motion;

/**
 * How a car goes, as one tick leaves it: one of three. Where it is, is how far over its lowest landing, in centimetres.
 */
public sealed interface Going {

    /**
     * It stands at a landing.
     *
     * @param at    which landing, from nothing for the lowest
     * @param open  how far its doors are open, from nothing to one
     * @param shuts whether they shut, or are shut; else they open, or stand open
     * @param stood how many ticks they have stood wide open
     */
    record Standing(int at, double open, boolean shuts, long stood) implements Going {

        /** At a landing, its doors shut. */
        public Standing(final int at) {
            this(at, 0, true, 0);
        }
    }

    /**
     * It is on its way, its doors shut.
     *
     * @param run  its way
     * @param to   the landing it goes to
     * @param gone how many ticks it has gone
     */
    record Running(Run run, int to, long gone) implements Going {
    }

    /**
     * It was stopped between landings by something in its way.
     *
     * @param far where it is
     * @param to  the landing it was going to
     */
    record Stopped(double far, int to) implements Going {
    }
}
