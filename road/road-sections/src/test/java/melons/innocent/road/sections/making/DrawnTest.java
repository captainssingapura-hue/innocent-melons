package melons.innocent.road.sections.making;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.JunctionChecks;
import melons.innocent.road.sections.JunctionWorks;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Roads drawn from one end to another by corners between, and a roundabout. */
class DrawnTest {

    private static final Lanes ONE = new Lanes(1, 350, 50);
    private static final Lanes TWO = new Lanes(2, 350, 50);

    @Test
    void comesExactlyToItsEnd() {
        // round two corners; and from an end that bends to another that does, by a swing either way
        arrives(drawn(end(0, 0, 0, 0), end(-30_000, 15_000, 180, 0), List.of(new Corner(0, 30_000), new Corner(-30_000,
                30_000)), 5_000));
        arrives(drawn(end(0, 0, 90, 0.00003), end(60_000, 6_000, 90, -0.00003), List.of(), 0).swung(12_000));
    }

    private void arrives(final Drawn drawn) {
        final Trace trace = drawn.trace(flat -> List.of());
        final End out = trace.cut(List.of(), new Owned.Owner.OfRoad("a road")).out();
        assertEquals(drawn.to().at().x(), out.at().x(), 0.01);
        assertEquals(drawn.to().at().z(), out.at().z(), 0.01);
        assertEquals(0, Math.IEEEremainder(drawn.to().at().heading() - out.at().heading(), 360), 1e-6);
        assertEquals(drawn.to().bend().value(), out.bend().value(), 1e-9);
        assertEquals(drawn.to().fall().percent(), out.fall().percent(), 1e-9);
    }

    @Test
    void whatCannotBeDrawnIsRefused() {
        final End from = end(0, 0, 0, 0);
        final List<Corner> corners = List.of(new Corner(0, 30_000), new Corner(-30_000, 30_000));
        // too wide a curve for its room, and an end that is not where its last corner leads
        final Drawn wide = drawn(from, end(-30_000, 15_000, 180, 0), corners, 20_000);
        assertThrows(IllegalArgumentException.class, () -> wide.trace(flat -> List.of()));
        final Drawn off = drawn(from, end(-30_000, 15_000, 170, 0), List.of(corners.getFirst()), 5_000);
        assertThrows(IllegalArgumentException.class, () -> off.trace(flat -> List.of(new Step(-1, 0))));
    }

    @Test
    void aRoundaboutIsSoundWithAnyStreets() {
        for (final List<Integer> bearings : List.of(List.of(0, 90, 180, 270), List.of(20, 140, 260), List.of(0, 50, 130,
                200, 310))) {
            final List<Owned> laid = new Roundabout("a circle", 0, 0, 0, 6_000, ONE, bearings.stream().map(bearing ->
                    new Meeting.Street("street " + bearing, bearing, TWO, TWO, 300, 0, 0, 1_000)).toList()).laid();
            assertEquals(2 * bearings.size(), laid.size());
            for (final Owned one : laid) {
                if (one.section().works() instanceof JunctionWorks junction) {
                    assertEquals(List.of(), new JunctionChecks(8, 20, 30).of(junction), bearings.toString());
                }
            }
        }
        assertThrows(IllegalArgumentException.class, () -> new Roundabout("too close", 0, 0, 0, 6_000, ONE, List.of(
                new Meeting.Street("one", 0, TWO, TWO, 300, 0, 0, 1_000), new Meeting.Street("other", 25, TWO, TWO, 300,
                        0, 0, 1_000))).laid());
    }

    private Drawn drawn(final End from, final End to, final List<Corner> corners, final double round) {
        return new Drawn("a road", from, to, corners, round, round, 3_000, 40, 2.5, 2.5);
    }

    private End end(final double x, final double z, final double heading, final double bend) {
        return new End(new Pose(x, z, 0, heading), new Grade(0), new Crossfall(0), new Curvature(bend), ONE);
    }
}
