package melons.innocent.road.survey;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;

import java.util.ArrayList;
import java.util.List;

/**
 * A part of a road, as a road of its own that lies where that does: called the same, and of the same sections but for
 * the first and the last, which are only so long. It begins and ends well within one of them, where the road goes as
 * that says and is not going over into the next.
 *
 * @param line   the road, laid out
 * @param begins how far along it the part begins
 * @param ends   and ends
 */
public record Part(Alignment line, double begins, double ends) implements Scalar {

    /** How far from where a section begins and ends it is all as that says, if it is so long. */
    private static final double WITHIN = 4_000;

    /** Cut near {@code from} and {@code to}; where those are past an end of it, not at all. */
    public static final class Near {

        private final Alignment line;

        public Near(final Alignment line) {
            this.line = line;
        }

        /** The part from about {@code from} to about {@code to}. */
        public Part part(final double from, final double to) {
            return new Part(line, from <= 0 ? 0 : well(from), to >= line.road().length() ? line.road().length()
                    : well(to));
        }

        private double well(final double at) {
            double begins = 0;
            for (final Section section : line.road().road().sections()) {
                final double ends = begins + section.length().or(0.0);
                if (at <= ends) {
                    return ends - begins > 2 * WITHIN ? Math.clamp(at, begins + WITHIN, ends - WITHIN)
                            : (begins + ends) / 2;
                }
                begins = ends;
            }
            return begins;
        }
    }

    /** It as a road: it leaves no other and joins none, and nothing is said of what it crosses or what carries it. */
    public Road road() {
        final Road whole = line.road().road();
        final List<Section> sections = new ArrayList<>();
        double from = 0;
        for (final Section section : whole.sections()) {
            final double to = from + section.length().or(0.0);
            final double length = Math.min(to, ends) - Math.max(from, begins);
            if (length > 0) {
                sections.add(section.then(length));
            }
            from = to;
        }
        return new Road(whole.name(), whole.asked(), whole.governed(), whole.headroom(), whole.strips(),
                new End.Placed(line.at(begins)), new End.Free(), sections, List.of(), List.of());
    }
}
