package melons.innocent.core.moves;

/**
 * One piece of a {@link Section}, measured along it from where it was read from, in centimetres. There are three that a
 * surface is made of, a curve, a riser and a gap, and the end of what can be gone over at all.
 */
public sealed interface Stretch {

    /** Where along the section it begins. */
    double from();

    /** Where it ends. */
    double to();

    /**
     * A surface whose height goes on without a break, level or sloping, whoever provides it.
     *
     * @param from  where it begins
     * @param to    where it ends
     * @param first the surface where it begins
     * @param last  the surface where it ends
     */
    record Curve(double from, double to, Found first, Found last) implements Stretch {
    }

    /**
     * The surface going up or down at once, by no more than a step.
     *
     * @param from where
     * @param by   how much higher it is after it; less than nothing, lower
     */
    record Riser(double from, double by) implements Stretch {

        @Override
        public double to() {
            return from;
        }
    }

    /**
     * Nothing to stand on for a while, and then something: a gap between two tops, the body's own width before a wall
     * whose top can be reached, or both.
     *
     * @param from   the last place to stand before it
     * @param to     the first after it
     * @param up     how much higher it is after it
     * @param barred whether something stands in the way of a body going straight over at the height of its higher side
     * @param rises  whether there is room to rise to that height before it
     * @param onto   the surface after it
     * @param why    what keeps it from being stood on where it begins
     */
    record Gap(double from, double to, double up, boolean barred, boolean rises, Found onto, Why why)
            implements Stretch {

        /** How wide it is. */
        public double wide() {
            return to - from;
        }
    }

    /**
     * The end: nothing further on can be gone onto.
     *
     * @param from the last place to stand
     * @param why  what ends it
     */
    record End(double from, Why why) implements Stretch {

        @Override
        public double to() {
            return from;
        }
    }

    /** What ends a section. */
    enum Why {
        /** Nothing within a step down: what follows is a fall. */
        DROP,
        /** Something stands in the way. */
        BARRED,
        /** The surface goes on too steep. */
        STEEP,
        /** What is there is too narrow: a surface for both feet, or a gap for the body to fall into. */
        NARROW
    }
}
