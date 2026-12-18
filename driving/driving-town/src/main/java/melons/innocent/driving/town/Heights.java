package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Elevation;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** How high a road is said to be at places along it, in its spec: each place the end of a section. */
record Heights() implements StatelessFunctionalObject {

    /**
     * {@code road}, so high at each place so far along it as {@code heights} says: each the end of a section, cut there
     * if it is not one already. A section cut keeps how high it is said to begin in its first piece, and how high it is
     * said to end in its last.
     */
    Road on(final Road road, final TreeMap<Double, Double> heights) {
        final List<Section> sections = new ArrayList<>();
        double begins = 0;
        for (final Section section : road.sections()) {
            final double ends = begins + section.length().or(0.0);
            double from = begins;
            for (final Map.Entry<Double, Double> height : heights.subMap(begins, false, ends, true).entrySet()) {
                final Section piece = from == begins && height.getKey() == ends ? section
                        : section.then(height.getKey() - from);
                final Section begun = from == begins ? section.start().stated().map(piece::from).orElse(piece) : piece;
                sections.add(begun.to(new Elevation(height.getValue())));
                from = height.getKey();
            }
            if (from == begins) {
                sections.add(section);
            } else if (from < ends) {
                final Section rest = section.then(ends - from);
                sections.add(section.end().stated().map(rest::to).orElse(rest));
            }
            begins = ends;
        }
        return road.laid(sections);
    }
}
