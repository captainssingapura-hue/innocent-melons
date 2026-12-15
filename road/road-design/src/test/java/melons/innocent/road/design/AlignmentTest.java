package melons.innocent.road.design;

import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;
import melons.innocent.road.spec.Strip;
import melons.innocent.road.spec.Strips;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.standard.common.CommonStandard;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A road's line over the map: straight on where it is straight, round and back to where it started where it goes all
 * the way round; heading where its bends add up to; and moved by each spiral no further than the design paper says.
 */
class AlignmentTest {

    private static final double RADIUS = 30_000;

    private final CommonRoad highway = new CommonRoad.Highway(CommonRoad.Standing.NATIONAL,
            CommonRoad.Highway.Speed.KMH_80);
    private final Section straight = new Section(50_000, List.of(new Laid(350)));
    private final Bend right = new Bend.Curve(RADIUS, Side.RIGHT);
    private final Pose start = new Pose(100, 200, 300, 90);

    @Test
    void straightOnTheWayItHeads() {
        final Alignment line = line(straight);
        assertEquals(50_100, line.end().x(), 1e-6);
        assertEquals(200, line.end().z(), 1e-6);
        assertEquals(12_445, line.at(12_345).x(), 1e-6);
    }

    @Test
    void allTheWayRoundBackToWhereItStarted() {
        final Alignment line = line(straight.then(2 * Math.PI * RADIUS).bending(right));
        assertEquals(start.x(), line.end().x(), 1e-4);
        assertEquals(start.z(), line.end().z(), 1e-4);
        assertEquals(start.heading() + 360, line.end().heading(), 1e-9);
        // half way round it is across the circle, to its right
        assertEquals(start.z() - 2 * RADIUS, line.at(Math.PI * RADIUS).z(), 1e-4);
    }

    @Test
    void eachSpiralMovingItNoFurtherThanItShould() {
        final double round = RADIUS * Math.toRadians(40);
        final Alignment line = line(straight, straight.then(round).bending(right), straight);
        assertEquals(130, line.end().heading(), 1e-9);
        final double spiral = line.road().bend().seams().getFirst().length();
        // without spirals: along, round the arc, and on
        final double turn = Math.toRadians(40);
        final double x = 50_000 + RADIUS * Math.sin(turn) + 50_000 * Math.cos(turn);
        final double z = -RADIUS * (1 - Math.cos(turn)) - 50_000 * Math.sin(turn);
        final double moved = Math.hypot(line.end().x() - start.x() - x, line.end().z() - start.z() - z);
        assertTrue(moved > 1 && moved <= 2 * spiral * spiral / (24 * RADIUS), "moved " + moved);
    }

    private Alignment line(final Section... sections) {
        final Road road = new Road("road", highway, new Given.Derived<>(), new Given.Derived<>(), new Strips(
                List.of(new Strip.Lane("lane", Strip.Way.WITH)), 0), new End.Placed(start), new End.Free(),
                List.of(sections), List.of(), List.of());
        return new Alignment(new Worked(road, new CommonStandard().rules(highway)), start);
    }
}
