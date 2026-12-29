package melons.innocent.grounds.real;

import com.example.fxsuite.vulkan.bench.Viewing;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Spent;
import com.example.fxsuite.vulkan.device.Standing;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.worked.Picture;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * What the valley's trees cost drawn one by one far out, in a game's window: how many are drawn, in how much, and where
 * a frame's time goes, with no shadows, with shadows by rays of the near trees and of all of them, and by the sun's own
 * picture. It says figures and holds nothing, so it is run only where asked for, with {@code -Dbench.measure=true};
 * how far out trees stand for rays is {@code -Dland.growth.shadows=}, and {@code -Dland.growth.trees=} is to be more
 * than the valley is wide.
 */
class FarTreesMeasuredOnTheCardTest {

    private static final double CELL = 25_000;
    private static final int TIMED = 40;
    private final double standing = Double.parseDouble(System.getProperty("land.growth.shadows", "300"));

    /** The trees of one cell: how many, and how high the highest stands. */
    private record Cell(int many, double top) {
    }

    @Test
    void whatTreesCostOneByOneFarOut() throws IOException {
        Assumptions.assumeTrue(Boolean.getBoolean("bench.measure") && System.getProperty("far.reaches") != null,
                "run with -Dbench.measure=true and -Dfar.reaches=");
        try (ValleySeen valley = new ValleySeen(true); Canvas canvas = valley.card().canvas(3_840, 2_080)) {
            final Map<List<Long>, Cell> cells = cells(valley);
            valley.sun(Double.parseDouble(System.getProperty("far.sun", "60")), 232);
            System.out.printf("FAR %d trees in %d cells%n", cells.values().stream().mapToInt(Cell::many).sum(), cells
                    .size());
            final Map<String, Camera> eyes = new LinkedHashMap<>();
            eyes.put("foot", valley.camera(3_500, 300, 1.7, 265, 3));
            eyes.put("150 m", valley.camera(2_500, 300, 150, 265, -8));
            eyes.put("600 m", valley.camera(3_500, 300, 600, 265, -12));
            for (final Map.Entry<String, Camera> eye : eyes.entrySet()) {
                for (final String said : System.getProperty("far.reaches").split(",")) {
                    final double reach = said.equals("all") ? Double.MAX_VALUE : Double.parseDouble(said);
                    valley.woods(said.equals("all") ? ValleySeen.Woods.REAL : ValleySeen.Woods.NEAR);
                    valley.near(said.equals("all") ? 4_000 : reach);
                    valley.settled(eye.getValue());
                    final int trees = cells.entrySet().stream().filter(cell -> away(cell.getKey(), cell.getValue(), eye
                            .getValue()) < 100 * reach).mapToInt(cell -> cell.getValue().many()).sum();
                    System.out.printf(Locale.ENGLISH, "FAR %s, trees to %s: %,d trees, %.0f MB%n", eye.getKey(), said,
                            trees, valley.card().memory().carded());
                    for (final String way : System.getProperty("far.ways", "none,rays,picture,wide").split(",")) {
                        measured(valley, canvas, eye.getValue(), way);
                        if (System.getProperty("far.stills") != null) {
                            final Path to = Path.of(System.getProperty("far.stills"), String.format("%s-%s-%s-%.0f.png",
                                    eye.getKey().replace(" ", ""), said, way, standing));
                            Files.createDirectories(to.getParent());
                            ImageIO.write(new Picture(canvas.width(), canvas.pixels()).image(), "png", to.toFile());
                        }
                    }
                }
            }
        }
    }

    private void measured(final ValleySeen valley, final Canvas canvas, final Camera seen, final String way) {
        valley.asked().shadowed(!way.equals("none"));
        valley.asked().shadowing(way.equals("rays") ? Shadowing.RAYS : Shadowing.PICTURE);
        final Viewing viewing = way.equals("wide") ? valley.wider(4_000) : valley.viewing();
        final Viewing.Took took = viewing.timed(valley.card(), canvas, valley.place(), seen);
        System.out.println("FAR    " + way + (way.equals("rays") ? " of trees within " + standing + " m" : "") + ": "
                + took.said());
        if (way.equals("wide")) {
            viewing.close();
        }
        if (way.equals("rays")) {
            gathered(valley, seen);
        }
    }

    /** The gathering for rays by itself: what the processor does, and what the card does, for each frame. */
    private void gathered(final ValleySeen valley, final Camera seen) {
        try (Standing stood = valley.card().standing()) {
            for (int warm = 0; warm < TIMED; warm++) {
                stood.stood(pass -> valley.place().drawn(pass, seen));
            }
            valley.card().spent();
            final long began = System.nanoTime();
            for (int time = 0; time < TIMED; time++) {
                stood.stood(pass -> valley.place().drawn(pass, seen));
            }
            final double all = (System.nanoTime() - began) / 1e6 / TIMED;
            final Spent spent = valley.card().spent();
            System.out.printf(Locale.ENGLISH, "FAR       gathering alone %.1f ms: %,d things stand; the processor %.1f,"
                    + " the card building its list %.1f%n", all, stood.count(), all - spent.done() / TIMED, spent
                            .done() / TIMED);
        }
    }

    private Map<List<Long>, Cell> cells(final ValleySeen valley) {
        final Map<List<Long>, Cell> cells = new HashMap<>();
        final var land = valley.land().relief();
        land.heights().orElseThrow().grown(land::high).stream().filter(one -> one.sort().tree()).forEach(tree -> cells
                .merge(List.of((long) Math.floor((tree.foot().across() + land.side() / 2) / CELL), (long) Math.floor((
                        tree.foot().along() + land.deep() / 2) / CELL)), new Cell(1, tree.foot().up()), (one, other) ->
                                new Cell(one.many() + other.many(), Math.max(one.top(), other.top()))));
        return cells;
    }

    private double away(final List<Long> at, final Cell cell, final Camera seen) {
        final double left = at.get(0) * CELL - 400_000;
        final double back = at.get(1) * CELL - 200_000;
        final double x = seen.eye().x() - Math.clamp(seen.eye().x(), left, left + CELL);
        final double z = seen.eye().z() - Math.clamp(seen.eye().z(), back, back + CELL);
        return Math.hypot(Math.hypot(x, z), Math.max(0, seen.eye().y() - cell.top()));
    }
}
