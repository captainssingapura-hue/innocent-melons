package melons.innocent.road.objects;

import melons.innocent.core.laid.Laid;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Placed;
import melons.innocent.core.sheet.Line;
import melons.innocent.core.sheet.Round;
import melons.innocent.road.bridge.Carried;
import melons.innocent.road.bridge.Helix;
import melons.innocent.road.bridge.Spiral;

import java.util.ArrayList;
import java.util.List;

/**
 * A spiral ramp as objects of the core's world, from the road works' own description of it. Its deck, the road on
 * it and its two parapets are each one solid laid along its helix for as many turns as it has: nothing is cut
 * into pieces, and a spot under an upper turn is over a lower one. At each station round it a beam is laid under
 * each turn that passes there, a column stands outside it up to the topmost beam, and inside it another, or the
 * wall of its core, which is one ring standing on the ground.
 *
 * <p>What stands where follows the road works' spiral exactly, and the sizes are copied from it, the road works
 * keeping them to themselves: when the road works say their pieces by their bounds, this copy goes.
 *
 * @param name   what the spiral is called, which each piece's name begins with
 * @param spiral the road works' spiral ramp
 */
public record Spiralled(String name, Spiral spiral) {

    /** The road works' spiral's own figures, in centimetres. */
    static final double BAY = 1_500;
    static final double COLUMN = 80;
    static final double GAP = 50;
    static final double BEAM_DEEP = 100;
    static final double BEAM_ALONG = 80;
    static final double WALL = 40;
    static final double SHORTEST = 50;

    /** The spiral's pieces. */
    public List<Piece> pieces() {
        final Line line = new Lined(spiral.line()).line();
        final Decked deck = new Decked(name, spiral.section(), line, spiral.depth());
        final Upheld upheld = new Upheld(spiral.line(), line, spiral.depth(), spiral.ground());
        final List<Piece> pieces = new ArrayList<>(deck.pieces());
        final List<Double> stations = stations();
        for (int station = 0; station < stations.size(); station++) {
            pieces.addAll(station(upheld, deck.half(), name + " station " + (station + 1), stations.get(station)));
        }
        if (spiral.carried() == Carried.CORE && line instanceof Round round) {
            pieces.add(core(upheld, round));
        }
        return pieces;
    }

    /** Where round the spiral its stations are, in radians from its start: evenly, and where it ends. */
    private List<Double> stations() {
        final Helix helix = spiral.helix();
        final int n = Math.max(4, (int) Math.round(2 * Math.PI * helix.radius() / BAY));
        final List<Double> stations = new ArrayList<>();
        for (int k = 0; k < n; k++) {
            stations.add(2 * Math.PI * k / n);
        }
        final double end = helix.round(helix.length()) % (2 * Math.PI);
        if (stations.stream().noneMatch(a -> Math.abs(a - end) < 1e-6 || Math.abs(a - end) > 2 * Math.PI - 1e-6)) {
            stations.add(end);
        }
        return stations;
    }

    /** A station so far round: a beam under each turn that passes it, or a plinth, and its columns. */
    private List<Piece> station(final Upheld upheld, final double half, final String called, final double a) {
        final Helix helix = spiral.helix();
        final boolean core = spiral.carried() == Carried.CORE;
        final double out = -(half + GAP + COLUMN);
        final double in = core ? half + GAP + WALL : half + GAP + COLUMN;
        final List<Piece> pieces = new ArrayList<>();
        double top = Double.NEGATIVE_INFINITY;
        double at = 0;
        int pass = 0;
        for (double s = a * helix.radius(); s <= helix.length() + 1e-6; s += 2 * Math.PI * helix.radius()) {
            final double far = Math.min(s, helix.length());
            final double s0 = Math.max(0, far - BEAM_ALONG / 2);
            final double s1 = Math.min(helix.length(), far + BEAM_ALONG / 2);
            final double bottom = upheld.under(far) - BEAM_DEEP;
            pass++;
            if (bottom - Math.max(upheld.ground(far, out), upheld.ground(far, in)) >= SHORTEST) {
                pieces.add(upheld.laid(called + " beam " + pass, out, in, s0, s1, BEAM_DEEP));
                top = Math.max(top, bottom + BEAM_DEEP / 2);
                at = far;
            } else {
                upheld.footed(called + " plinth " + pass, -half, half, s0, s1).ifPresent(pieces::add);
            }
        }
        if (top > Double.NEGATIVE_INFINITY) {
            pieces.add(upheld.upright(called + " outer column", at, out + COLUMN / 2, COLUMN, COLUMN, top));
            if (!core) {
                pieces.add(upheld.upright(called + " inner column", at, in - COLUMN / 2, COLUMN, COLUMN, top));
            }
        }
        return pieces;
    }

    /** The core's wall: one ring round the spiral's middle, standing on the ground up to under its top turn. */
    private Piece core(final Upheld upheld, final Round round) {
        final Helix helix = spiral.helix();
        final double outside = spiral.core();
        final double foot = upheld.ground(0, helix.radius());
        final double top = upheld.under(helix.length()) - BEAM_DEEP / 2;
        final Round ring = new Round(new Spot(round.middle().across(), foot, round.middle().along()),
                outside - WALL / 2, 0, 1, 0);
        return new Piece(name + " core", new Laid(ring, 0, ring.length(), -WALL / 2, WALL / 2, 0, top - foot),
                new Placed(new Spot(0, 0, 0)));
    }
}
