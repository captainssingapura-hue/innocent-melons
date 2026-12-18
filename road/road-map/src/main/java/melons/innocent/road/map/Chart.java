package melons.innocent.road.map;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Area;
import melons.innocent.road.design.Checks;
import melons.innocent.road.design.Finding;
import melons.innocent.road.design.Layout;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * All there is to draw, worked out once: every road, the carriageways last so that they lie over the slip roads; where
 * one leaves another or joins it; and where a road does not keep to its standard. That water would stand on a level
 * road is left out: every road here is level, the map it was made from saying nothing of heights.
 *
 * @param roads them
 * @param gores where one leaves another or joins it
 * @param areas the junctions
 * @param wrong what is wrong with each road, by its name
 * @param of    what it is of
 */
record Chart(List<Drawn> roads, List<Gore> gores, List<Area> areas, Map<String, List<Finding>> wrong,
             Charted of) implements Scalar {

    private static final double METRE = 100;

    /** {@code charted}, worked out. */
    Chart(final Charted charted) {
        this(charted, new Layout(charted.roads().network(), charted.standards()));
    }

    private Chart(final Charted charted, final Layout layout) {
        this(charted.roads().roads().parallelStream().map(road -> new Drawn(road, layout.lines().get(road.road()
                .name()))).sorted((a, b) -> Boolean.compare(a.main(), b.main())).toList(),
                charted.roads().forks().parallelStream().flatMap(fork -> layout.forked(fork).stream())
                        .map(forked -> new Gore(forked, layout.lines().get(forked.branch().road().name()))).toList(),
                charted.roads().junctions().stream().map(junction -> new Area(layout, junction)).toList(),
                new Checks(charted.standards()).findings(charted.roads().network()).stream()
                        .filter(finding -> finding.kind() != Finding.Kind.UNDRAINED)
                        .collect(Collectors.groupingBy(Finding::road)), charted);
    }

    /** What is wrong with a road so far along it. */
    Optional<Finding> wrong(final Drawn road, final double s) {
        return wrong.getOrDefault(road.mapped().road().name(), List.of()).stream()
                .filter(finding -> finding.from() / METRE <= s && s <= finding.to() / METRE).findFirst();
    }
}
