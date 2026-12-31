package melons.innocent.grounds.real;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.TileAt;
import melons.innocent.grounds.walk.Stacked;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Mount Everest from the elevation files, with no window. It is passed over where the cache has not the files, since
 * they are fetched and never kept in the repository.
 */
class EverestTest {

    private RealLand everest() {
        final Elevation elevation = new Elevation();
        final Place place = new Place("everest");
        Assumptions.assumeTrue(elevation.has(place.southmost(), place.westmost()) && elevation.has(
                place.northmost(), place.eastmost()), "the elevation cache has not the files");
        return new Gathering(place).land(0);
    }

    @Test
    void theHighestPointIsTheSummitAtTheMiddleAsHighAsItIsKnownToBe() {
        final RealLand everest = everest();
        final double[] summit = everest.heights().summit();
        // the data's own height for it: a point every 30 m rounds the very top off a little
        assertTrue(everest.heights().most() > 8_700 && everest.heights().most() < 8_860, "highest: "
                + everest.heights().most());
        assertTrue(Math.hypot(summit[0], summit[2]) < 30_000, "within 300 m of where the summit is said to be: "
                + summit[0] / 100 + ", " + summit[2] / 100);
        assertEquals(4_000, everest.heights().base(), 1_000, "its lowest valleys are a little over 4 km up");
        assertEquals(Ground.SNOW, everest.heights().cover(summit[1], 0.9));
        assertEquals(Ground.ROCK, everest.heights().cover(summit[1], 0.3));
    }

    @Test
    void itIsStackedInTilesOfAKilometreWorkedOutOnlyWhereAsked() {
        final RealLand everest = everest();
        final long began = System.nanoTime();
        final Stacked land = everest.land();
        final InScene setting = new InScene(land.scene(), false);
        assertEquals(0, land.shaped());
        final double[] summit = everest.heights().summit();
        assertEquals(summit[1], new Underneath(setting, -100_000).under(summit[0], summit[2]), 1, "the summit");
        assertTrue(land.shaped() <= 8, "tiles worked out for it: " + land.shaped());
        final long columns = land.tiles().stream().filter(one -> one.layer() == -1).count();
        assertEquals(1_024, columns, "thirty-two kilometres each way");
        final int layers = land.tiles().stream().mapToInt(TileAt::layer).max().orElseThrow() + 2;
        System.out.printf("Everest: %d tiles in %d columns, %d high at most; the land and the summit's column in %.0f"
                + " ms; highest %.0f m, base %.0f m%n", land.tiles().size(), columns, layers,
                (System.nanoTime() - began) / 1e6, everest.heights().most(), everest.heights().base());
    }
}
