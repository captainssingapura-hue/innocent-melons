package melons.innocent.road.sections.listed;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.sections.Intersection;
import melons.innocent.road.sections.JunctionSection;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.Road;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Requirement;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A map of roads as it is written down and sent: one long list of its sections, all told alike, and a page of what
 * those point at, which is short: the roads and the intersections they are of, the kinds of section there are, and the
 * mouths of the junctions.
 *
 * @param page     what the sections point at
 * @param sections the sections, those of each stretch one after another the way it goes
 */
public record ListedRoads(String page, String sections) implements Scalar {

    private static final String ROADS = "roads";
    private static final String INTERSECTIONS = "intersections";
    private static final String KINDS = "kinds of section";
    private static final String MOUTHS = "mouths of junctions";
    private static final String LEADS = "roads that lead through junctions";
    private static final String BETWEEN = "; ";

    /** {@code map} written down: each of its sections is called by a {@code SectionId}. */
    public ListedRoads(final RoadMap map, final Classes classes) {
        this(new Writing(map, classes).page(), new Writing(map, classes).sections());
    }

    /** The map that is written. */
    public RoadMap map(final Classes classes) {
        final Pages pages = new Pages(page);
        final List<Road> roads = pages.of(ROADS).all().stream().map(row -> new Road(row.said("road"), classes.of(row
                .said("class")))).toList();
        final List<Intersection> intersections = pages.of(INTERSECTIONS).all().stream().map(row -> new Intersection(row
                .said("intersection"), on(row.said("on")), classes.of(row.said("class")))).toList();
        final Map<Owned.Owner, Requirement> asked = new HashMap<>();
        roads.forEach(road -> asked.put(new Owned.Owner.OfRoad(road.name()), road.asked()));
        intersections.forEach(one -> asked.put(new Owned.Owner.OfIntersection(one.name()), one.asked()));
        final Rows rows = new Rows(new Kinds(classes, pages.of(KINDS)), new Mouths(pages.of(MOUTHS), pages.of(LEADS)));
        return new RoadMap(roads, intersections, new Table(sections.lines().toList()).all().stream().map(row -> {
            final Requirement its = rows.asked(row);
            return new Owned(rows.section(row), rows.owner(row), its.equals(asked.get(rows.owner(row)))
                    ? new Given.Derived<>() : new Given.Stated<>(its));
        }).toList());
    }

    private List<String> on(final String text) {
        return new Table.Words(text, BETWEEN.charAt(0)).all().stream().map(String::strip).toList();
    }

    /** A map put into lists. */
    private record Writing(RoadMap map, Classes classes) implements Scalar {

        private Kinds kinds() {
            return new Kinds(classes, map.sections().stream().map(one -> new Rows.Kinded(one.section(), map.asked(one))
                    .kind()).toList());
        }

        String page() {
            final Mouths mouths = new Mouths(map.sections().stream().map(Owned::section).filter(
                    JunctionSection.class::isInstance).map(
                            JunctionSection.class::cast).toList());
            final Map<String, Table> tables = new LinkedHashMap<>();
            tables.put(ROADS, new Table(List.of("road", "class"), map.roads().stream().map(road -> List.of(road.name(),
                    classes.word(road.asked()))).toList()));
            tables.put(INTERSECTIONS, new Table(List.of("intersection", "class", "on"), map.intersections().stream()
                    .map(one -> List.of(one.name(), classes.word(one.asked()), String.join(BETWEEN, one.on())))
                    .toList()));
            tables.put(KINDS, kinds().table());
            tables.put(MOUTHS, mouths.mouths());
            tables.put(LEADS, mouths.leads());
            return new Pages(tables).text();
        }

        String sections() {
            if (map.roads().stream().anyMatch(road -> road.dressed().stated().isPresent()) || map.sections().stream()
                    .anyMatch(one -> one.dressed().stated().isPresent())) {
                throw new IllegalArgumentException("a road states what it is dressed with, and there is no list of that"
                        + " yet");
            }
            final Kinds kinds = kinds();
            return new Table(Rows.COLUMNS, map.sections().stream().map(one -> new Rows.Kinded(one.section(), map.asked(
                    one)).row(one.of(), kinds)).toList()).text();
        }
    }
}
