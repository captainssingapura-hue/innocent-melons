package melons.innocent.road.sections;

import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.making.Meeting;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Two streets and the crossroads where they meet, as a map: the streets go on through, and it is sound. */
class CrossroadsMapTest {

    private static final double LONG = 8_000;
    private static final Lanes TWO = new Lanes(2, 350, 50);

    @Test
    void soundAndGoneThrough() {
        final MapWorks works = new MapWorks(map(0, List.of("north", "south")));
        assertEquals(List.of(), checks(works).found());
        for (final String road : List.of("High Street", "Mill Street")) {
            final List<MapWorks.Course> courses = works.courses(road);
            assertEquals(2, courses.size());
            for (final MapWorks.Course course : courses) {
                assertEquals(3, course.steps().size(), course.toString());
                assertEquals("Mill Corner", course.steps().get(1).section());
                // 80 m before it, 80 m after, and from mouth to mouth between
                final double through = course.steps().stream().mapToDouble(step -> works.works().get(step.section())
                        .length(step.comes(), step.goes())).sum() - 2 * LONG;
                assertTrue(through > 2_400 && through < 5_000, "" + through);
            }
        }
        // from each of four ways in to the three others, and none back
        assertEquals(12, works.entries().stream().mapToLong(in -> works.exits().stream().filter(out -> works.course(in,
                out).isPresent()).count()).sum());
    }

    @Test
    void aStreetTooSteepForItsClassIsFoundAtItsJunctionToo() {
        final List<String> found = checks(new MapWorks(map(9, List.of("north", "south")))).driven();
        assertTrue(found.stream().anyMatch(one -> one.startsWith("Mill Corner: ") && one.contains("is steep")), found
                .toString());
    }

    /** Mill Street north and south, climbing so much; High Street east and west. */
    private RoadMap map(final double climbs, final List<String> leading) {
        final JunctionSection corner = new Meeting("Mill Corner", 170_000, 0, 0, Side.RIGHT, List.of(street("north", 0,
                climbs), street("east", 90, 0), street("south", 180, -climbs), street("west", 270, 0))).laid(leading);
        final CommonRoad asked = new CommonRoad.Street(CommonRoad.Role.ARTERIAL, CommonRoad.Street.Speed.KMH_50);
        final List<Owned> sections = new ArrayList<>(List.of(new Owned(corner, new Owned.Owner.OfIntersection(
                "Mill Corner"))));
        for (final Mouth mouth : corner.mouths()) {
            final String road = List.of("north", "south").contains(mouth.street()) ? "Mill Street" : "High Street";
            final End end = mouth.end();
            // as a road going out from the mouth, and the same the other way where traffic comes in by it
            final End out = mouth.in() ? end.reversed() : end;
            final End far = new PlainSection("far", out, new Run(LONG, new Curvature(0), new
                    Grade(out.slope().percent()), out.fall()), TWO).works().out(Way.MAIN);
            final End from = mouth.in() ? far.reversed() : end;
            sections.add(new Owned(new PlainSection(road + ", " + mouth.name(), from, new Run(LONG, new Curvature(0),
                    new Grade(from.slope().percent()), from.fall()), TWO), new Owned.Owner.OfRoad(road)));
        }
        return new RoadMap(List.of(new Road("Mill Street", asked), new Road("High Street", asked)), List.of(
                new Intersection("Mill Corner", List.of("Mill Street", "High Street"), asked)), sections);
    }

    private Meeting.Street street(final String name, final double bearing, final double climbs) {
        return new Meeting.Street(name, bearing, TWO, TWO, 300, climbs, 0, 1_000);
    }

    private MapChecks checks(final MapWorks works) {
        final CommonStandard standard = new CommonStandard();
        return new MapChecks(works, asked -> standard.rules((CommonRoad) asked));
    }
}
