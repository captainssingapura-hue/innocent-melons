package melons.innocent.plants.walk;

import com.example.fxsuite.vulkan.bake.Allsides;
import com.example.fxsuite.vulkan.bake.Difference;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Skyways;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.plants.tree.Kind;
import melons.innocent.plants.tree.Stage;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A tree's impostor on the card beside the tree. Seen from very nearly one of the ways it was pictured from, an oak's
 * hides as much as the oak with every twig does, over any few pixels together to within {@value #EVENED} of 255, and a
 * pine's, seen through as well, to within {@value #SOLIDLY}; it is so however the tree itself stands turned; and from
 * as far between those ways as there is, to within twice that. The true pictures are drawn four times as large and
 * brought down. The sheets are made for the test and kept nowhere.
 */
@Tag("slow")
class ImpostorsOnTheCardTest {

    private static final int SIDE = 256;
    private static final int TIMES = 4;
    private static final double OFF = 40_000;
    private static final double EVENED = 6;
    private static final double SOLIDLY = 10;

    private final Daylight day = new Daylight();
    private final Laid laid = new Laid();
    private final Skyways ways = new Skyways(10, 2);

    @Test
    void seenFromAWayItWasPicturedFromItIsTheTree(@TempDir final Path folder) {
        System.setProperty("baked.dir", folder.toString());
        try (Card card = new Card(); Canvas canvas = card.canvas(SIDE, SIDE);
             Canvas large = card.canvas(TIMES * SIDE, TIMES * SIDE)) {
            for (final Kind kind : List.of(Kind.OAK, Kind.PINE)) {
                final List<WoodDrawn.Grown> grown = List.of(new WoodDrawn.Grown(kind, kind.tree(1)));
                final double within = kind.evergreen() ? SOLIDLY : EVENED;
                for (final double round : new double[] {0, 130}) {
                    final Mat4 stands = new Turned(new Vec3(0, 1, 0), round).matrix();
                    final List<WoodDrawn.Planted> planted = List.of(new WoodDrawn.Planted(0, stands, 1));
                    try (WoodDrawn tree = new WoodDrawn(card, laid, grown, planted, Optional.of(Stage.FINE));
                         Impostors impostors = new Impostors(card, laid, grown, new Pictures(new Allsides(ways, 1_024,
                                 0.06), 2, 2, 0.5))) {
                        impostors.replanted(planted);
                        impostors.cut(false);
                        for (final int[] way : new int[][] {{0, 4}, {2, 6}, {5, 7}}) {
                            final Vec3 one = ways.way(way[0], way[1]);
                            final double on = apart(canvas, large, tree, impostors, toward(stands, one));
                            assertTrue(on < within, kind + " from " + one + ": " + on);
                            final Vec3 between = one.plus(ways.way(way[0] + 1, way[1])).plus(ways.way(way[0] + 1,
                                    way[1] + 1)).unit();
                            final double off = apart(canvas, large, tree, impostors, toward(stands, between));
                            assertTrue(off < 2 * within, kind + " from between: " + off);
                            System.out.printf("IMPOSTOR %s turned %.0f: %.1f from a way it was pictured from, %.1f from"
                                    + " between three%n", kind, round, on, off);
                        }
                    }
                }
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        } finally {
            System.clearProperty("baked.dir");
        }
    }

    private Vec3 toward(final Mat4 stands, final Vec3 own) {
        final var turned = stands.clip(own);
        return new Vec3(turned.x(), turned.y(), turned.z());
    }

    /** How far apart the two are from {@code way}, evened over a few pixels, over where either is. */
    private double apart(final Canvas canvas, final Canvas large, final WoodDrawn tree, final Impostors impostors,
                         final Vec3 way) {
        final Vec3 ahead = way.times(-1);
        final Vec3 right = way.cross(new Vec3(0, 1, 0)).unit();
        final Camera camera = new Camera(new Vec3(0, 760, 0).plus(way.times(OFF)), right, right.cross(way), ahead, 3.4,
                10);
        final Picture real = down(pictured(large, camera, pass -> tree.drawn(pass, camera)));
        impostors.readied(camera);
        final Picture card = pictured(canvas, camera, pass -> {
            impostors.drawn(pass, camera);
            impostors.seenThrough(pass, camera);
        });
        return new Difference(real, card, real.at(0, 0)).apart().evened();
    }

    private Picture pictured(final Canvas canvas, final Camera camera, final Consumer<Pass> drawing) {
        canvas.drawn(day.sky(), new Framed(laid, camera, day.light()).filling(1), drawing);
        return new Picture(canvas.width(), canvas.pixels());
    }

    private Picture down(final Picture large) {
        final int[] small = new int[SIDE * SIDE];
        for (int at = 0; at < small.length; at++) {
            small[at] = 0xff000000;
            for (int part = 0; part < 3; part++) {
                int sum = 0;
                for (int one = 0; one < TIMES * TIMES; one++) {
                    sum += large.part(at % SIDE * TIMES + one % TIMES, at / SIDE * TIMES + one / TIMES, part);
                }
                small[at] |= Math.round(sum / (float) (TIMES * TIMES)) << 16 - 8 * part;
            }
        }
        return new Picture(SIDE, small);
    }
}
