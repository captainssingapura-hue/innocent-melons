package melons.innocent.maps.offroad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.works.Laying;
import melons.innocent.grounds.works.Stretch;
import org.junit.jupiter.api.Test;

/** What is run into and jumped off on the park's field: each where, as high and as steep as it is marked. In metres. */
class SolidTest {

    private final ParkLand land = new ParkLand();
    private final double field = -land.datum() / 100;

    private Piece called(final String name) {
        return land.pieces().all().stream().filter(piece -> piece.called().equals(name)).findFirst().orElseThrow();
    }

    /** Whether something of what is built is at a spot, so high over the field. */
    private boolean solid(final Piece piece, final double across, final double high, final double along) {
        final Stretch built = ((Laying) piece).on(land.relief());
        final Spot at = new Spot(across, field + high, along).times(100).minus(built.banked().at());
        for (final Umbrella.Fitted one : built.banked().solid().lengths()) {
            if (one.umbrella().form().orElseThrow().off(one.stands().inward(at)).far() < 0) {
                return true;
            }
        }
        return false;
    }

    @Test
    void aWallIsAsHighAsItIsMarkedAndFoundedInTheGround() {
        for (final String name : List.of("Wall 0.5 m", "Wall 2 m", "Wall 45°")) {
            final Wall wall = (Wall) called(name);
            final double high = wall.centimetres() / 100.0;
            assertTrue(solid(wall, wall.across(), high - 0.01, wall.middle()), name);
            assertFalse(solid(wall, wall.across(), high + 0.01, wall.middle()), name);
            assertTrue(solid(wall, wall.across(), -0.2, wall.middle()), name);
        }
    }

    @Test
    void aTurnedWallTurnsWhoComesFromTheWestToTheNorth() {
        final Wall wall = (Wall) called("Wall 45°");
        assertTrue(solid(wall, wall.across() + 2, 0.5, wall.middle() + 2));
        assertTrue(solid(wall, wall.across() - 2, 0.5, wall.middle() - 2));
        assertFalse(solid(wall, wall.across() + 2, 0.5, wall.middle() - 2));
        assertFalse(solid(wall, wall.across() - 2, 0.5, wall.middle() + 2));
    }

    @Test
    void thePostsStandInARowWithRoomBetweenThem() {
        final Posts row = (Posts) called("Posts");
        for (int one = 0; one < row.many(); one++) {
            assertTrue(solid(row, row.across() + row.from(one), 1, row.middle()), "post " + one);
            assertFalse(solid(row, row.across() + row.from(one) + row.next() / 2, 1, row.middle()), "after " + one);
        }
        final Posts gate = (Posts) called("Gate 2.6 m");
        assertTrue(solid(gate, gate.across(), 1, gate.middle() - 1.3));
        assertTrue(solid(gate, gate.across(), 1, gate.middle() + 1.3));
        assertFalse(solid(gate, gate.across(), 1, gate.middle()));
    }

    @Test
    void aDropGoesUpToALevelDeckAndEndsSheer() {
        for (final String name : List.of("Drop 0.5 m", "Drop 1 m", "Drop 2 m")) {
            final Ramp drop = (Ramp) called(name);
            final double end = drop.plot().east();
            for (final double back : new double[] {0.05, drop.deck() - 0.05}) {
                assertTrue(solid(drop, end - back, drop.tall() - 0.01, drop.middle()), name);
                assertFalse(solid(drop, end - back, drop.tall() + 0.01, drop.middle()), name);
            }
            assertFalse(solid(drop, end + 0.05, 0.01, drop.middle()), name);
        }
    }

    @Test
    void aRampIsAsSteepAsItIsMarkedAllTheWayToItsEnd() {
        for (final String name : List.of("Ramp 10°", "Ramp 15°", "Ramp 20°")) {
            final Ramp ramp = (Ramp) called(name);
            for (double on = 0.5; on < ramp.rises(); on += 0.5) {
                final double high = on * Math.tan(Math.toRadians(ramp.degrees()));
                assertTrue(solid(ramp, ramp.west() + on, high - 0.01, ramp.middle()), name);
                assertFalse(solid(ramp, ramp.west() + on, high + 0.01, ramp.middle()), name);
            }
            assertFalse(solid(ramp, ramp.plot().east() + 0.05, 0.01, ramp.middle()), name);
        }
    }

    @Test
    void thereIsLevelFieldToComeToEachFastAndToStopBehindIt() {
        for (final Piece piece : land.pieces().all()) {
            if (piece instanceof Wall || piece instanceof Ramp) {
                final Piece.Plot plot = piece.plot();
                final double along = (plot.south() + plot.north()) / 2;
                for (double across = plot.west() - 40; across <= plot.east() + 60; across += 5) {
                    assertEquals(field, land.high(across * 100, along * 100) / 100, 1e-6, piece.called());
                }
            }
        }
    }
}
