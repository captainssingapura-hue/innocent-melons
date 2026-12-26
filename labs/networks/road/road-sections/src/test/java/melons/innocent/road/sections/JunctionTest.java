package melons.innocent.road.sections;

import melons.innocent.math.exactness.Inexact;
import melons.innocent.road.sections.making.Meeting;
import melons.innocent.road.sections.making.Meeting.Street;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Junctions of any number of streets, level and on a slope, told from their specifications alone. */
@Tag("slow")
class JunctionTest {

    private static final Lanes TWO = new Lanes(2, 350, 50);
    private static final Lanes ONE = new Lanes(1, 350, 50);
    private static final double MILLIMETRE = 0.1;

    private final JunctionChecks checks = new JunctionChecks(8, 20, 30);

    @Test
    void meetTheirRoads() {
        for (final JunctionSection junction : all()) {
            final JunctionWorks works = new JunctionWorks(junction);
            for (final Mouth mouth : junction.mouths()) {
                final double way = Math.toRadians(mouth.end().at().heading());
                final int into = mouth.in() ? 1 : -1;
                for (double across = 0.5; across < mouth.end().lanes().width(); across += 20) {
                    final Pose at = mouth.end().across(across);
                    for (final double far : new double[] {0.01, 5}) {
                        final double x = at.x() + into * far * Math.sin(way);
                        final double z = at.z() + into * far * Math.cos(way);
                        assertEquals(mouth.end().height(x, z), works.height(x, z).orElseThrow(), MILLIMETRE,
                                junction.name() + ", " + mouth.name());
                    }
                }
            }
        }
    }

    /** It has one height everywhere, with no step: nowhere over 1 cm does it rise more than its streets and a half. */
    @Test
    void sayWhichWayEachLaneHeadsAllThrough() {
        for (final JunctionSection junction : all()) {
            final JunctionWorks works = new JunctionWorks(junction);
            for (final Way way : works.ways()) {
                final List<Pose> path = works.path(way, 100);
                assertEquals(0, off(path.getFirst(), works.in(way.comes()).at()), 8, junction.name() + ", " + way);
                assertEquals(0, off(path.getLast(), works.out(way.goes()).at()), 8, junction.name() + ", " + way);
                for (int k = 1; k < path.size(); k++) {
                    assertEquals(0, off(path.get(k), path.get(k - 1)), 40, junction.name() + ", " + way);
                }
            }
        }
    }

    /** How many degrees the one is turned from the other. */
    private double off(final Pose one, final Pose other) {
        return Math.IEEEremainder(one.heading() - other.heading(), 360);
    }

    @Test
    void haveNoStep() {
        for (final JunctionSection junction : all()) {
            final JunctionWorks works = new JunctionWorks(junction);
            final double steepest = junction.mouths().stream().mapToDouble(mouth -> Math.hypot(mouth.end().slope()
                    .percent(), mouth.end().fall().percent())).max().orElseThrow() / 100;
            for (final Pose at : works.outline(1_000)) {
                OptionalDouble last = OptionalDouble.empty();
                for (double on = 0.001; on < 1; on += 0.001) {
                    // from its edge to its middle
                    final OptionalDouble high = works.height(at.x() + on * (50_000 - at.x()), at.z() + on * (70_000 - at
                            .z()));
                    if (high.isPresent() && last.isPresent()) {
                        final double far = 0.001 * Math.hypot(50_000 - at.x(), 70_000 - at.z());
                        assertTrue(Math.abs(high.getAsDouble() - last.getAsDouble()) <= far * (2 * steepest) + 1e-6,
                                junction.name() + " steps " + last + " to " + high);
                    }
                    last = high;
                }
                assertTrue(last.isPresent(), junction.name() + " has no middle");
            }
        }
    }

    /** From every lane that comes in there is a way to every other street, wide enough, and no edge is across any. */
    @Test
    void leadEverywhere() {
        for (final JunctionSection junction : all()) {
            final JunctionWorks works = new JunctionWorks(junction);
            for (final Mouth in : junction.mouths().stream().filter(Mouth::in).toList()) {
                for (final Mouth out : junction.mouths().stream().filter(mouth -> !mouth.in()).toList()) {
                    final List<Way> ways = works.ways().stream().filter(way -> way.comes().equals(in.name()) && way
                            .goes().equals(out.name())).toList();
                    assertEquals(in.street().equals(out.street()) ? 0 : in.end().lanes().count() * out.end().lanes()
                            .count(), ways.size(), junction.name());
                    for (final Way way : ways) {
                        final List<Pose> path = works.path(way, 100);
                        near(in.end().across(in.end().lanes().middle(way.in())), path.getFirst(), junction.name());
                        near(out.end().across(out.end().lanes().middle(way.out())), path.getLast(), junction.name());
                        assertTrue(path.stream().allMatch(at -> works.height(at.x(), at.z()).isPresent()), junction
                                .name() + way);
                    }
                }
            }
        }
    }

    private void near(final Pose one, final Pose other, final String what) {
        assertTrue(Math.hypot(one.x() - other.x(), one.z() - other.z()) < MILLIMETRE && Math.abs(one.up() - other.up())
                < MILLIMETRE, what + ": " + one + " and " + other);
    }

    @Test
    void areSound() {
        for (final JunctionSection junction : all()) {
            assertEquals(List.of(), checks.of(new JunctionWorks(junction)).stream().map(Finding::said).toList(),
                    junction.name());
        }
    }

    /** A road that leads keeps to its own slope all the way through, whatever comes to it from beside. */
    @Test
    void aRoadThatLeadsKeepsItsShape() {
        final List<Street> streets = List.of(street("north", 0, 4, 0), street("east", 90, 0, 0), street("south", 180,
                -4, 0), street("west", 270, 0, 0));
        final JunctionSection led = meeting("led", streets).laid(List.of("north", "south"));
        final JunctionSection none = meeting("none", streets).laid(List.of());
        assertEquals(4, steepest(led), 0.01);
        assertTrue(steepest(none) > 5, "" + steepest(none));
    }

    /** How steep the way straight through from the south is, at the most. */
    private double steepest(final JunctionSection junction) {
        final List<Pose> path = new JunctionWorks(junction).path(new Way("south in", 1, "north out", 1), 50);
        double steepest = 0;
        for (int k = 2; k < path.size(); k++) {
            steepest = Math.max(steepest, 100 * Math.abs(path.get(k).up() - path.get(k - 2).up()) /
                    Math.hypot(path.get(k).x() - path.get(k - 2).x(), path.get(k).z() - path.get(k - 2).z()));
        }
        return steepest;
    }

    @Test
    void whatIsWrongIsFound() {
        final JunctionSection hollow = meeting("in a hollow", List.of(street("north", 0, 3, 0), street("east", 90, 3,
                0), street("south", 180, 3, 0), street("west", 270, 3, 0))).laid(List.of());
        assertTrue(said(hollow).stream().anyMatch(one -> one.startsWith("water stands on it")),
                said(hollow).toString());
        final JunctionSection steep = meeting("steep", List.of(street("north", 0, 12, 0), street("east", 90, 0, 12),
                street("south", 180, -12, 0), street("west", 270, 0, -12))).laid(List.of());
        assertTrue(said(steep).stream().anyMatch(one -> one.contains("is steep: 12.0 %")), said(steep).toString());
        // corners so tight that nothing turns round them
        final JunctionSection tight = meeting("tight", List.of(narrow("north", 0), narrow("east", 90), narrow("south",
                180), narrow("west", 270))).laid(List.of());
        assertEquals(List.of(), said(tight));
        final List<Mouth> near = tight.mouths().stream().map(mouth -> new Mouth(mouth.name(), mouth.street(),
                mouth.in(), moved(mouth), 10)).toList();
        assertTrue(said(new JunctionSection("too tight", near)).stream().anyMatch(one -> one.contains("goes round")
                || one.contains("is clear of the edge")), said(new JunctionSection("too tight", near)).toString());
    }

    /** {@code mouth}'s end, 7 m nearer the middle. */
    private End moved(final Mouth mouth) {
        final Pose at = mouth.end().at();
        final double way = Math.toRadians(at.heading());
        final int into = mouth.in() ? 700 : -700;
        return new End(new Pose(at.x() + into * Math.sin(way), at.z() + into * Math.cos(way), at.up(), at.heading()),
                mouth.end().slope(), mouth.end().fall(), mouth.end().bend(), mouth.end().lanes());
    }

    @Test
    void whatIsNoJunctionIsRefused() {
        final JunctionSection cross = all().getFirst();
        assertThrows(IllegalArgumentException.class, () -> new JunctionSection("two ways", cross.mouths().subList(0,
                2)));
        assertThrows(IllegalArgumentException.class, () -> new JunctionSection("round a corner", cross.mouths(),
                List.of( new JunctionSection.Lead("north in", "east out")), new Given.Derived<>()));
    }

    @Test
    void theSameEverywhere() {
        assertEquals(List.of(), new Inexact().in(JunctionWorks.class));
        assertEquals(List.of(), new Inexact().in(Meeting.class));
    }

    private List<String> said(final JunctionSection junction) {
        return checks.of(new JunctionWorks(junction)).stream().map(Finding::said).toList();
    }

    private Meeting meeting(final String name, final List<Street> streets) {
        return new Meeting(name, 50_000, 70_000, 400, Side.RIGHT, streets);
    }

    private Street street(final String name, final double bearing, final double climbs, final double falls) {
        return new Street(name, bearing, TWO, TWO, 300, climbs, falls, 1_000);
    }

    private Street narrow(final String name, final double bearing) {
        return new Street(name, bearing, ONE, ONE, 0, 0, 0, 800);
    }

    private List<JunctionSection> all() {
        final List<JunctionSection> all = new ArrayList<>();
        all.add(meeting("a crossroads", List.of(street("north", 0, 0, 0), street("east", 90, 0, 0), street("south", 180,
                0, 0), street("west", 270, 0, 0))).laid(List.of()));
        all.add(meeting("a T", List.of(street("north", 0, 0, 0), street("east", 90, 0, 0), street("west", 270, 0, 0)))
                .laid(List.of("east", "west")));
        all.add(meeting("on a hillside", List.of(street("north", 0, 4, 0), street("east", 90, 0, 4), street("south",
                180, -4, 0), street("west", 270, 0, -4))).laid(List.of()));
        all.add(meeting("a street climbing through", List.of(street("north", 0, 4, 0), street("east", 90, 0, 0), street(
                "south", 180, -4, 0), street("west", 270, 0, 0))).laid(List.of("north", "south")));
        all.add(meeting("five ways", List.of(street("a", 0, 0, 0), street("b", 70, 0, 0), street("c", 140, 0, 0),
                street( "d", 215, 0, 0), street("e", 290, 0, 0))).laid(List.of()));
        all.add(meeting("six ways", List.of(street("a", 10, 0, 0), street("b", 70, 0, 0), street("c", 130, 0, 0),
                street( "d", 190, 0, 0), street("e", 250, 0, 0), street("f", 310, 0, 0))).laid(List.of("a", "d")));
        all.add(meeting("narrow lanes", List.of(narrow("north", 0), narrow("east", 90), narrow("south", 180), narrow(
                "west", 270))).laid(List.of()));
        all.add(new Meeting("keeping left", 50_000, 70_000, 400, Side.LEFT, List.of(street("north", 0, 0, 0), street(
                "east", 90, 0, 0), street("south", 180, 0, 0))).laid(List.of()));
        return all;
    }
}
