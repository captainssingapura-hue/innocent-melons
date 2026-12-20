package melons.innocent.road.sections.making;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Finding;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Line;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.PlainWorks;
import melons.innocent.road.sections.Step;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.WorksChecks;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import melons.innocent.road.standard.Rules;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A section that bends, climbs and tilts as often as it likes, each by itself: the very surface that sections cut
 * wherever any of the three begins to change otherwise make together.
 */
class WholeTest {

    private static final Owned.Owner ROAD = new Owned.Owner.OfRoad("a road");
    private final Lanes lanes = new Lanes(2, 350, 100);
    private final End from = new End(new Pose(1_000, -2_000, 30_000, 35), new Grade(2), new Crossfall(2.5),
            new Curvature(0), lanes);
    private final List<Step> bends = List.of(new Step(5_000, 0), new Step(6_000, 1 / 20_000.0), new Step(9_000, 1
            / 20_000.0), new Step(9_500, -1 / 25_000.0), new Step(10_500, -1 / 25_000.0));
    // neither begins to change where the road begins to bend, and once only a hand's breadth from there
    private final List<Step> slopes = List.of(new Step(4_990, 2), new Step(8_000, -1), new Step(10_000, -1), new Step(
            9_000, 2));
    private final List<Step> falls = List.of(new Step(4_300, 2.5), new Step(6_700, 5), new Step(9_200, 5), new Step(
            7_000, -4));

    private Trace trace(final Side branches) {
        return new Trace("a road", from, branches, bends, slopes, falls);
    }

    @Test
    void itIsTheSurfaceThatSectionsCutWhereverAnythingChangesMakeTogether() {
        for (final Side side : Side.values()) {
            final Trace.Cut cut = trace(side).cut(List.of(), ROAD);
            final PlainWorks whole = new PlainWorks(trace(side).whole());
            assertTrue(cut.sections().size() > 10, "cut into " + cut.sections().size());
            assertEquals(cut.out(), whole.out());
            for (final Owned one : cut.sections()) {
                final List<Pose> spots = new ArrayList<>(one.section().works().outline(300));
                spots.addAll(one.section().works().path(new Way(Way.MAIN, 1, Way.MAIN, 1), 300));
                for (final Pose at : spots) {
                    final List<Double> heights = whole.heights(at.x(), at.z());
                    assertEquals(1, heights.size(), "once, where one run goes on from another too: " + at);
                    assertEquals(at.up(), heights.getFirst(), 1e-6);
                }
            }
            assertTrue(whole.height(from.at().x(), from.at().z() - 5_000).isEmpty(), "and nowhere else");
        }
    }

    @Test
    void itsLanesAndItsEdgesGoOnWithoutABreak() {
        final PlainWorks whole = new PlainWorks(trace(Side.RIGHT).whole());
        for (final List<Pose> line : List.of(whole.path(new Way(Way.MAIN, 2, Way.MAIN, 2), 100), whole.sides(100)
                .getFirst(), whole.sides(100).getLast())) {
            for (int k = 1; k < line.size(); k++) {
                final Pose one = line.get(k - 1);
                final Pose other = line.get(k);
                assertTrue(Math.hypot(other.x() - one.x(), other.z() - one.z()) < 105);
                assertTrue(Math.abs(other.up() - one.up()) < 8);
            }
        }
        assertEquals(40_000, whole.length(), 1e-6);
    }

    @Test
    void whereItGoesOverItselfItIsThereMoreThanOnce() {
        final double round = 2 * Math.PI * 5_000;
        final PlainSection wound = new PlainSection("a ramp", new End(new Pose(0, 0, 0, 0), new Grade(4), new Crossfall(
                3), new Curvature(1 / 5_000.0), lanes), new Line(List.of(new Step(round, 1 / 5_000.0), new Step(1.5
                        * round, 1 / 5_000.0)), List.of(new Step(2.5 * round, 4)), List.of(new Step(round, 3))), lanes);
        final PlainWorks works = new PlainWorks(wound);
        final List<Double> heights = works.heights(400, 100);
        assertEquals(3, heights.size(), "gone by three times: " + heights);
        assertEquals(0.04 * round, heights.get(1) - heights.get(0), 1, "each a turn's climb over the last");
        assertEquals(heights.get(2), works.height(400, 100).orElseThrow(), "asked for one, it says the highest");
    }

    @Test
    void whatItsStandardDoesNotAllowIsFoundWhereItIs() {
        final Rules rules = new CommonStandard().rules(new CommonRoad.Slip(CommonRoad.Slip.Speed.KMH_60));
        final WorksChecks checks = new WorksChecks(rules, rules);
        assertEquals(List.of(), checks.of(trace(Side.RIGHT).whole().works()));
        final List<Step> jerked = new ArrayList<>(bends);
        jerked.set(1, new Step(500, 1 / 20_000.0));
        final List<Finding> found = checks.of(new Trace("a road", from, Side.RIGHT, jerked, slopes, falls).whole()
                .works());
        assertTrue(found.stream().anyMatch(one -> one.what().contains("50 m along") && one.what().contains(
                "comes to its bend")), found.toString());
    }

    @Test
    void oneThatGrowsWiderDoesNothingElseOnTheWay() {
        final Lanes wider = new Lanes(2, 375, 100);
        assertThrows(IllegalArgumentException.class, () -> new PlainSection("wider", from, new Line(bends, slopes,
                falls), wider).works());
        assertThrows(IllegalArgumentException.class, () -> new Line(List.of(new Step(0, 1)), slopes, falls));
    }
}
