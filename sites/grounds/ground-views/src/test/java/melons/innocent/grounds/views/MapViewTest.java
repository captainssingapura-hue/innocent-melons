package melons.innocent.grounds.views;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A view of a web map by its own arithmetic, with nothing fetched: how large a point is at a latitude and a zoom,
 * each zoom twice as near; its address and what it is kept as; and a view read back from an address.
 */
class MapViewTest {

    @Test
    void aPointIsAsLargeAsTheMapsArithmeticSays() {
        assertEquals(0.1108, new MapView(42.0987, 127.4898, 20).metres(), 0.0001);
        assertEquals(2 * new MapView(42.0987, 127.4898, 20).metres(), new MapView(42.0987, 127.4898, 19).metres(),
                1e-12);
        assertEquals(156_543.03392 / 8, new MapView(0, 0, 3).metres(), 1e-6);
    }

    @Test
    void itsAddressIsReadBackAsTheSameView() {
        final MapView view = new MapView(42.0988538, 127.4896137, 20);
        assertEquals("https://www.google.com/maps/@42.0988538,127.4896137,20z/data=!3m1!1e3", view.address());
        assertEquals(view, new Addressed(view.address()).view().orElseThrow());
        assertEquals("view_42.098854_127.489614_20z.png", view.kept());
    }

    @Test
    void anAddressThatSaysNoZoomIsOfNoView() {
        assertTrue(new Addressed("https://www.google.com/maps/@42.09866,127.48983,100m/data=!3m1!1e3").view()
                .isEmpty());
        assertTrue(new Addressed("https://www.google.com/maps/place/somewhere").view().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> new MapView(42, 127, 30));
    }

    @Test
    void aFewLargeViewsCoverAnOblongLappingOverOneAnother() {
        final Covering covering = new Covering(42.0900, 127.4793, 42.1121, 127.5110, 18);
        final java.util.List<MapView> views = covering.views();
        assertEquals(6, views.size());
        final double metres = views.getFirst().metres();
        final double eastward = 111_320 * Math.cos(Math.toRadians(42.101));
        // every spot of the oblong is well within some view, clear of its very edges
        for (double north = 42.0900; north <= 42.1121; north += 0.0005) {
            for (double east = 127.4793; east <= 127.5110; east += 0.0005) {
                final double atNorth = north;
                final double atEast = east;
                assertTrue(views.stream().anyMatch(view -> Math.abs(atEast - view.east()) * eastward
                        <= 3_818 * metres * 0.46 && Math.abs(atNorth - view.north()) * 111_320
                        <= 2_062 * metres * 0.46), north + " " + east);
            }
        }
    }
}
