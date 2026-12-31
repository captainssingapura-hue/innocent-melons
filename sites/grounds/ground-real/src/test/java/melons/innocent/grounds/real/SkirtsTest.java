package melons.innocent.grounds.real;

import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Stack;
import melons.innocent.grounds.core.TileAt;
import melons.innocent.grounds.walk.Stacked;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Two neighbouring blocks of the land at its finest, where the surface crosses from one layer of tiles into the next
 * along their shared edge: their surfaces meet point for point there, and no skirt or side face of either stands
 * over the land, where it would cast a shadow on it. Passed over where the elevation is not in the cache.
 */
class SkirtsTest {

    private record Placed(List<Spot> corners, boolean upright) {
    }

    private List<Placed> block(final Stacked land, final Relief finer, final double across, final double along) {
        final Stack stack = new Stack(finer);
        final double size = finer.tile();
        final List<TileAt> layers = stack.near((int) Math.round((across + finer.side() / 2) / size), (int) Math.round(
                (along + finer.deep() / 2) / size), size);
        final List<Placed> all = new ArrayList<>();
        System.out.println("block at " + across / 100 + ", " + along / 100 + " m: " + layers.size() + " layers");
        for (final TileAt at : layers) {
            final Spot corner = stack.corner(at);
            int patches = 0;
            for (final Sheet sheet : land.faces(at, finer).sheets()) {
                for (final Patch patch : sheet.patches()) {
                    final List<Spot> corners = patch.corners().stream().map(one -> one.plus(corner)).toList();
                    final double low = corners.stream().mapToDouble(Spot::up).min().orElseThrow();
                    final double top = corners.stream().mapToDouble(Spot::up).max().orElseThrow();
                    final double wide = Math.max(corners.stream().mapToDouble(Spot::across).max().orElseThrow()
                            - corners.stream().mapToDouble(Spot::across).min().orElseThrow(), 1e-9);
                    final double deep = Math.max(corners.stream().mapToDouble(Spot::along).max().orElseThrow()
                            - corners.stream().mapToDouble(Spot::along).min().orElseThrow(), 1e-9);
                    all.add(new Placed(corners, Math.min(wide, deep) < 1 && top - low > 1));
                    patches++;
                }
            }
            System.out.println("  layer " + at + " corner up " + corner.up() / 100 + " m: " + patches + " patches");
        }
        return all;
    }

    @Test
    void neighboursMeetPointForPointAndNoSkirtStandsOverTheLand() {
        assumeTrue(Files.isDirectory(Path.of(System.getProperty("elevation.cache", Path.of(System.getProperty(
                "user.home"), ".innocent-melons", "elevation", "copernicus-glo30").toString()))), "no elevation");
        final RealLand real = new Gathering(new Place("aotai")).land(5);
        final Relief relief = real.relief();
        final Relief finer = relief.finer(relief.fine());
        final Stacked land = real.land();
        final double line = -525_000;
        final double size = finer.tile();
        final double south = Math.floor(-206_000 / size) * size;
        System.out.println("finest tile " + size + " cm, points " + finer.apart() + " cm apart, fine " + relief.fine());
        final List<Placed> west = block(land, finer, line - size, south);
        final List<Placed> east = block(land, finer, line, south);
        for (final List<Placed> side : List.of(west, east)) {
            final long upright = side.stream().filter(Placed::upright).count();
            double over = 0;
            int high = 0;
            for (final Placed one : side) {
                if (one.upright()) {
                    for (final Spot corner : one.corners()) {
                        final double land0 = relief.high(corner.across(), corner.along());
                        over = Math.max(over, corner.up() - land0);
                        high += corner.up() - land0 > 0.5 ? 1 : 0;
                    }
                }
            }
            System.out.println(String.format(Locale.ROOT, "%d patches, %d upright; an upright corner is over the land"
                    + " by %.2f cm at most, %d corners by more than 0.5 cm", side.size(), upright, over, high));
            assertTrue(upright > 0, "there are skirts to look at");
            assertEquals(0, high, "no skirt stands over the land: " + over);
        }
        double worst = 0;
        double surface = 0;
        int compared = 0;
        for (final Placed one : west) {
            for (final Spot corner : one.corners()) {
                if (!one.upright() && Math.abs(corner.across() - line) < 0.01) {
                    surface = Math.max(surface, Math.abs(corner.up() - relief.high(corner.across(), corner.along())));
                    for (final Placed other : east) {
                        for (final Spot there : other.corners()) {
                            if (!other.upright() && Math.abs(there.across() - line) < 0.01 && Math.abs(there.along()
                                    - corner.along()) < 0.01) {
                                worst = Math.max(worst, Math.abs(there.up() - corner.up()));
                                compared++;
                            }
                        }
                    }
                }
            }
        }
        System.out.println(String.format(Locale.ROOT, "along the shared edge: %d pairs of surface corners, apart by"
                + " %.4f cm at most; off the land's own height by %.4f cm at most", compared, worst, surface));
        assertTrue(compared > 30, "the edge is shared: " + compared);
        assertEquals(0, worst, 1e-6);
    }
}
