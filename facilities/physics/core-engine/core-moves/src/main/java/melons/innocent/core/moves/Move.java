package melons.innocent.core.moves;

/**
 * A move that the surface ahead makes available: which it is, and where along the section it begins and lands. It says
 * what could be done, and does nothing.
 */
public sealed interface Move {

    /** Where along the section it begins, in centimetres. */
    double begins();

    /** Where along it the figure is when it is done. */
    double lands();

    /** It in a word or two. */
    String name();

    /** Along a surface that goes on without a break. */
    record Follow(double begins, double lands) implements Move {

        @Override
        public String name() {
            return "follow";
        }
    }

    /** Up or down by no more than a step, {@code by} centimetres. */
    record Step(double begins, double by) implements Move {

        @Override
        public double lands() {
            return begins;
        }

        @Override
        public String name() {
            return by > 0 ? "step up" : "step down";
        }
    }

    /** Over a gap onto something at about the same height, with no change of pace. */
    record Stride(double begins, double lands, Found onto) implements Move {

        @Override
        public String name() {
            return "stride across";
        }
    }

    /** Up onto something too high to step onto. */
    record Climb(double begins, double lands, Found onto) implements Move {

        @Override
        public String name() {
            return "climb";
        }
    }

    /** Off the surface, going as it goes: what follows is free fall's. */
    record Leave(double begins) implements Move {

        @Override
        public double lands() {
            return begins;
        }

        @Override
        public String name() {
            return "leave";
        }
    }
}
