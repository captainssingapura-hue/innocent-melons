package melons.innocent.singapore.making;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Separation;
import melons.innocent.road.tracing.Trace;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Where one road passes over another: wherever their mapped lines cross at no place they share, the one on the higher
 * layer over the other.
 */
record Crossings() implements StatelessFunctionalObject {

    /** How large the squares are that the island is looked through by. */
    private static final double SQUARE = 20_000;

    /** A chord of a chain's line, and the layer it is on. */
    private record Chord(Chain chain, Trace.Place from, Trace.Place to, Set<String> nodes, int layer) {
    }

    /** Them; and to {@code unsaid}, each crossing the map does not say which is over. */
    List<Separation> of(final List<Chain> chains, final Map<String, Line> lines, final List<String> unsaid) {
        final Map<Long, List<Chord>> squares = new HashMap<>();
        final List<Separation> separations = new ArrayList<>();
        final Set<Set<Chord>> seen = new HashSet<>();
        for (final Chain chain : chains) {
            for (final Way way : chain.ways()) {
                for (int k = 1; k < way.places().size(); k++) {
                    final Chord chord = new Chord(chain, way.places().get(k - 1), way.places().get(k),
                            Set.of(way.nodes().get(k - 1), way.nodes().get(k)), way.layer());
                    for (final long square : squares(chord)) {
                        final List<Chord> there = squares.computeIfAbsent(square, s -> new ArrayList<>());
                        for (final Chord other : there) {
                            if (other.chain() != chain && cross(chord, other) && seen.add(Set.of(chord, other))) {
                                crossed(chord, other, lines, separations, unsaid);
                            }
                        }
                        there.add(chord);
                    }
                }
            }
        }
        return separations;
    }

    private void crossed(final Chord one, final Chord other, final Map<String, Line> lines,
                         final List<Separation> separations, final List<String> unsaid) {
        if (one.layer() == other.layer()) {
            unsaid.add(one.chain().name() + " and " + other.chain().name());
            return;
        }
        final Chord upper = one.layer() > other.layer() ? one : other;
        final Chord lower = upper == one ? other : one;
        separations.add(new Separation("crossing " + (separations.size() + 1), upper.chain().name(),
                lower.chain().name(), new Given.Stated<>(near(lines.get(upper.chain().name()),
                where(one, other))), new Given.Derived<>()));
    }

    /** About how far along a line a place is. */
    private double near(final Line line, final Trace.Place place) {
        double at = 0;
        double along = 0;
        double least = Double.POSITIVE_INFINITY;
        for (final Way way : line.chain().ways()) {
            for (int k = 0; k < way.places().size(); k++) {
                along += k == 0 ? 0 : way.places().get(k).from(way.places().get(k - 1));
                if (way.places().get(k).from(place) < least) {
                    least = way.places().get(k).from(place);
                    at = along;
                }
            }
        }
        return line.beside(place, at * line.length() / line.chain().length());
    }

    private Set<Long> squares(final Chord chord) {
        final Set<Long> squares = new HashSet<>();
        final int steps = (int) Math.ceil(chord.from().from(chord.to()) / (SQUARE / 4)) + 1;
        for (int k = 0; k <= steps; k++) {
            final double x = chord.from().x() + (chord.to().x() - chord.from().x()) * k / steps;
            final double z = chord.from().z() + (chord.to().z() - chord.from().z()) * k / steps;
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    squares.add((Math.round(x / SQUARE) + i) * 1_000_000L + Math.round(z / SQUARE) + j);
                }
            }
        }
        return squares;
    }

    private boolean cross(final Chord a, final Chord b) {
        return a.nodes().stream().noneMatch(b.nodes()::contains) && side(a, b.from()) * side(a, b.to()) < 0
                && side(b, a.from()) * side(b, a.to()) < 0;
    }

    private Trace.Place where(final Chord a, final Chord b) {
        final double from = Math.abs(side(b, a.from()));
        final double t = from / (from + Math.abs(side(b, a.to())));
        return new Trace.Place(a.from().x() + t * (a.to().x() - a.from().x()),
                a.from().z() + t * (a.to().z() - a.from().z()));
    }

    private double side(final Chord chord, final Trace.Place place) {
        return (chord.to().x() - chord.from().x()) * (place.z() - chord.from().z())
                - (chord.to().z() - chord.from().z()) * (place.x() - chord.from().x());
    }
}
