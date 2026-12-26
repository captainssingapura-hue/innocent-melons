package melons.innocent.grounds.pictures;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Empty ground found within a perimeter on a made-up place: a picture a quarter of a metre a point, smooth west of a
 * line and speckled as trees are east of it, over land that is level north of another line and falls away south of
 * it. Within a circle that reaches over both lines, only the smooth and level quarter is found; and tiles are turned
 * into the outline that goes round them.
 */
class EmptiedTest {

    private static final int SIDE = 480;
    private static final Pin PIN = new Pin(240, 240, 0.25, 0.25);

    private Picture picture() {
        final int[] colour = new int[SIDE * SIDE];
        for (int down = 0; down < SIDE; down++) {
            for (int across = 0; across < SIDE; across++) {
                final boolean trees = PIN.east(across) > 10 && (across * 7 + down * 13) % 5 < 2;
                colour[down * SIDE + across] = trees ? 0xff202820 : 0xfff0f2f4;
            }
        }
        return new Picture(SIDE, SIDE, colour);
    }

    private double land(final double east, final double north) {
        return north > -10 ? 1_200 : 1_200 + (north + 10) * 0.8;
    }

    @Test
    void onlyWhatIsSmoothInThePictureAndLevelOnTheLandIsFound() {
        final Tiled found = new Emptied(Optional.of(new Emptied.Lying(picture(), PIN)), this::land).within(
                new Perimeter.Round(0, 0, 45));
        assertTrue(found.tiles().size() > 40, "tiles " + found.tiles().size());
        for (final List<Integer> tile : found.tiles()) {
            assertTrue((tile.get(0) + 0.5) * 2.5 < 11.5, "smooth: " + tile);
            assertTrue((tile.get(1) + 0.5) * 2.5 > -17.5, "level: " + tile);
            assertTrue(Math.hypot((tile.get(0) + 0.5) * 2.5, (tile.get(1) + 0.5) * 2.5) <= 45, "within: " + tile);
        }
        assertTrue(found.tiles().contains(List.of(-6, 4)));
        assertFalse(found.tiles().contains(List.of(10, 4)));
    }

    @Test
    void withNoPictureTheLandsHeightAloneIsAsked() {
        final Tiled found = new Emptied(Optional.empty(), this::land).within(new Perimeter.Oblong(0, 0, 30, 30));
        assertTrue(found.tiles().contains(List.of(8, 4)));
        assertFalse(found.tiles().contains(List.of(0, -12)));
    }

    @Test
    void whatAHollowHoldsIsLeftOutsideTheEdge() {
        final java.util.Set<List<Integer>> ring = new java.util.HashSet<>();
        for (int east = 0; east < 7; east++) {
            for (int north = 0; north < 5; north++) {
                if (!(east >= 2 && east <= 3 && north == 2)) {
                    ring.add(List.of(east, north));
                }
            }
        }
        final Tiled yard = new Tiled(2, ring);
        assertEquals(33, yard.tiles().size());
        // the hollow is two tiles from the south edge and from the north: two are given up to open it
        assertEquals(31, yard.opened().tiles().size());
        double twice = 0;
        final List<double[]> outline = yard.outline();
        for (int at = 0; at < outline.size(); at++) {
            final double[] here = outline.get(at);
            final double[] next = outline.get((at + 1) % outline.size());
            twice += here[0] * next[1] - next[0] * here[1];
        }
        assertEquals(31 * 4, Math.abs(twice) / 2, 1e-9);
    }

    @Test
    void tilesAreGoneRoundByTheirOuterEdge() {
        final Tiled ell = new Tiled(5, Set.of(List.of(0, 0), List.of(1, 0), List.of(0, 1), List.of(7, 7)));
        assertEquals(3, ell.largest().tiles().size());
        final List<double[]> outline = ell.outline();
        assertEquals(6, outline.size());
        double twice = 0;
        for (int at = 0; at < outline.size(); at++) {
            final double[] here = outline.get(at);
            final double[] next = outline.get((at + 1) % outline.size());
            twice += here[0] * next[1] - next[0] * here[1];
        }
        assertEquals(75, Math.abs(twice) / 2, 1e-9);
        assertEquals(75, ell.largest().squareMetres(), 1e-9);
    }
}
