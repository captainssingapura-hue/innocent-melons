package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.ArrayList;
import java.util.List;

/**
 * Finds what is wrong with a layout's junctions: a corner with no room for it, an edge that goes over itself, a way
 * through that leaves the ground, and a road that lies in one it does not end at.
 *
 * @param layout the roads and their junctions
 */
record Joining(Layout layout) implements Scalar {

    /** How little does not matter, in centimetres. */
    private static final double HAIR = 5;
    /** How often along a road it is looked whether it is in a junction. */
    private static final double EVERY = 500;

    List<Fault> faults() {
        final List<Fault> faults = new ArrayList<>();
        layout.network().junctions().forEach(junction -> {
            final Area area = new Area(layout, junction);
            edges(area, faults);
            final Outline outline = area.outline();
            if (outline.crossed()) {
                faults.add(new Fault(Fault.Kind.FOLDED, area.openings().getFirst().road(), junction.name(), 0, 0, 0,
                        0));
            }
            area.passages().forEach(passage -> {
                final double clear = outline.clear(passage.sweep(), HAIR);
                if (clear < -HAIR) {
                    faults.add(new Fault(Fault.Kind.ASTRAY, passage.from().road(), passage.to().road(), 0, 0, -clear,
                            0));
                }
            });
            layout.lines().values().forEach(line -> lying(area, outline, line, faults));
        });
        return faults;
    }

    private void edges(final Area area, final List<Fault> faults) {
        final List<Opening> openings = area.openings();
        for (int k = 0; k < openings.size(); k++) {
            final double wanted = area.corners().get(k);
            if (area.edges().get(k).radius() < wanted - HAIR) {
                faults.add(new Fault(Fault.Kind.CORNER, openings.get(k).road(), openings.get((k + 1) % openings
                        .size()).road(), 0, 0, area.edges().get(k).radius(), wanted));
            }
        }
    }

    /** Where {@code line} is in the junction: not where it ends there. */
    private void lying(final Area area, final Outline outline, final Alignment line, final List<Fault> faults) {
        final double length = line.road().length();
        double from = Double.NaN;
        double to = 0;
        double deep = 0;
        for (double s = EVERY; s < length; s += EVERY) {
            final double within = outline.within(line.at(s).x(), line.at(s).z());
            if (within > HAIR) {
                from = Double.isNaN(from) ? s : from;
                to = s;
                deep = Math.max(deep, within);
            }
        }
        if (!Double.isNaN(from)) {
            faults.add(new Fault(Fault.Kind.WITHIN, line.road().road().name(), area.junction().name(), from, to, deep,
                    0));
        }
    }
}
