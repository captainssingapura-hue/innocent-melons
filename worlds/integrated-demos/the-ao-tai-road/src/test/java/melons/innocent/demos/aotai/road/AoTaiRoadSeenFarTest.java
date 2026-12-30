package melons.innocent.demos.aotai.road;

import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Dug;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Stack;
import melons.innocent.grounds.core.TileAt;
import melons.innocent.grounds.walk.Stacked;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Stretch;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Far off the ridge is drawn in large flat pieces and cut by its road's groundworks told coarsely, and none of the road
 * is under it. Passed over where the elevation files have not been fetched.
 */
@Tag("slow")
class AoTaiRoadSeenFarTest {

    /** How far what is dug may be off itself, and how large the blocks are, in tiles. */
    private static final double OFF = 25;
    private static final int TIMES = 8;
    /** How large the squares are that the road is found by, and how far over it the land is to be, to hide it. */
    private static final double SQUARE = 2_000;
    private static final double OVER = 0.5;

    private record Square(long across, long along) {
    }

    private Square square(final double across, final double along) {
        return new Square((long) Math.floor(across / SQUARE), (long) Math.floor(along / SQUARE));
    }

    /** The middle of every patch of the road's top that is under the sky, by where it is. */
    private Map<Square, List<Spot>> road(final List<Stretch> stretches) {
        final Map<Square, List<Spot>> road = new HashMap<>();
        for (final Stretch one : stretches) {
            if (!one.name().endsWith("tunnel")) {
                for (final Stretch.Laid laid : one.laid()) {
                    laid.body().faces().sheets().stream().flatMap(sheet -> sheet.patches().stream()).filter(
                            this::upward).map(patch -> patch.corners().stream().reduce(Spot::plus).orElseThrow().times(
                                    0.25).plus(laid.body().at())).forEach(spot -> road.computeIfAbsent(square(spot
                                            .across(), spot.along()), none -> new ArrayList<>()).add(spot));
                }
            }
        }
        return road;
    }

    private boolean upward(final Patch patch) {
        return patch.facings().stream().mapToDouble(Spot::up).average().orElseThrow() > 0.9;
    }

    /** What of the road is under a flat piece of the land with three such corners. */
    private List<Spot> under(final Map<Square, List<Spot>> road, final Spot one, final Spot two, final Spot three) {
        final double twice = (two.across() - one.across()) * (three.along() - one.along()) - (three.across() - one
                .across()) * (two.along() - one.along());
        final List<Spot> under = new ArrayList<>();
        if (Math.abs(twice) < 1) {
            return under;
        }
        final Square least = square(Math.min(one.across(), Math.min(two.across(), three.across())), Math.min(one
                .along(), Math.min(two.along(), three.along())));
        final Square most = square(Math.max(one.across(), Math.max(two.across(), three.across())), Math.max(one
                .along(), Math.max(two.along(), three.along())));
        for (long x = least.across(); x <= most.across(); x++) {
            for (long z = least.along(); z <= most.along(); z++) {
                for (final Spot spot : road.getOrDefault(new Square(x, z), List.of())) {
                    final double second = ((spot.across() - one.across()) * (three.along() - one.along()) - (three
                            .across() - one.across()) * (spot.along() - one.along())) / twice;
                    final double third = ((two.across() - one.across()) * (spot.along() - one.along()) - (spot.across()
                            - one.across()) * (two.along() - one.along())) / twice;
                    final double high = one.up() + second * (two.up() - one.up()) + third * (three.up() - one.up());
                    if (second >= 0 && third >= 0 && second + third <= 1 && high > spot.up() + OVER) {
                        under.add(spot);
                    }
                }
            }
        }
        return under;
    }

    @Test
    void noneOfTheRoadIsUnderTheLandWhereThatIsDrawnInItsLargestPieces() {
        final Path cache = Path.of(System.getProperty("elevation.cache", System.getProperty("user.home")
                + "/.innocent-melons/elevation/copernicus-glo30"));
        for (final String file : new String[] {"N33", "N34"}) {
            Assumptions.assumeTrue(Files.isRegularFile(cache.resolve("Copernicus_DSM_COG_10_" + file
                    + "_00_E107_00_DEM.tif")), "the elevation cache has not the files");
        }
        final Base base = new AoTaiRoadBase().base();
        final Relief natural = base.natural();
        final Map<Square, List<Spot>> road = road(base.laid().parallelStream().map(one -> one.on(natural)).toList());
        final List<Dug> dug = base.laid().parallelStream().flatMap(one -> one.dug(natural, OFF).stream()).toList();
        assertTrue(hidden(natural, road) > 0, "but for what is dug, some of it would be");
        assertEquals(0, hidden(natural.with(dug), road));
    }

    private int hidden(final Relief relief, final Map<Square, List<Spot>> road) {
        final Stacked land = new Stacked(relief);
        final Stack blocks = land.blocks(TIMES);
        return blocks.tiles().parallelStream().mapToInt(at -> hidden(land, blocks, at, road)).sum();
    }

    private int hidden(final Stacked land, final Stack blocks, final TileAt at, final Map<Square, List<Spot>> road) {
        int hidden = 0;
        for (final Sheet sheet : land.faces(at, TIMES).sheets()) {
            for (final Patch patch : sheet.patches()) {
                final List<Spot> corners = patch.corners().stream().map(blocks.corner(at)::plus).toList();
                hidden += under(road, corners.get(0), corners.get(1), corners.get(2)).size() + under(road, corners.get(
                        0), corners.get(2), corners.get(3)).size();
            }
        }
        return hidden;
    }
}
