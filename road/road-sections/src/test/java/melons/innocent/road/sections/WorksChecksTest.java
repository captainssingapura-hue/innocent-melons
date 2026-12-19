package melons.innocent.road.sections;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.standard.Rules;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Sections held to the common standard: a sound one has nothing found, and each way one can be wrong is found. */
class WorksChecksTest {

    private final Forks forks = new Forks();
    private final CommonStandard standard = new CommonStandard();
    private final Rules slip = standard.rules(new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_60));

    @Test
    void aGentleOneIsSound() {
        for (final Side side : Side.values()) {
            for (final ForkSection.Kind kind : ForkSection.Kind.values()) {
                assertEquals(List.of(), found(forks.fork(shape("uphill"), side, kind, 150)), side + " " + kind);
            }
        }
    }

    @Test
    void aCrestInTooShortALengthIsFound() {
        final List<Finding> found = found(forks.fork(shape("over a crest"), Side.RIGHT, ForkSection.Kind.PARTING,
                100));
        assertTrue(found.stream().anyMatch(one -> one.what().equals("the road, lane 1 goes over a crest in")
                && one.is() == 100 && one.may() > 150), found.toString());
        final List<Finding> longer = found(forks.fork(shape("over a crest"), Side.RIGHT, ForkSection.Kind.PARTING,
                200));
        assertTrue(longer.stream().noneMatch(one -> one.what().contains("crest")), longer.toString());
    }

    @Test
    void aBranchThatPeelsAwayTooFastIsFound() {
        final List<Finding> found = found(forks.fork(shape("uphill"), Side.RIGHT, ForkSection.Kind.PARTING, 60));
        assertTrue(found.stream().anyMatch(one -> one.what().startsWith("the branch comes to its bend")
                || one.what().startsWith("the branch at the nose pushes")), found.toString());
    }

    @Test
    void tooSteepAndTooFarBankedAreFound() {
        final Forks.Shape steep = new Forks.Shape("steep", new double[] {8, 8}, new double[] {2, 2}, new double[] {0,
            0}, new int[] {3, 3, 1}, 10);
        final List<Finding> found = found(forks.fork(steep, Side.LEFT, ForkSection.Kind.PARTING, 150));
        assertTrue(found.stream().anyMatch(one -> one.what().contains("is steep") && one.may() == 5), found.toString());
        assertTrue(found.stream().anyMatch(one -> one.what().equals("the branch at the nose falls across")
                && Math.abs(one.is() - 10) < 1e-6 && one.may() == 8), found.toString());
        assertEquals("the branch at the nose falls across: 10.0 %, and may be at most 8.0 %", found.stream().filter(
                one -> one.what().contains("falls across")).findFirst().orElseThrow().said());
    }

    @Test
    void waterThatGathersIsFound() {
        for (final Side side : Side.values()) {
            final Forks.Shape valley = new Forks.Shape("valley", new double[] {3, 3}, new double[] {side.sign() * 4,
                side.sign() * 4}, new double[] {0, 0}, new int[] {3, 3, 1}, -2);
            final List<Finding> found = found(forks.fork(valley, side, ForkSection.Kind.PARTING, 150));
            assertTrue(found.size() == 1 && found.getFirst().what().contains("water gathers") && Math.abs(found
                    .getFirst().is() - 2) < 1e-6, side + " " + found);
        }
    }

    @Test
    void lanesThatDoNotAddUpAreRefused() {
        final End from = new End(new Pose(0, 0, 0, 0), new Grade(0), new Crossfall(0), new Curvature(0), new Lanes(4,
                350, 50));
        final Run run = new Run(15_000, new Curvature(0), new Grade(0), new Crossfall(0));
        assertThrows(IllegalArgumentException.class, () -> new ForkSection("too few", ForkSection.Kind.PARTING, from,
                run, new Lanes(2, 350, 50), Side.RIGHT, new Lanes(1, 350, 50), new Crossfall(0), 150));
        assertThrows(IllegalArgumentException.class, () -> new ForkSection("too many", ForkSection.Kind.PARTING, from,
                run, new Lanes(5, 350, 50), Side.RIGHT, new Lanes(1, 350, 50), new Crossfall(0), 150));
    }

    private Forks.Shape shape(final String name) {
        return forks.shapes().stream().filter(shape -> shape.name().equals(name)).findFirst().orElseThrow();
    }

    private List<Finding> found(final ForkSection fork) {
        return new WorksChecks(standard.rules(new CommonRoad.Expressway(CommonRoad.Expressway.Speed.KMH_80)), slip).of(
                new ForkWorks(fork));
    }
}
