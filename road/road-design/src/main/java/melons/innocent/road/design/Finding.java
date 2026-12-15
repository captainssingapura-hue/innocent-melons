package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Locale;

/**
 * Something wrong with a road as it is asked to be: what, along which stretch of it, and by how much at its worst.
 *
 * @param road    the road, by name
 * @param kind    what is wrong
 * @param from    how far along it begins, in centimetres
 * @param to      how far along it ends
 * @param worst   what it comes to at its worst
 * @param allowed what it may come to
 */
public record Finding(String road, Kind kind, double from, double to, double worst, double allowed)
        implements Scalar {

    private static final double METRE = 100;

    /** What may be wrong. */
    public enum Kind {
        STEEP("rises or falls by %.1f%% at an edge, and may by %.1f%%"),
        FOLDED("reaches %.2f of the way in to the middle of its bend, and must stop short of %.0f"),
        GRIP("leans on %.2f of its grip in a bend, and may on %.2f"),
        UNDRAINED("falls by %.2f%% at the most any way, and must by %.2f%% to drain"),
        CRAMPED("has changes %.0f cm long to make in %.0f"),
        SHALLOW("leaves %.0f cm for a bridge's deck, which wants %.0f"),
        ASTRAY("comes out %.0f cm off the lanes it joins, and may by %.0f"),
        LANES("has %.0f lanes more than are there where it leaves or joins, and may have %.0f");

        private final String said;

        Kind(final String said) {
            this.said = said;
        }
    }

    /** It, said. */
    public String said() {
        return String.format(Locale.ROOT, "%s, %.0f m to %.0f m along, " + kind.said, road, from / METRE, to / METRE,
                worst, allowed);
    }
}
