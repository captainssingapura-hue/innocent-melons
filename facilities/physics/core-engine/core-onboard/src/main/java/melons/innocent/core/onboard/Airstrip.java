package melons.innocent.core.onboard;

import melons.innocent.core.motion.Spot;

/**
 * Where aeroplanes take off and land, as whoever flies there is told of it beforehand: straight, and as steep from end
 * to end. In metres.
 *
 * @param name  what it is called
 * @param first the middle of its one end, as the world has it
 * @param last  the middle of its other
 * @param wide  how wide it is
 * @param on    how it is used from its first end to its last
 * @param back  how from its last to its first
 */
public record Airstrip(String name, Spot first, Spot last, double wide, Use on, Use back) {

    /**
     * How it is used one way.
     *
     * @param glides how steeply it is come down to, in radians
     * @param landed whether it is landed on that way
     * @param left   whether it is taken off from that way
     */
    public record Use(double glides, boolean landed, boolean left) {

        public Use {
            if (!(glides > 0 && glides < 0.3)) {
                throw new IllegalArgumentException("nothing comes down so steeply: " + glides);
            }
        }
    }

    public Airstrip {
        if (!(wide > 0 && Math.hypot(last.across() - first.across(), last.along() - first.along()) > wide)) {
            throw new IllegalArgumentException("a strip is longer than it is wide");
        }
    }

    /** It from its first end to its last, or the other way. */
    public Way way(final boolean onwards) {
        return onwards ? new Way(this, true, first, last, on) : new Way(this, false, last, first, back);
    }

    /**
     * It, one way.
     *
     * @param of      it
     * @param onwards whether that is from its first end to its last
     * @param from    the end that comes first
     * @param to      the other
     * @param use     how it is used so
     */
    public record Way(Airstrip of, boolean onwards, Spot from, Spot to, Use use) {

        /** Which way it goes, to the right of the way along, in radians. */
        public double heading() {
            return Math.atan2(to.across() - from.across(), to.along() - from.along());
        }

        /** How far it is over the ground from end to end. */
        public double far() {
            return Math.hypot(to.across() - from.across(), to.along() - from.along());
        }

        /** How far beyond its first end {@code at} is; before that, less than nothing. */
        public double beyond(final Spot at) {
            return (at.across() - from.across()) * Math.sin(heading()) + (at.along() - from.along()) * Math.cos(
                    heading());
        }

        /** How far to the right of its middle line {@code at} is. */
        public double beside(final Spot at) {
            return (at.across() - from.across()) * Math.cos(heading()) - (at.along() - from.along()) * Math.sin(
                    heading());
        }

        /** How high it is so far beyond its first end; beyond either, as that end. */
        public double high(final double beyond) {
            return from.up() + (to.up() - from.up()) * Math.clamp(beyond / far(), 0, 1);
        }

        /** The spot so far beyond its first end, on its middle line, as high as that end or this. */
        public Spot at(final double beyond) {
            return new Spot(from.across() + beyond * Math.sin(heading()), high(beyond), from.along() + beyond * Math
                    .cos(heading()));
        }

        /** What it is called so: its name, and which way it goes in tens of degrees, as painted on it. */
        public String called() {
            final long tens = Math.round(Math.toDegrees(heading()) / 10);
            return String.format(java.util.Locale.ROOT, "%s %02d", of.name(), (tens % 36 + 35) % 36 + 1);
        }
    }
}
