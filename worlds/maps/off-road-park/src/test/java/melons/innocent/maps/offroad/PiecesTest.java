package melons.innocent.maps.offroad;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import melons.innocent.grounds.core.Ground;
import org.junit.jupiter.api.Test;

/** The slopes on the park's field: as steep as they are marked, driven onto from level ground, and all of grass. */
class PiecesTest {

    private final ParkLand land = new ParkLand();
    private final List<Piece> all = land.pieces().all();

    /** How high the land is over the field, in metres. */
    private double over(final double across, final double along) {
        return (land.high(across * 100, along * 100) + land.datum()) / 100;
    }

    private double middle(final double from, final double to) {
        return (from + to) / 2;
    }

    /** How many degrees a rise over a run of one metre is. */
    private double degrees(final double rise) {
        return Math.toDegrees(Math.atan(rise));
    }

    @Test
    void aClimbIsAsSteepAsItIsMarkedAllTheWayUpAndDownAndAcrossItsWay() {
        for (final Piece piece : all) {
            if (piece instanceof Climb climb) {
                final Piece.Plot plot = climb.plot();
                for (double x = plot.west() + 0.5; x < plot.east(); x += 2) {
                    for (double in = 0; in + 1 <= Climb.TALL / climb.rise(); in += 0.5) {
                        assertEquals(climb.degrees(), degrees(over(x, plot.south() + in + 1) - over(x, plot.south()
                                + in)), 1e-6, climb.called());
                        assertEquals(climb.degrees(), degrees(over(x, plot.north() - in - 1) - over(x, plot.north()
                                - in)), 1e-6, climb.called());
                    }
                    assertEquals(Climb.TALL, over(x, middle(plot.south(), plot.north())), 1e-9, "level on top");
                }
            }
        }
    }

    @Test
    void aSideSlopeLeansAsFarAsItIsMarkedAndIsLevelAlong() {
        for (final Piece piece : all) {
            if (piece instanceof SideSlope side) {
                final Piece.Plot plot = side.plot();
                for (double z = plot.south() + 30; z <= plot.north() - 30; z += 5) {
                    for (double x = plot.west() + 1; x < plot.east(); x++) {
                        assertEquals(side.degrees(), degrees(over(x, z) - over(x - 1, z)), 1e-6, side.called());
                        assertEquals(over(x, z), over(x, z - 1), 1e-9, side.called());
                    }
                }
            }
        }
    }

    @Test
    void eachIsComeToFromLevelGroundAndStandsApartFromTheNext() {
        for (final Piece piece : all) {
            final Piece.Plot plot = piece.plot();
            final double x = middle(plot.west(), plot.east());
            assertEquals(0, over(x, plot.south() - 0.1), 1e-9, piece.called());
            assertEquals(0, over(x, plot.north() + 0.1), 1e-9, piece.called());
            for (final Piece other : all) {
                if (other != piece) {
                    assertEquals(0, other.high(x, middle(plot.south(), plot.north())), 1e-9, piece.called());
                }
            }
        }
    }

    @Test
    void allOfThemAreGrassHoweverSteep() {
        for (final Piece piece : all) {
            final Piece.Plot plot = piece.plot();
            assertEquals(Ground.GRASS, land.cover(middle(plot.west(), plot.east()) * 100, plot.south() * 100 + 200,
                    land.high(0, 0), 0.7), piece.called());
        }
    }

    @Test
    void theyGoFromTenDegreesToFortyFive() {
        final List<String> called = all.stream().map(Piece::called).toList();
        assertTrue(called.containsAll(List.of("10°", "45°", "Side 10°", "Side 45°")));
    }
}
