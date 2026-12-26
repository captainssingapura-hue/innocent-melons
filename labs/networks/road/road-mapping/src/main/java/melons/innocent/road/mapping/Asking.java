package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Carrier;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Stretch;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.tracing.Traced;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;

/**
 * A line laid, written as a road would be asked for: its sections, a new one wherever its bend changes or its lanes do,
 * and what carries it, where the map says.
 *
 * @param line it
 */
record Asking(Line line) implements StatelessFunctionalObject {

    /** The road, its ends at {@code start} and {@code finish}. */
    Mapped asked(final End start, final End finish) {
        final Chain chain = line.chain();
        final Carriageways carriageways = carriageways();
        return new Mapped(new Road(chain.name(), line.alignment().road().road().asked(), new Given.Derived<>(),
                new Given.Derived<>(), carriageways.strips(chain.mostLanes()), start, finish, sections(), List.of(),
                carried()), line.real());
    }

    private Carriageways carriageways() {
        return line.chain().carriageways((CommonRoad) line.alignment().road().road().asked());
    }

    private List<Section> sections() {
        final double length = line.length();
        final TreeSet<Double> cuts = new TreeSet<>(List.of(length));
        for (final double end : line.ends()) {
            if (end > 1 && end < length - 1) {
                cuts.add(end);
            }
        }
        double end = 0;
        for (final Traced.Piece piece : line.traced().pieces()) {
            end = Math.min(length, end + piece.length());
            cuts.add(end);
        }
        final List<Section> sections = new ArrayList<>();
        double from = 0;
        for (final double to : cuts) {
            final double middle = (from + to) / 2;
            final Section section = new Section(to - from, carriageways().laid(line.lanes(middle),
                    line.chain().mostLanes())).bending(piece(middle).bend());
            if (!sections.isEmpty() && sections.getLast().carriesOn(section)) {
                sections.add(section.then(sections.removeLast().length().or(0.0) + to - from));
            } else {
                sections.add(section);
            }
            from = to;
        }
        return sections;
    }

    private Traced.Piece piece(final double at) {
        double end = 0;
        for (final Traced.Piece piece : line.traced().pieces()) {
            end += piece.length();
            if (at < end) {
                return piece;
            }
        }
        return line.traced().pieces().getLast();
    }

    /** Where it is carried by a bridge or goes through a tunnel, stretches alike one after another made one. */
    private List<Stretch> carried() {
        final List<Stretch> carried = new ArrayList<>();
        final double[] ends = line.ends();
        final double most = line.length() - 1;
        for (int k = 0; k < ends.length; k++) {
            final String by = line.chain().ways().get(k).carried();
            final double from = k == 0 ? 0 : ends[k - 1];
            final double to = Math.min(ends[k], most);
            if (!by.isEmpty() && to - from > 1) {
                final Carrier carrier = by.equals("tunnel") ? new Carrier.Tunnel() : new Carrier.Bridge();
                final Stretch last = carried.isEmpty() ? null : carried.getLast();
                if (last != null && last.carrier().equals(carrier) && from - last.to() < 1) {
                    carried.set(carried.size() - 1, new Stretch(last.from(), to, carrier));
                } else {
                    carried.add(new Stretch(from, to, carrier));
                }
            }
        }
        return carried;
    }
}
