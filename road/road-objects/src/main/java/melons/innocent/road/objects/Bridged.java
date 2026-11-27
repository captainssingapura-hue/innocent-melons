package melons.innocent.road.objects;

import melons.innocent.core.sheet.Line;
import melons.innocent.road.bridge.Bridge;
import melons.innocent.road.bridge.Piers;

import java.util.ArrayList;
import java.util.List;

/**
 * A bridge as objects of the core's world, from the road works' own description of it: its deck with the road on
 * it and a parapet each side, laid along its course in one piece each; at each pier a cap laid under the deck and
 * a column or two standing on the ground, or a plinth where the deck is too low for a column; and an abutment at
 * its start, and at its far end where it has one. A ramp, a viaduct and a flyover are all bridges.
 *
 * <p>What stands where follows the road works' bridge exactly, and the sizes of its piers and abutments are
 * copied from it, the road works keeping them to themselves: when the road works say their pieces by their
 * bounds, this copy goes.
 *
 * @param name   what the bridge is called, which each piece's name begins with
 * @param bridge the road works' bridge
 * @param far    whether it has an abutment at its far end too
 */
public record Bridged(String name, Bridge bridge, boolean far) {

    /** The road works' bridge's own figures, in centimetres: a pier's cap, its columns, an abutment. */
    static final double CAP_DEEP = 150;
    static final double CAP_ALONG = 250;
    static final double CAP_IN = 100;
    static final double SINGLE_ACROSS = 300;
    static final double SINGLE_ALONG = 200;
    static final double TWIN = 160;
    static final double TWIN_IN = 300;
    static final double ABUTMENT = 150;
    static final double SHORTEST = 50;

    /** The bridge's pieces. */
    public List<Piece> pieces() {
        final Line line = new Lined(bridge.course()).line();
        final Decked deck = new Decked(name, bridge.section(), line, bridge.depth());
        final Upheld upheld = new Upheld(bridge.course(), line, bridge.depth(), bridge.ground());
        final List<Piece> pieces = new ArrayList<>(deck.pieces());
        for (int pier = 0; pier < bridge.piers().size(); pier++) {
            pieces.addAll(pier(upheld, deck.half(), name + " pier " + (pier + 1), bridge.piers().get(pier)));
        }
        final double length = bridge.course().length();
        upheld.footed(name + " abutment", -deck.half(), deck.half(), 0, ABUTMENT).ifPresent(pieces::add);
        if (far) {
            upheld.footed(name + " far abutment", -deck.half(), deck.half(), length - ABUTMENT, length)
                    .ifPresent(pieces::add);
        }
        return pieces;
    }

    /** A pier so far along: its cap and its columns, or a plinth where the deck is too low there. */
    private List<Piece> pier(final Upheld upheld, final double half, final String called, final double s) {
        final double length = bridge.course().length();
        final double s0 = Math.max(0, s - CAP_ALONG / 2);
        final double s1 = Math.min(length, s + CAP_ALONG / 2);
        final boolean single = bridge.kind() == Piers.SINGLE;
        final List<Double> at = single ? List.of(0.0) : List.of(-(half - TWIN_IN), half - TWIN_IN);
        final double along = single ? SINGLE_ALONG : TWIN;
        final double top = Math.max(upheld.under(Math.max(0, s - along / 2)),
                upheld.under(Math.min(length, s + along / 2))) - CAP_DEEP;
        final double highest = at.stream().mapToDouble(x -> upheld.ground(s, x)).max().orElseThrow();
        if (top - highest < SHORTEST) {
            return upheld.footed(called + " plinth", -half + CAP_IN, half - CAP_IN, s0, s1).map(List::of)
                    .orElse(List.of());
        }
        final List<Piece> pieces = new ArrayList<>();
        pieces.add(upheld.laid(called + " cap", -half + CAP_IN, half - CAP_IN, s0, s1, CAP_DEEP));
        for (int column = 0; column < at.size(); column++) {
            pieces.add(upheld.upright(called + " column " + (column + 1), s, at.get(column),
                    single ? SINGLE_ACROSS : TWIN, along, top));
        }
        return pieces;
    }
}
