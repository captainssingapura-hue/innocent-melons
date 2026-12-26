package melons.innocent.road.sections.town;

import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Intersection;
import melons.innocent.road.sections.Joint;
import melons.innocent.road.sections.MapChecks;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Road;
import melons.innocent.road.sections.RoadMap;
import melons.innocent.road.sections.Section;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.Works;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The made-up map, all of it in sections. */
@Tag("slow")
class TownMapTest {

    private final RoadMap town = new TownMap().map();

    @Test
    void nothingIsWrongWithIt() {
        assertEquals(List.of(), checks(town).found());
    }

    @Test
    void itHasAllItIsToHave() {
        assertTrue(town.roads().stream().map(Road::name).toList().containsAll(List.of("Ring Road", "2nd Ring",
                "Diagonal", "South-West Radial", "North-East Radial", "Station Avenue", "Grand Avenue", "Far Road")));
        assertTrue(town.intersections().stream().map(Intersection::name).toList().containsAll(List.of("Crossroads",
                "Six Ways", "Rose Circle", "Mill Circus north", "Mill Circus south", "Mill Square", "Rose Gate",
                "Station Interchange", "South-West Stack", "North-East Stack", "West Stack", "East Stack")));
        // each road and each intersection has works of its own
        final Set<String> owners = new HashSet<>(town.sections().stream().map(one -> one.of().name()).toList());
        town.roads().forEach(road -> assertTrue(owners.contains(road.name()), road.name()));
        town.intersections().forEach(one -> assertTrue(owners.contains(one.name()), one.name()));
    }

    @Test
    void fromAnywhereThereIsAWayToEverywhere() {
        final MapWorks works = new MapWorks(town);
        assertEquals(List.of(), works.entries());
        assertEquals(List.of(), works.exits());
        final Map<String, Set<String>> on = new HashMap<>();
        final Map<String, Set<String>> back = new HashMap<>();
        works.works().forEach((name, one) -> one.ways().forEach(way -> {
            final Joint next = works.next(new Joint(name, way.goes(), one.out(way.goes()))).orElseThrow();
            final String from = name + ": " + way.comes();
            final String to = next.section() + ": " + next.road();
            on.computeIfAbsent(from, none -> new HashSet<>()).add(to);
            back.computeIfAbsent(to, none -> new HashSet<>()).add(from);
        }));
        final Set<String> ends = new HashSet<>();
        works.works().forEach((name, one) -> one.comes().forEach(gate -> ends.add(name + ": " + gate.road())));
        final String start = ends.iterator().next();
        assertEquals(ends, reached(start, on));
        assertEquals(ends, reached(start, back));
    }

    private Set<String> reached(final String start, final Map<String, Set<String>> on) {
        final Set<String> reached = new HashSet<>(Set.of(start));
        final Deque<String> next = new ArrayDeque<>(reached);
        while (!next.isEmpty()) {
            on.getOrDefault(next.poll(), Set.of()).stream().filter(reached::add).forEach(next::add);
        }
        return reached;
    }

    @Test
    void roadsPassOverEachOtherWhereTheyAreTo() {
        final MapWorks works = new MapWorks(town);
        // east of the middle of each of the ring's two bridges at Mill Circus, and where Far Road and the radial cross
        for (final double[] at : new double[][] {{172_900, -89_000}, {250_500, 139_000}, {291_160, 129_920}}) {
            final List<Double> heights = works.heights(at[0], at[1]).values().stream().sorted().toList();
            assertEquals(2, heights.size(), works.heights(at[0], at[1]).toString());
            assertTrue(heights.get(1) - heights.get(0) > 650, heights.toString());
        }
    }

    @Test
    void aMissingPieceIsFound() {
        for (final String road : List.of("2nd Ring", "Rose Bridge", "Diagonal")) {
            final Owned gone = town.sections().stream().filter(one -> one.of().name().equals(road)).skip(1).findFirst()
                    .orElseThrow();
            final RoadMap less = new RoadMap(town.roads(), town.intersections(), town.sections().stream().filter(one ->
                    one != gone).toList());
            assertFalse(new MapWorks(less).entries().isEmpty(), road);
        }
    }

    @Test
    void aPieceOutOfPlaceIsFound() {
        // half a metre too low; the viaduct come down on the streets; and a street that climbs too steeply
        assertTrue(found("High Street", 50, 0).stream().anyMatch(one -> one.contains("does not meet")));
        assertTrue(checks(changed("Diagonal", 700, 0)).together().sharing().stream().anyMatch(one -> one.contains(
                "Diagonal") && one.contains("are at one place")));
        assertTrue(checks(changed("Park Street", 0, 12)).driven().stream().anyMatch(one -> one.startsWith("Park Street")
                && one.contains("is steep")));
    }

    private List<String> found(final String road, final double lower, final double steeper) {
        return checks(changed(road, lower, steeper)).meeting();
    }

    /** The map with the longest section of {@code road} moved down, and made steeper. */
    private RoadMap changed(final String road, final double lower, final double steeper) {
        final Owned longest = town.sections().stream().filter(one -> one.of().name().equals(road) && one
                .section() instanceof PlainSection).max((one, other) -> Double.compare(length(one), length(other)))
                .orElseThrow();
        return with(longest, section -> {
            final End from = section.from();
            final Pose at = from.at();
            return new PlainSection(section.name(), new End(new Pose(at.x(), at.z(), at.up() - lower, at.heading()),
                    new Grade(from.slope().percent() + steeper), from.fall(), from.bend(), from.lanes()), section
                            .line(), section.along(), section.lanes());
        });
    }

    private double length(final Owned one) {
        final Works works = one.section().works();
        return works.length(Way.MAIN, Way.MAIN);
    }

    private RoadMap with(final Owned one, final UnaryOperator<PlainSection> change) {
        final List<Owned> sections = new ArrayList<>(town.sections());
        final Section changed = change.apply((PlainSection) one.section());
        sections.set(sections.indexOf(one), new Owned(changed, one.of(), one.asked()));
        return new RoadMap(town.roads(), town.intersections(), sections);
    }

    private MapChecks checks(final RoadMap map) {
        final CommonStandard standard = new CommonStandard();
        return new MapChecks(new MapWorks(map), asked -> standard.rules((CommonRoad) asked));
    }

    /** By whichever lane a section is gone through, it is said all along that which way whoever goes there heads. */
    @Test
    void everyLaneSaysWhichWayItHeads() {
        new MapWorks(town).works().forEach((name, works) -> {
            for (final Way way : works.ways()) {
                final List<Pose> path = works.path(way, 200);
                for (int k = 1; k < path.size(); k++) {
                    final Pose one = path.get(k - 1);
                    final Pose other = path.get(k);
                    final double goes = Math.toDegrees(Math.atan2(other.x() - one.x(), other.z() - one.z()));
                    if (Math.hypot(other.x() - one.x(), other.z() - one.z()) > 20) {
                        assertEquals(0, Math.IEEEremainder(goes - one.heading(), 360), 30, name + ", " + way);
                    }
                }
            }
        });
    }
}
