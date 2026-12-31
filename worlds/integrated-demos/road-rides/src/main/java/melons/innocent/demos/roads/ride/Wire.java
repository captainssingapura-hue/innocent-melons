package melons.innocent.demos.roads.ride;

import java.util.Optional;
import java.util.function.DoubleFunction;

/** What a fitting of a dashboard is wired to, as it now is: what is read of it, and what a hand can do to it. */
sealed interface Wire {

    /**
     * How a fitting shows it.
     *
     * @param share how far round a hand or a knob is, from nought to one
     * @param round whether that goes all the way round
     * @param lit   whether it is on
     * @param said  what it is, in letters and figures
     */
    record Shows(double share, boolean round, boolean lit, String said) {
    }

    Shows shows();

    /** The same after a hand has worked it so many times, further or back. */
    default Wire worked(final int by) {
        return this;
    }

    /** What a step is told for it to be as this has it, not as {@code was} has; nothing, where it is the same. */
    default Optional<String> told(final Wire was) {
        return Optional.empty();
    }

    /** Only read. */
    record Reads(Shows shows) implements Wire {

        /** So much between {@code least} and {@code most}. */
        Reads(final double now, final double least, final double most, final String said) {
            this(new Shows(Math.clamp((now - least) / (most - least), 0, 1), false, false, said));
        }
    }

    /**
     * Turned, a step at a time.
     *
     * @param word  what a step is told, the figure after it
     * @param value what it is at
     * @param range how far it goes
     * @param says  that in words
     */
    record Turned(String word, double value, Range range, DoubleFunction<String> says) implements Wire {

        /** From {@code least} to {@code most}, {@code step} at a time; or round, the most being the least again. */
        record Range(double least, double most, double step, boolean round) {

            private double on(final double from, final int by) {
                // to the next whole step, from wherever it was
                final double next = by > 0 ? (Math.floor(from / step + 1e-6) + by) * step : (Math.ceil(from / step
                        - 1e-6) + by) * step;
                return round ? least + ((next - least) % (most - least) + most - least) % (most - least) : Math.clamp(
                        next, least, most);
            }
        }

        @Override
        public Turned worked(final int by) {
            return by == 0 ? this : new Turned(word, range.on(value, by), range, says);
        }

        @Override
        public Optional<String> told(final Wire was) {
            return was instanceof Turned before && before.value == value ? Optional.empty() : Optional.of(word + Math
                    .round(value));
        }

        @Override
        public Shows shows() {
            return new Shows((value - range.least) / (range.most - range.least), range.round, false, says.apply(
                    value));
        }
    }

    /**
     * Pressed or thrown: on, or off.
     *
     * @param on   what a step is told for it to be on
     * @param off  and off
     * @param lit  whether it is
     * @param said what it is about, in words
     */
    record Pressed(String on, String off, boolean lit, String said) implements Wire {

        @Override
        public Pressed worked(final int by) {
            return by == 0 ? this : new Pressed(on, off, !lit, said);
        }

        @Override
        public Optional<String> told(final Wire was) {
            return was instanceof Pressed before && before.lit == lit ? Optional.empty() : Optional.of(lit ? on : off);
        }

        @Override
        public Shows shows() {
            return new Shows(lit ? 1 : 0, false, lit, said);
        }
    }
}
