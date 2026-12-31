package melons.innocent.grounds.roads.finding;

import melons.innocent.road.sections.Joint;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.Section;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.Works;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * The stretches of a network, and where along its own each section comes. A section that was cut from a road is called
 * after that, and after where on it it is; and it is that road's name, without the place, that a stretch has.
 *
 * @param map the roads
 */
record Stretches(MapWorks map) {

    /** What a name goes on with where it says which part of a road it is. */
    private static final String WHERE = ", where ";
    private static final List<String> PARTS = List.of(" m along", ", into its curve", ", round its curve",
            ", out of its curve");

    /** The stretch that a section called so is of. */
    String of(final String section) {
        final int where = section.indexOf(WHERE);
        if (where > 0) {
            return section.substring(0, where);
        }
        final int last = section.lastIndexOf(", ");
        return last > 0 && PARTS.stream().anyMatch(section::endsWith) ? section.substring(0, last) : section;
    }

    /** How many sections come before each, those of one stretch one after another the way that goes. */
    Map<String, Integer> order() {
        final Map<String, List<String>> stretches = new LinkedHashMap<>();
        map.spec().sections().stream().map(Owned::section).map(Section::name).forEach(name -> stretches.computeIfAbsent(
                of(name), any -> new ArrayList<>()).add(name));
        final Map<String, Integer> order = new HashMap<>();
        for (final List<String> names : stretches.values()) {
            // first from where one begins; what is left then goes round, and begins at the first there is
            names.stream().filter(name -> beside(name, false).isEmpty()).forEach(name -> along(name, order));
            names.forEach(name -> along(name, order));
        }
        return order;
    }

    private void along(final String first, final Map<String, Integer> order) {
        Optional<String> at = Optional.of(first);
        while (at.isPresent() && order.putIfAbsent(at.get(), order.size()) == null) {
            at = beside(at.get(), true);
        }
    }

    /** What comes after a section on its stretch, or before it. */
    private Optional<String> beside(final String name, final boolean after) {
        if (map.owned(name).section() instanceof JunctionSection) {
            return Optional.empty();
        }
        final Works works = map.works().get(name);
        final Optional<Joint> there = after ? map.next(new Joint(name, Way.MAIN, works.out(Way.MAIN))) : map.before(
                new Joint(name, Way.MAIN, works.in(Way.MAIN)));
        return there.map(Joint::section).filter(other -> of(other).equals(of(name)));
    }
}
