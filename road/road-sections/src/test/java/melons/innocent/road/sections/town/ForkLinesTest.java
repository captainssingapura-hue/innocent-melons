package melons.innocent.road.sections.town;

import melons.innocent.road.sections.End;
import melons.innocent.road.sections.ForkSection;
import melons.innocent.road.sections.ForkWorks;
import melons.innocent.road.sections.Ruled;
import melons.innocent.road.sections.Way;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The lines that go along each fork of the made-up map. */
class ForkLinesTest {

    private final List<ForkWorks> forks = new TownMap().map().sections().stream().map(one -> one.section()).filter(
            ForkSection.class::isInstance).map(one -> new ForkWorks((ForkSection) one)).toList();

    @Test
    void betweenItsLinesItIsStraightAcross() {
        assertEquals(96, forks.size());
        for (final ForkWorks fork : forks) {
            final List<List<Pose>> lines = fork.lines(400, 0, fork.length());
            assertEquals(4, lines.size());
            for (int line = 1; line < lines.size(); line++) {
                for (int k = 0; k < lines.get(line).size(); k++) {
                    final Pose left = lines.get(line - 1).get(k);
                    final Pose right = lines.get(line).get(k);
                    for (double share = 0.02; share < 1; share += 0.12) {
                        final double up = fork.height(left.x() + share * (right.x() - left.x()), left.z() + share
                                * (right.z() - left.z())).orElseThrow();
                        assertEquals(up, left.up() + share * (right.up() - left.up()), 1, fork.spec().name());
                    }
                }
            }
        }
    }

    @Test
    void atItsNoseEitherRoadIsMetAllTheWayAcross() {
        for (final ForkWorks fork : forks) {
            final boolean joins = fork.spec().kind() == ForkSection.Kind.JOINING;
            final boolean right = fork.spec().side() == Side.RIGHT;
            final List<Pose> nose = fork.lines(400, 0, fork.length()).stream().map(line -> joins ? line.getFirst()
                    : line.getLast()).toList();
            final End main = joins ? fork.in() : fork.out();
            met(main, nose.get(right ? 0 : 2), nose.get(right ? 1 : 3));
            met(fork.branch(), nose.get(right ? 2 : 0), nose.get(right ? 3 : 1));
        }
    }

    private void met(final End end, final Pose left, final Pose right) {
        for (final Pose[] both : new Pose[][] {{end.across(0), left}, {end.across(end.lanes().width()), right}}) {
            assertEquals(both[0].x(), both[1].x(), 0.1);
            assertEquals(both[0].z(), both[1].z(), 0.1);
            assertEquals(both[0].up(), both[1].up(), 0.5);
        }
    }

    @Test
    void theyGoTheWayItsTrafficGoesFromLeftToRight() {
        for (final ForkWorks fork : forks) {
            final Way through = fork.ways().stream().filter(way -> !way.turns()).findFirst().orElseThrow();
            final List<Pose> lane = fork.path(through, 100);
            final List<List<Pose>> lines = fork.lines(400, 0, fork.length());
            final double dx = lane.getLast().x() - lane.getFirst().x();
            final double dz = lane.getLast().z() - lane.getFirst().z();
            for (final List<Pose> line : lines) {
                assertTrue(dx * (line.getLast().x() - line.getFirst().x()) + dz * (line.getLast().z() - line.getFirst()
                        .z()) > 0, fork.spec().name());
            }
            final Pose left = lines.getFirst().getFirst();
            final Pose right = lines.getLast().getFirst();
            assertTrue(dz * (right.x() - left.x()) - dx * (right.z() - left.z()) > 0, fork.spec().name());
        }
    }

    @Test
    void eitherRoadHasAnEdgeOnEachSideOnceTheyAreApart() {
        for (final ForkWorks fork : forks) {
            final boolean joins = fork.spec().kind() == ForkSection.Kind.JOINING;
            final double length = fork.length();
            final List<Ruled> apart = joins ? fork.ruled(400, 0, 300) : fork.ruled(400, length - 300, length);
            final List<Ruled> together = joins ? fork.ruled(400, length - 300, length) : fork.ruled(400, 0, 300);
            for (final Ruled.Kind kind : List.of(Ruled.Kind.LEFT, Ruled.Kind.RIGHT)) {
                assertEquals(2, apart.stream().filter(one -> one.kind() == kind).count(), fork.spec().name());
                assertEquals(1, together.stream().filter(one -> one.kind() == kind).count(), fork.spec().name());
            }
        }
    }
}
