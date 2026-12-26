package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Reached;
import com.example.fxsuite.vulkan.term.Reckoning;
import com.example.fxsuite.vulkan.term.Sample;
import com.example.fxsuite.vulkan.term.Stands;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Worn;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A tree among others, drawn by itself, reads the picture its cell wears at the very point of it that is over the spot
 * the tree's own point stands on: the picture's left is the cell's least across, and its top its furthest along. So
 * wherever the eye is; and a crown that leans out of the cell reads its nearest edge.
 */
class WoodShadeTest {

    private static final int SIZE = 4;
    private static final double SQUARE = WoodCell.SIZE / SIZE;
    private final Surface tree = new Surface(new Colour(1, 1, 1), List.of(), new Colour(0, 0, 0), 1);

    /** A picture each point of which sees a share of the sky, and has a horizon, that is its own. */
    private Layers picture() {
        final int[] sky = new int[SIZE * SIZE];
        final int[] horizon = new int[sky.length];
        for (int point = 0; point < sky.length; point++) {
            sky[point] = 10 * (point + 1) << 24;
            horizon[point] = 0x01010101 * (10 * (point + 1));
        }
        return new Layers(SIZE, List.of(sky, sky, horizon));
    }

    private Reached asked(final boolean sky) {
        return new WoodWorn().among(tree, sky).open().orElseThrow();
    }

    /** {@code from} the eye, of a tree of the cell whose corner is {@code corner} from it, the sun straight above. */
    private Sample at(final Vec3 from, final Vec3 corner) {
        return new Worn().given(new Stands().given(new Sample().with("from", from.x(), from.y(), from.z()).with(
                "frame.sunTowards", 0, -1, 0), corner), picture());
    }

    @Test
    void everyPointReadsThePictureStraightOverItWhereverTheEyeIs() {
        final Reckoning sky = new Reckoning(asked(true).sky().node().folded());
        for (final Vec3 corner : List.of(new Vec3(0, 0, 0), new Vec3(-712_345, -231_000, 98_765))) {
            for (int column = 0; column < SIZE; column++) {
                for (int row = 0; row < SIZE; row++) {
                    final Vec3 spot = new Vec3((column + 0.5) * SQUARE, 900, (row + 0.5) * SQUARE);
                    assertEquals(10 * ((SIZE - 1 - row) * SIZE + column + 1) / 255.0, sky.at(at(corner.plus(spot),
                            corner))[0], 1e-6, column + " across, " + row + " along");
                }
            }
        }
    }

    @Test
    void aCrownThatLeansOutOfItsCellReadsTheEdgeItLeansOver() {
        final Reckoning sky = new Reckoning(asked(true).sky().node().folded());
        final Vec3 none = new Vec3(0, 0, 0);
        assertEquals(10 * (SIZE * (SIZE - 1) + 1) / 255.0, sky.at(at(new Vec3(-400, 900, SQUARE / 2), none))[0], 1e-6);
        assertEquals(10 * SIZE / 255.0, sky.at(at(new Vec3(WoodCell.SIZE + 400, 900, WoodCell.SIZE - SQUARE / 2),
                none))[0], 1e-6);
    }

    @Test
    void withTheSunAloneAskedAllOfTheSkyIsSeenAndALowerSunReachesLess() {
        assertEquals(1, new Reckoning(asked(false).sky().node().folded()).at(at(new Vec3(SQUARE, 0, SQUARE), new Vec3(0,
                0, 0)))[0], 1e-9);
        final Reckoning sun = new Reckoning(asked(false).sun().node().folded());
        final Sample spot = at(new Vec3(SQUARE / 2, 900, SQUARE / 2), new Vec3(0, 0, 0));
        final double high = sun.at(spot)[0];
        final double low = sun.at(spot.with("frame.sunTowards", 0.8, -0.1, 0.59))[0];
        assertTrue(high > low && low > 0, high + ", " + low);
    }
}
