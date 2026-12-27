package melons.innocent.earth.globe;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Spots, tiles and the view agree with one another, from far off and from near, from above and leaning. */
class GlobeTest {

    private static final double CLOSE = 1e-6;

    private final Spot melon = new Spot(1.28, 103.86);
    private final List<Eye> eyes = List.of(new Eye(melon, 3, 0, 0), new Eye(new Spot(47, -120), 0.2, 50, 30),
            new Eye(new Spot(-80, 170), 1, 20, -100), new Eye(new Spot(35, 105), 0.02, 0, 0));

    @Test
    void aSpotIsFoundAgainFromItsPoint() {
        for (final Spot spot : List.of(melon, new Spot(-33, 179.5), new Spot(66, -45), new Spot(-90, 0))) {
            assertEquals(spot.north(), spot.point().spot().north(), CLOSE);
            assertEquals(1, spot.point().length(), CLOSE);
        }
        assertEquals(melon.east(), melon.point().spot().east(), CLOSE);
    }

    @Test
    void aQuarterOfTheWayRoundIsAQuarter() {
        assertEquals(Math.PI / 2 * Spot.RADIUS_KM, new Spot(0, 0).km(new Spot(0, 90)), 0.001);
        assertEquals(Math.PI / 2 * Spot.RADIUS_KM, new Spot(0, 0).km(new Spot(90, 20)), 0.001);
    }

    @Test
    void theCoarsestTilesAreTheWholeGlobeAndATilesPartsAreTheTile() {
        final List<Tile> all = new Tile(0, 0, 0).coarsest();
        assertEquals(32, all.size());
        assertEquals(new Spot(90, -180), all.getFirst().at(0, 0));
        assertEquals(new Spot(-90, 180), all.getLast().at(1, 1));
        final Tile tile = new Tile(2, 5, 7);
        assertEquals(tile.at(0, 0), tile.parts().getFirst().at(0, 0));
        assertEquals(tile.at(1, 1), tile.parts().getLast().at(1, 1));
        assertEquals(tile.at(0.5, 0.5), tile.parts().getFirst().at(1, 1));
    }

    @Test
    void whatIsLookedAtIsInTheMiddle() {
        for (final Eye eye : eyes) {
            final View view = new View(eye, 800, 600);
            final View.Pixel middle = view.pixel(eye.at().point()).orElseThrow();
            assertEquals(400, middle.x(), CLOSE);
            assertEquals(300, middle.y(), CLOSE);
        }
    }

    @Test
    void aSpotUnderAPointOfThePictureIsAtThatPoint() {
        for (final Eye eye : eyes) {
            final View view = new View(eye, 800, 600);
            for (final View.Pixel pixel : List.of(new View.Pixel(300, 250), new View.Pixel(480, 390))) {
                final View.Pixel again = view.pixel(view.spot(pixel).orElseThrow().point()).orElseThrow();
                assertEquals(pixel.x(), again.x(), 0.01);
                assertEquals(pixel.y(), again.y(), 0.01);
            }
        }
    }

    @Test
    void northIsUpAndEastIsRight() {
        final View view = new View(new Eye(melon, 3, 0, 0), 800, 600);
        assertTrue(view.pixel(new Spot(20, melon.east()).point()).orElseThrow().y() < 300);
        assertTrue(view.pixel(new Spot(melon.north(), 120).point()).orElseThrow().x() > 400);
    }

    @Test
    void theFarSideIsNotSeenAndTheSkyIsNoSpot() {
        final View view = new View(new Eye(melon, 3, 0, 0), 800, 600);
        assertEquals(Optional.empty(), view.pixel(new Spot(-1.28, -76.14).point()));
        assertEquals(Optional.empty(), view.spot(new View.Pixel(0, 0)));
    }

    /** Wherever there is ground in the picture there is one tile for it and one only. */
    @Test
    void everySpotInThePictureIsOnOneTile() {
        for (final Eye eye : eyes) {
            final View view = new View(eye, 800, 600);
            final List<Tile> tiles = view.tiles(6);
            for (int x = 5; x < 800; x += 79) {
                for (int y = 5; y < 600; y += 59) {
                    view.spot(new View.Pixel(x, y)).ifPresent(spot -> assertEquals(1, tiles.stream().filter(tile ->
                            on(tile, spot)).count(), eye + " " + spot));
                }
            }
            assertFalse(tiles.isEmpty());
            assertTrue(tiles.size() < 250, eye + " takes " + tiles.size() + " tiles");
        }
    }

    private boolean on(final Tile tile, final Spot spot) {
        return spot.north() < tile.north() && spot.north() >= tile.north() - tile.degrees() && spot.east() >= tile
                .west() && spot.east() < tile.west() + tile.degrees();
    }

    @Test
    void theGroundGoesWithTheHand() {
        final Eye before = new Eye(new Spot(30, 100), 0.5, 0, 0);
        final double pixel = new View(before, 800, 600).radii();
        final View after = new View(before.dragged(20 * pixel, 10 * pixel), 800, 600);
        final View.Pixel now = after.pixel(before.at().point()).orElseThrow();
        assertEquals(420, now.x(), 0.5);
        assertEquals(290, now.y(), 0.5);
    }
}
