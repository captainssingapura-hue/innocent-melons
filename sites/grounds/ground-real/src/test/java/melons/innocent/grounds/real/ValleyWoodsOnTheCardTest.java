package melons.innocent.grounds.real;

import com.example.fxsuite.vulkan.bake.Difference;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Picture;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The farmed valley with every tree of its woods beside the same with its woods baked: from a kilometre up, from a
 * hundred and fifty metres, and from its floor; how far apart the two are and how light each, by a high sun and a low;
 * and what each takes, in triangles, in the card's memory and in a frame's time; and what the baking itself takes, all
 * at once and a little to each frame. It takes a few minutes and says figures, so it is run only where it is asked for
 * with {@code -Dbench.measure=true}, and passed over where the elevation is not in the cache.
 */
class ValleyWoodsOnTheCardTest {

    private static final String BAKED_DIR = "baked.dir";
    private static final String TREES = "land.growth.trees";
    @TempDir
    private Path kept;
    private String before;

    @BeforeEach
    void onlyWhereAskedForAndItsBakesKeptApart() {
        Assumptions.assumeTrue(Boolean.getBoolean("bench.measure"), "run with -Dbench.measure=true");
        Assumptions.assumeTrue(new Elevation().has(34, 107), "the elevation cache has not the files");
        before = System.getProperty(BAKED_DIR);
        System.setProperty(BAKED_DIR, kept.toString());
    }

    @AfterEach
    void andAsTheyWereAfter() {
        System.clearProperty(TREES);
        if (before == null) {
            System.clearProperty(BAKED_DIR);
        } else {
            System.setProperty(BAKED_DIR, before);
        }
    }

    private Map<String, Camera> views(final ValleySeen valley) {
        final Map<String, Camera> all = new LinkedHashMap<>();
        all.put("from a kilometre up", valley.camera(3_500, 300, 1_000, 265, -22));
        all.put("from 150 m up", valley.camera(2_500, 300, 150, 265, -8));
        all.put("a hillside from the floor", valley.camera(-2_750, 400, 1.7, 180, 8));
        all.put("a level wood edge on", valley.camera(-600, 380, 1.7, 90, 2));
        return all;
    }

    @Test
    void theValleyBakedBesideTheValleyWithEveryTree() throws IOException {
        // as far as there are any: sheets have no furthest
        System.setProperty(TREES, "9000");
        try (ValleySeen valley = new ValleySeen(true); Canvas canvas = valley.card().canvas(1_920, 1_080)) {
            for (final int sun : List.of(60, 20)) {
                valley.sun(sun, 232);
                for (final Map.Entry<String, Camera> view : views(valley).entrySet()) {
                    valley.woods(ValleySeen.Woods.REAL);
                    final Picture real = valley.taken(canvas, view.getValue());
                    for (final ValleySeen.Woods how : List.of(ValleySeen.Woods.BAKED, ValleySeen.Woods.NEAR)) {
                        valley.woods(how);
                        final Difference beside = valley.difference(canvas, real, valley.taken(canvas, view
                                .getValue()));
                        kept(beside, "valley-" + view.getKey().replace(' ', '-') + "-sun-" + sun + "-" + how.name()
                                .toLowerCase(Locale.ROOT));
                        System.out.println("VALLEY " + view.getKey() + ", the sun " + sun + " degrees up, " + how + ": "
                                + beside.apart().said());
                    }
                }
            }
            assertEquals(List.of(), valley.card().heard(), "the validation layer has nothing to say");
        }
    }

    /**
     * What is seen where cells change: one view, nothing in it moving, in a window's own size, with trees out to as far
     * as they are and to two hundred metres further, so that the cells between change and nothing else does.
     */
    @Test
    void whereCellsChangeFromTheirSheetsToTheirTrees() throws IOException {
        try (ValleySeen valley = new ValleySeen(true); Canvas canvas = valley.card().canvas(3_840, 2_080)) {
            valley.woods(ValleySeen.Woods.NEAR);
            for (final Map.Entry<String, Camera> view : views(valley).entrySet()) {
                valley.near(1_700);
                final Picture trees = valley.taken(canvas, view.getValue());
                valley.near(1_500);
                final Picture sheets = valley.taken(canvas, view.getValue());
                final Difference beside = valley.difference(canvas, trees, sheets);
                final Difference.Apart apart = beside.apart();
                System.out.printf(Locale.ROOT, "VALLEY %s, cells between 1,500 m and 1,700 changing: %.1f%% of the"
                        + " picture, where the two are %.1f of 255 apart on the mean%n", view.getKey(), 100.0 * apart
                                .changed() / trees.width() / trees.height(), apart.mean() * apart.looked() / Math.max(1,
                                        apart.changed()));
                kept(beside, "valley-changing-" + view.getKey().replace(' ', '-'));
            }
            assertEquals(List.of(), valley.card().heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void whatEachTakes() {
        final Map<ValleySeen.Woods, double[]> frames = new EnumMap<>(ValleySeen.Woods.class);
        for (final ValleySeen.Woods how : ValleySeen.Woods.values()) {
            // made apart, so that what each has on the card is its own alone
            final long began = System.nanoTime();
            try (ValleySeen valley = new ValleySeen(true); Canvas small = valley.card().canvas(1_920, 1_080);
                 Canvas large = valley.card().canvas(3_840, 2_080)) {
                final double made = (System.nanoTime() - began) / 1e9;
                valley.woods(how);
                final long asked = System.nanoTime();
                valley.settled(views(valley).values().iterator().next());
                System.out.printf(Locale.ROOT, "VALLEY %s: made in %.1f s, and all of it ready for the first view in"
                        + " %.1f s more%n", how, made, (System.nanoTime() - asked) / 1e9);
                for (final Map.Entry<String, Camera> view : views(valley).entrySet()) {
                    final double[] took = {valley.timed(small, view.getValue()).mean(), valley.timed(large, view
                            .getValue()).mean()};
                    frames.putIfAbsent(how, took);
                    System.out.printf(Locale.ROOT, "VALLEY %s, %s: %.2f ms a frame at 1,920 by 1,080, %.2f at 3,840 by"
                            + " 2,080%s%n", how, view.getKey(), took[0], took[1], woods(valley));
                }
                System.out.println("VALLEY " + how + ": " + valley.card().memory().said());
                assertEquals(List.of(), valley.card().heard(), "the validation layer has nothing to say");
            }
        }
        assertTrue(frames.get(ValleySeen.Woods.BAKED)[1] > 0);
    }

    private void kept(final Difference beside, final String name) throws IOException {
        final Path to = Path.of("target", "card", name + ".png");
        Files.createDirectories(to.getParent());
        ImageIO.write(beside.row().image(), "png", to.toFile());
    }

    private String woods(final ValleySeen valley) {
        return valley.place().said().lines().filter(line -> line.startsWith("woods:")).findFirst().map(line -> "\n    "
                + line).orElse("");
    }

    /** As a walk is: a frame after another, none waited for; from nothing kept, and again with all of it kept. */
    @Test
    void whatIsBakedWhileFramesGoOnTakesALittleOfEach() {
        for (final String from : List.of("nothing kept", "all of it kept")) {
            try (ValleySeen valley = new ValleySeen(true); Canvas canvas = valley.card().canvas(1_920, 1_080)) {
                final Camera seen = views(valley).get("from 150 m up");
                valley.woods(ValleySeen.Woods.NEAR);
                final long began = System.nanoTime();
                valley.place().readied(seen);
                final double first = (System.nanoTime() - began) / 1e6;
                double longest = 0;
                double most = 0;
                double sum = 0;
                int frames = 0;
                while (!woods(valley).contains("498 sheets on the card") && frames < 60_000) {
                    final long at = System.nanoTime();
                    valley.frame(canvas, seen);
                    final double took = (System.nanoTime() - at) / 1e6;
                    longest = Math.max(longest, took);
                    sum += took;
                    frames++;
                    most = Math.max(most, frames > 1_000 ? took : 0);
                }
                System.out.printf(Locale.ROOT, "VALLEY frames drawn while its woods are baked, from %s: the first"
                        + " readying %.0f ms, then %d frames in %.1f s, %.1f ms on the mean, the longest %.1f ms (%.1f"
                        + " after the first thousand), the land coming too%s%n", from, first, frames, sum / 1e3, sum
                        / frames, longest, most, woods(valley));
                assertEquals(List.of(), valley.card().heard(), "the validation layer has nothing to say");
            }
        }
    }
}
