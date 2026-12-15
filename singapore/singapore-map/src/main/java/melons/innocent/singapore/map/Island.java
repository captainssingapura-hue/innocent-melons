package melons.innocent.singapore.map;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Checks;
import melons.innocent.road.design.Finding;
import melons.innocent.road.spec.Heights;
import melons.innocent.road.standard.Standards;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.singapore.roads.Expressways;
import melons.innocent.singapore.roads.Likeness;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * All there is to draw, worked out once: every road, the carriageways last so that they lie over the slip roads; where
 * roads meet, in metres; and where a road does not keep to its standard. That water would stand on a level road is
 * left out: every road here is level, the map it was made from saying nothing of heights.
 *
 * @param roads them
 * @param meets where they meet, each across and along
 * @param wrong what is wrong with each road, by its name
 */
record Island(List<Drawn> roads, List<double[]> meets, Map<String, List<Finding>> wrong) implements Scalar {

    private static final double METRE = 100;

    /** {@code expressways}. */
    Island(final Expressways expressways) {
        this(expressways, new Standards(List.of(new CommonStandard())));
    }

    private Island(final Expressways expressways, final Standards standards) {
        this(expressways, expressways.roads().parallelStream().map(road -> new Drawn(road, expressways,
                new Likeness(standards))).sorted((a, b) -> Boolean.compare(a.main(), b.main())).toList(),
                new Checks(standards).findings(expressways.network()).stream()
                        .filter(finding -> finding.kind() != Finding.Kind.UNDRAINED)
                        .collect(Collectors.groupingBy(Finding::road)));
    }

    private Island(final Expressways expressways, final List<Drawn> roads, final Map<String, List<Finding>> wrong) {
        this(roads, expressways.junctions().stream().map(junction -> switch (junction.heights()) {
            case Heights.Level level -> new double[] {level.x() / METRE, level.z() / METRE};
            case Heights.Through through -> {
                final Drawn road = roads.stream().filter(r -> r.mapped().road().name().equals(through.road()))
                        .findFirst().orElseThrow();
                final Drawn.At at = road.places().get((int) Math.min(road.places().size() - 1,
                        Math.round(through.at() / METRE / road.places().getLast().s() * (road.places().size() - 1))));
                yield new double[] {at.middleX(), at.middleZ()};
            }
        }).toList(), wrong);
    }

    /** What is wrong with a road so far along it. */
    Optional<Finding> wrong(final Drawn road, final double s) {
        return wrong.getOrDefault(road.mapped().road().name(), List.of()).stream()
                .filter(finding -> finding.from() / METRE <= s && s <= finding.to() / METRE).findFirst();
    }
}
