package melons.innocent.road.sections;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A section that is one road for both ways. */
class BothWaysTest {

    private static final Lanes ONE = new Lanes(75, List.of(375.0), 225);
    private static final BothWays SHARED = new BothWays(ONE, 90, ONE);

    /** A hundred metres due north and up four, told along either edge, its left edge where the map begins. */
    private PlainSection section(final Side along) {
        final Lanes all = new Lanes(225, List.of(375.0, 240.0, 375.0), 225);
        final End from = new End(new Pose(0, 0, 0, 0), new Grade(4), new Crossfall(0), new Curvature(0), all);
        return new PlainSection("both", from, new Run(10_000, new Curvature(0), new Grade(4), new Crossfall(0)), along,
                all);
    }

    @Test
    void itIsComeIntoAndLeftByEitherEnd() {
        for (final Side along : List.of(Side.LEFT, Side.RIGHT)) {
            final Works works = section(along).shared(SHARED).works();
            assertEquals(List.of(Way.MAIN, Way.AGAINST), works.comes().stream().map(Works.Gate::road).toList());
            assertEquals(List.of(Way.MAIN, Way.AGAINST), works.goes().stream().map(Works.Gate::road).toList());
            // north on the right, its left edge by the middle; south on the left, its left edge by the middle too
            stands(works.in(Way.MAIN), 765, 0, 0, 0, 4);
            stands(works.out(Way.MAIN), 765, 10_000, 400, 0, 4);
            stands(works.in(Way.AGAINST), 675, 10_000, 400, 180, -4);
            stands(works.out(Way.AGAINST), 675, 0, 0, 180, -4);
        }
    }

    private void stands(final End end, final double x, final double z, final double up, final double heading,
                        final double slope) {
        assertEquals(x, end.at().x(), 1e-6);
        assertEquals(z, end.at().z(), 1e-6);
        assertEquals(up, end.at().up(), 1e-6);
        assertEquals(0, Math.IEEEremainder(heading - end.at().heading(), 360), 1e-9);
        assertEquals(slope, end.slope().percent(), 1e-9);
        assertEquals(ONE, end.lanes());
    }

    @Test
    void eachWayHasItsOwnLaneAndIsGoneTheWayItsTrafficGoes() {
        for (final Side along : List.of(Side.LEFT, Side.RIGHT)) {
            final Works works = section(along).shared(SHARED).works();
            assertEquals(List.of(new Way(Way.MAIN, 1, Way.MAIN, 1), new Way(Way.AGAINST, 1, Way.AGAINST, 1)), works
                    .ways());
            final List<Pose> north = works.path(works.ways().getFirst(), 1_000);
            final List<Pose> south = works.path(works.ways().getLast(), 1_000);
            north.forEach(at -> assertEquals(1_440 - 225 - 187.5, at.x(), 1e-6));
            south.forEach(at -> assertEquals(225 + 187.5, at.x(), 1e-6));
            assertTrue(north.getFirst().z() < north.getLast().z());
            assertTrue(south.getFirst().z() > south.getLast().z());
        }
    }

    @Test
    void whatGoesEitherWayIsAsWideAsTheRoad() {
        assertThrows(IllegalArgumentException.class, () -> section(Side.LEFT).shared(new BothWays(ONE, 100, ONE)));
        assertThrows(IllegalArgumentException.class, () -> new BothWays(ONE, -1, ONE));
    }
}
