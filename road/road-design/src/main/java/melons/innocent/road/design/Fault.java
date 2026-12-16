package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Locale;

/**
 * Something wrong between two roads of a network as it is said, so that it cannot be built without someone deciding
 * what is meant: where, and by how much. In centimetres.
 *
 * @param kind    what is wrong
 * @param road    the one road, by name
 * @param other   the other
 * @param from    from where along the one
 * @param to      to where
 * @param worst   what it comes to at its worst
 * @param allowed what it may come to
 */
public record Fault(Kind kind, String road, String other, double from, double to, double worst, double allowed)
        implements Scalar {

    private static final double METRE = 100;

    /** What may be wrong. */
    public enum Kind {
        /** Two run beside each other, or over each other, with no room between. */
        CLOSE("has %.1f m between it and %s, and must have %.1f"),
        /** One goes across another, and which is over is not said. */
        UNSAID("goes across %2$s, and which of the two is over is not said"),
        /** One is said to pass over another and does not go across it there. */
        NOWHERE("is said to pass over %2$s, and does not go across it there"),
        /** It ends, or begins, with more lanes than go on, and is too short for them to close, or open. */
        STOPS("is %.1f m wider than what goes on from it at %s, and has room to close %.1f");

        private final String said;

        Kind(final String said) {
            this.said = said;
        }
    }

    /** It, said. */
    public String said() {
        return String.format(Locale.ROOT, "%s, %.0f m to %.0f m along, ", road, from / METRE, to / METRE)
                + String.format(Locale.ROOT, kind.said, worst / METRE, other, allowed / METRE);
    }
}
