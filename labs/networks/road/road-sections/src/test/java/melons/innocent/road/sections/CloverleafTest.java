package melons.innocent.road.sections;

import melons.innocent.math.exactness.Inexact;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.making.Cloverleaf;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Requirement;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A cloverleaf of sections, with an intersection over them: sound, every way through it there, and every place on it
 * one section's. And each thing that a check is to find, found where it is put in.
 */
class CloverleafTest {

    private static final String NAME = "Station Interchange";
    private static final Owned.Owner CROSSING = new Owned.Owner.OfIntersection(NAME);
    private static final Owned.Owner RING = new Owned.Owner.OfRoad("Ring Road");

    private final RoadMap map = cloverleaf(0, 3, 2, 4, 30);

    @Test
    void soundWhereverItIs() {
        assertEquals(List.of(), checks(map).found());
        assertEquals(List.of(), checks(cloverleaf(37, 3, 2, 4, 30)).found());
        assertEquals(List.of(), checks(cloverleaf(200, 4, 3, 4, 30)).found());
        assertEquals(List.of(), checks(cloverleaf(90, 2, 2, 4, 30)).found());
    }

    /** From each of its four ways in there is a way to each of the four out, the right turn by the slip alone. */
    @Test
    void everyWayLeadsToEvery() {
        final MapWorks works = new MapWorks(map);
        assertEquals(4, works.entries().size());
        assertEquals(4, works.exits().size());
        for (final Joint in : works.entries()) {
            for (final Joint out : works.exits()) {
                final MapWorks.Course course = works.course(in, out).orElseThrow();
                final double turned = Math.IEEEremainder(out.end().at().heading() - in.end().at().heading(), 360);
                final long loops = course.steps().stream().filter(step -> step.section().contains("loop from")).count();
                final long slips = course.steps().stream().filter(step -> step.section().contains("slip from")).count();
                // straight on, by nothing; right, by a slip; left, by a loop; back, by two
                assertEquals(Math.abs(turned) < 1 ? 0 : Math.abs(turned - 90) < 1 ? 0 : Math.abs(turned + 90) < 1 ? 3
                        : 6, loops, in.section() + " to " + out.section());
                assertEquals(Math.abs(turned - 90) < 1 ? 3 : 0, slips, in.section() + " to " + out.section());
            }
        }
    }

    /** What a road has no list of, its sections one after another, is told from where they meet. */
    @Test
    void aRoadIsWhatIsOfIt() {
        final MapWorks works = new MapWorks(map);
        for (final String road : List.of("Ring Road", "Station Avenue")) {
            final List<MapWorks.Course> courses = works.courses(road);
            assertEquals(2, courses.size());
            for (final MapWorks.Course course : courses) {
                assertEquals(100_000, course.steps().stream().mapToDouble(step -> works.works().get(step.section())
                        .length(step.comes(), step.goes())).sum(), 0.1);
                // four of its sections are forks, and the intersection's
                assertEquals(4, course.steps().stream().filter(step -> works.owned(step.section()).of().equals(
                        CROSSING)).count());
            }
        }
    }

    /** Wherever a lane goes, one section is under it and no other at its height: none has to be told whose it is. */
    @Test
    void everyPlaceIsOneSections() {
        final MapWorks works = new MapWorks(map);
        final List<String> wrong = new ArrayList<>();
        works.works().forEach((name, one) -> {
            for (final Way way : one.ways()) {
                final List<Pose> lane = one.path(way, 500);
                for (int k = 1; k < lane.size(); k++) {
                    final Pose before = lane.get(k - 1);
                    final Pose at = lane.get(k);
                    final double far = Math.hypot(at.x() - before.x(), at.z() - before.z());
                    for (final double aside : new double[] {-170, 0, 170}) {
                        // half way between two places, so never just at an end
                        final double x = (at.x() + before.x()) / 2 + aside * (at.z() - before.z()) / far;
                        final double z = (at.z() + before.z()) / 2 - aside * (at.x() - before.x()) / far;
                        final long here = works.heights(x, z).values().stream().filter(up -> Math.abs(up - at.up())
                                < 300).count();
                        if (here != 1) {
                            wrong.add(name + ", " + way + " at " + k + ", " + aside + " aside: " + here);
                        }
                    }
                }
            }
        });
        assertEquals(List.of(), wrong.stream().limit(5).toList());
    }

    @Test
    void theAvenueIsWellOverTheRing() {
        final List<Double> up = new MapWorks(map).heights(300_600, 500).values().stream().sorted().toList();
        assertEquals(2, up.size());
        assertTrue(up.get(1) - up.get(0) > 650 && up.get(1) - up.get(0) < 850, up.toString());
    }

    @Test
    void endsThatDoNotMeetAreFound() {
        final RoadMap raised = changed("Ring Road northbound, at the crossing", one -> {
            final PlainSection section = (PlainSection) one.section();
            final End from = section.from();
            return new Owned(new PlainSection(section.name(), new End(new Pose(from.at().x(), from.at().z(), from.at()
                    .up() + 5, from.at().heading()), from.slope(), from.fall(), from.bend(), from.lanes()), section
                            .line(), section.along(), section.lanes()), one.of());
        });
        // 5 cm up at both its ends
        assertEquals(2, checks(raised).meeting().size());
    }

    @Test
    void groundThatIsSharedAndLanesThatAreCrossedAreFound() {
        final List<Owned> sections = new ArrayList<>(map.sections());
        final End from = new End(new Pose(295_000, -15_000, 100, 90), new Grade(0), new Crossfall(0), new Curvature(0),
                new Lanes(1, 350, 50));
        sections.add(new Owned(new PlainSection("a lane across the ring", from, new Run(10_000, new Curvature(0),
                new Grade(0), new Crossfall(0)), from.lanes()), CROSSING));
        final MapChecks checks = checks(new RoadMap(map.roads(), map.intersections(), sections));
        assertEquals(2, checks.together().sharing().size(), checks.together().sharing().toString());
        assertTrue(checks.together().across().stream().anyMatch(one -> one.startsWith(
                "an edge of a lane across the ring is across")), checks.together().across().toString());
    }

    @Test
    void whatIsOfTheWrongOwnerIsFound() {
        assertEquals(1, checks(changed("Ring Road northbound, at the crossing", one -> new Owned(one.section(),
                CROSSING))).owned().size());
        assertEquals(1, checks(changed("Ring Road northbound, where a loop joins", one -> new Owned(one.section(),
                RING))).owned().size());
        final String loop = map.sections().stream().map(one -> one.section().name()).filter(name -> name.contains(
                "loop from") && name.endsWith("round its curve")).findFirst().orElseThrow();
        assertEquals(1, checks(changed(loop, one -> new Owned(one.section(), RING))).owned().size());
    }

    @Test
    void aRoadWithAPieceMissingIsFound() {
        final RoadMap broken = new RoadMap(map.roads(), map.intersections(), map.sections().stream().filter(one -> !one
                .section().name().equals("Station Avenue eastbound, climbing")).toList());
        assertEquals(List.of("Station Avenue ends at Station Avenue eastbound, beginning to climb, and begins again at "
                + "Station Avenue eastbound, before its loops"), checks(broken).whole());
        final RoadMap forkless = new RoadMap(map.roads(), map.intersections(), map.sections().stream().filter(one ->
                !one.section().name().equals("Ring Road northbound, where a loop leaves")).toList());
        assertEquals(List.of("Ring Road ends at Ring Road northbound, at the crossing, and begins again at "
                + "Ring Road northbound, after its loops"), checks(forkless).whole());
    }

    @Test
    void whatCannotBeDrivenIsFound() {
        final List<String> fast = checks(cloverleaf(0, 3, 2, 4, 60)).driven();
        assertTrue(fast.stream().anyMatch(one -> one.contains("loop from") && one.contains("pushes sideways")), fast
                .toString());
        final List<String> steep = checks(cloverleaf(0, 3, 2, 8, 30)).driven();
        assertTrue(steep.stream().anyMatch(one -> one.startsWith("Station Avenue") && one.contains(
                "is steep: 8.0 %, and may be at most 7.0 %")), steep.toString());
    }

    @Test
    void theSameEverywhere() {
        assertEquals(List.of(), new Inexact().in(Cloverleaf.class));
        assertEquals(List.of(), new Inexact().in(MapWorks.class));
    }

    private RoadMap changed(final String name, final UnaryOperator<Owned> change) {
        return new RoadMap(map.roads(), map.intersections(), map.sections().stream().map(one -> one.section().name()
                .equals(name) ? change.apply(one) : one).toList());
    }

    private MapChecks checks(final RoadMap of) {
        final CommonStandard standard = new CommonStandard();
        return new MapChecks(new MapWorks(of), asked -> standard.rules((CommonRoad) asked));
    }

    private RoadMap cloverleaf(final double heading, final int ring, final int avenue, final double steep,
                               final int loops) {
        final Requirement slow = new CommonRoad.Slip(loops == 30 ? CommonRoad.Slip.Speed.KMH_30
                : CommonRoad.Slip.Speed.KMH_60);
        return new Cloverleaf(NAME, 300_000, 0, heading, new Cloverleaf.Crossed(new Road("Ring Road",
                new CommonRoad.Expressway(CommonRoad.Expressway.Speed.KMH_80)), ring, 400, 0, 0),
                new Cloverleaf.Crossed(new Road("Station Avenue", new CommonRoad.Street(CommonRoad.Role.ARTERIAL,
                        CommonRoad.Street.Speed.KMH_50)), avenue, 300, 0, steep), new CommonRoad.Slip(
                                CommonRoad.Slip.Speed.KMH_60), slow).laid();
    }
}
