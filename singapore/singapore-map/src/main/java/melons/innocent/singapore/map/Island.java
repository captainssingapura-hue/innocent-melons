package melons.innocent.singapore.map;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Checks;
import melons.innocent.road.design.Finding;
import melons.innocent.road.design.Layout;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.singapore.roads.Expressways;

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
 * @param wrong what is wrong with each road, by its name
 */
record Island(List<Drawn> roads, List<Gore> gores, Map<String, List<Finding>> wrong) implements Scalar {

    private static final double METRE = 100;

    /** {@code expressways}. */
    Island(final Expressways expressways) {
        this(expressways, new Standards(List.of(new CommonStandard())));
    }

    private Island(final Expressways expressways, final Standards standards) {
        this(expressways, standards, new Layout(expressways.network(), standards));
    }

    private Island(final Expressways expressways, final Standards standards, final Layout layout) {
        this(expressways.roads().parallelStream().map(road -> new Drawn(road, layout.lines().get(road.road().name())))
                .sorted((a, b) -> Boolean.compare(a.main(), b.main())).toList(),
                expressways.forks().parallelStream().flatMap(fork -> layout.forked(fork).stream())
                        .map(forked -> new Gore(forked, layout.lines().get(forked.branch().road().name()))).toList(),
                new Checks(standards).findings(expressways.network()).stream()
                        .filter(finding -> finding.kind() != Finding.Kind.UNDRAINED)
                        .collect(Collectors.groupingBy(Finding::road)));
    }

    /** What is wrong with a road so far along it. */
    Optional<Finding> wrong(final Drawn road, final double s) {
        return wrong.getOrDefault(road.mapped().road().name(), List.of()).stream()
                .filter(finding -> finding.from() / METRE <= s && s <= finding.to() / METRE).findFirst();
    }
}
