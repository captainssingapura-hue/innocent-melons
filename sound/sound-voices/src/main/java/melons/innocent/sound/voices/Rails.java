package melons.innocent.sound.voices;

/**
 * What is travelling in a {@link Tube} between two samples: the wave going toward its far end and the wave coming
 * back, each sample of the way, where the next sample goes in, and what the loss at its far end remembers. A value; it
 * is worked through a step as a copy of itself ({@link Running}).
 *
 * @param out    the wave going out, one place a sample
 * @param back   the wave coming back
 * @param at     where the next sample goes in
 * @param damped what the far end's loss remembers
 */
public record Rails(double[] out, double[] back, int at, double damped) {

    public Rails {
        if (out.length != back.length || out.length == 0 || at < 0 || at >= out.length) {
            throw new IllegalArgumentException("two waves of one length, and a place in them");
        }
        out = out.clone();
        back = back.clone();
    }

    @Override
    public double[] out() {
        return out.clone();
    }

    @Override
    public double[] back() {
        return back.clone();
    }

    /** It, to be worked through a step. */
    public Running running() {
        return new Running(out.clone(), back.clone(), at, damped);
    }

    /** The waves in a tube being worked through a step, sample by sample; then kept again as {@link Rails}. */
    public static final class Running {

        private final double[] out;
        private final double[] back;
        private int at;
        private double damped;

        private Running(final double[] out, final double[] back, final int at, final double damped) {
            this.out = out;
            this.back = back;
            this.at = at;
            this.damped = damped;
        }

        /**
         * A sample on, {@code into} fed in at the near end of {@code tube}: the pressure at its far end, what arrives
         * there and what is thrown back together, which is what it passes on.
         */
        public double passed(final double into, final Tube tube) {
            final double arriving = out[at];
            damped += tube.keeps() * (arriving - damped);
            final double thrown = tube.far() * damped;
            out[at] = tube.near() * back[at] + into;
            back[at] = thrown;
            at = at + 1 == out.length ? 0 : at + 1;
            return arriving + thrown;
        }

        /** It as it now stands, kept. */
        public Rails kept() {
            return new Rails(out, back, at, damped);
        }
    }
}
