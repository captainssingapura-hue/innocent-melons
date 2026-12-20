package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.sections.dressing.Dressing;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Requirement;

import java.util.List;
import java.util.stream.Stream;

/**
 * Roads, as specified: on the network, roads and the intersections that lie on them; and the sections that carry their
 * works, each saying which of those it is of.
 *
 * @param roads         the roads
 * @param intersections where they connect
 * @param sections      the sections
 */
public record RoadMap(List<Road> roads, List<Intersection> intersections, List<Owned> sections) implements Scalar {

    public RoadMap {
        roads = List.copyOf(roads);
        intersections = List.copyOf(intersections);
        sections = List.copyOf(sections);
        if (Stream.concat(roads.stream().map(Road::name), intersections.stream().map(Intersection::name)).distinct()
                .count() != roads.size() + intersections.size() || sections.stream().map(one -> one.section().name())
                        .distinct().count() != sections.size()) {
            throw new IllegalArgumentException("every road and intersection, and every section, a name of its own");
        }
        for (final Owned one : sections) {
            asked(one, roads, intersections);
        }
    }

    /** What class of road {@code one} is built to: as it says, or as what it is of does. */
    public Requirement asked(final Owned one) {
        return asked(one, roads, intersections);
    }

    /**
     * What {@code one} has besides its pavement, if that is said: of the section itself, or else of the road it is of.
     * Where neither says, it is for its class to say, in whatever standard the road keeps.
     */
    public Given<Dressing> dressed(final Owned one) {
        if (one.dressed().stated().isEmpty() && one.of() instanceof Owned.Owner.OfRoad(final String name)) {
            return roads.stream().filter(road -> road.name().equals(name)).findFirst().map(Road::dressed).orElseThrow();
        }
        return one.dressed();
    }

    private Requirement asked(final Owned one, final List<Road> roads, final List<Intersection> intersections) {
        final Requirement owners = switch (one.of()) {
            case Owned.Owner.OfRoad(final String name) -> roads.stream().filter(road -> road.name().equals(name))
                    .findFirst().map(Road::asked).orElseThrow(() -> new IllegalArgumentException(one.section().name()
                            + " is of no road there is: " + name));
            case Owned.Owner.OfIntersection(final String name) -> intersections.stream().filter(crossing -> crossing
                    .name().equals(name)).findFirst().map(Intersection::asked).orElseThrow(() ->
                            new IllegalArgumentException(one.section().name() + " is of no intersection there is: "
                                    + name));
        };
        return one.asked().or(owners);
    }
}
