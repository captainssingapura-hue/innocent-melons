package melons.innocent.houses.walk;

import com.example.fxsuite.vulkan.bake.Bake;
import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import com.example.fxsuite.vulkan.worked.Truly;
import melons.innocent.core.scene.Scene;
import melons.innocent.houses.core.Tiled;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;
import melons.innocent.towers.walk.TowersPlace;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The houses' roofs drawn by a bake of their tiles beside the tiles themselves, a morning's sun on them and brightness
 * true. Seen straight on a sheet comes out as light as the tiles do, the shadows they cast on one another and all; seen
 * low it has not their lower ends, nor hides one side of a row of covers behind the other, which is said for several
 * distances and suns and not held. One bake serves both slopes of a roof and every roof laid the same, in any clay. And
 * what all of the houses take each way: triangles, the card's memory, a frame's time, and the baking itself, afresh and
 * found kept.
 */
@Tag("slow")
class RoofsBakedOnTheCardTest {

    private static final String USUAL = "the usual three bays";
    private static final String BAKED_DIR = "baked.dir";
    private static final int TIMED = 40;

    private final Variations houses = new Variations();
    private final Stand stand = new Stand(houses.house(), new Matrix(new Tower(), houses.stood()));
    private final Scene scene = stand.scene();
    private final List<Roofs.Roof> roofs = new Roofs(stand, houses.house()).all();
    @TempDir
    private Path kept;
    private String before;

    /** Bakes kept apart from the user's own, so that the first here are baked afresh. */
    @BeforeEach
    void bakesAreKeptApart() throws IOException {
        before = System.getProperty(BAKED_DIR);
        System.setProperty(BAKED_DIR, kept.toString());
        Files.createDirectories(Path.of("target", "card"));
    }

    @AfterEach
    void andAsTheyWereAfter() {
        if (before == null) {
            System.clearProperty(BAKED_DIR);
        } else {
            System.setProperty(BAKED_DIR, before);
        }
    }

    /** What pictures are taken with. */
    private record Taking(Laid laid, Canvas canvas, Shaded shadows, Developing developing, Roofed place, double high,
                          double round) {

        /** By a morning's sun, on the front of the houses and from their one side. */
        private Taking(final Laid laid, final Canvas canvas, final Shaded shadows, final Developing developing,
                       final Roofed place) {
            this(laid, canvas, shadows, developing, place, 42, 60);
        }

        private Picture taken(final Camera seen, final Shown how) {
            place.shown(how);
            frame(seen);
            return new Picture(canvas.width(), canvas.pixels());
        }

        private void frame(final Camera seen) {
            final Daylight day = new Truly().set(high, round, false);
            place.readied(seen);
            final Consumer<Pass> casting = pass -> place.drawn(pass, seen);
            final Consumer<Pass> all = pass -> {
                place.drawn(pass, seen);
                place.seenThrough(pass, seen);
            };
            developing.told(canvas, new Asked.Brightness(true, true, 0, 0.02), day.light());
            final Framed framed = new Framed(laid, seen, day.light()).brightened(true);
            final Beam beam = new Beam(new Vec3(seen.eye().x(), 0, seen.eye().z()), day.light().sunTowards(), 6_000,
                    6_000);
            shadows.drawn(canvas, day.sky(), framed, laid.rays() ? Shadowing.RAYS : Shadowing.PICTURE, beam, casting,
                    all);
        }
    }

    private Matrix.Stood called(final String said) {
        return houses.stood().stream().filter(one -> one.said().equals(said)).findFirst().orElseThrow();
    }

    private Tiled tiles(final String said) {
        final String name = stand.name(called(said));
        return roofs.stream().filter(roof -> roof.house().equals(name)).findFirst().orElseThrow().tiles();
    }

    /** A slope's field, where its house stands: its middle, the way it faces, and its corners one after another. */
    private record Field(Vec3 middle, Vec3 out, List<Vec3> corners) {
    }

    /** The field of the front slope, or the back's, of the house called so. */
    private Field field(final String said, final boolean front) {
        final Tiled tiles = tiles(said);
        final Vec3 at = new Vec3(called(said).across(), 0, called(said).along());
        final Mesh sheets = new Slope(tiles).sheets(tiles, new Bake(1, 1, List.of(), List.of(), 0.5));
        final int first = front ? 0 : 4;
        final List<Vec3> corners = List.of(first, first + 1, first + 3, first + 2).stream().map(point -> sheets.points()
                .get(point).plus(at)).toList();
        return new Field(corners.get(0).plus(corners.get(2)).times(0.5), sheets.facings().get(first), corners);
    }

    /** Straight on to it, so many centimetres off. */
    private Camera straight(final Field of, final double far) {
        final Vec3 ahead = of.out().times(-1);
        final Vec3 right = new Vec3(0, 1, 0).cross(ahead).unit();
        return new Camera(of.middle().plus(of.out().times(far)), right, ahead.cross(right), ahead, 48, 5);
    }

    /** From before its eave and somewhat aside, ten degrees over the level: as from a house over the way. */
    private Camera low(final Field of, final double far) {
        return new Orbit(of.middle(), of.out().z() > 0 ? 205 : 25, 10, far).camera(48, 5);
    }

    @Test
    void bothSlopesOfARoofAndEveryRoofLaidTheSameAreOneBakeWhateverTheirClay() {
        final Slope usual = new Slope(tiles(USUAL));
        assertEquals(usual, new Slope(tiles("red tiles")), "in another clay");
        assertEquals(usual, new Slope(tiles("two storeys of timber")), "higher up");
        assertEquals(usual, new Slope(tiles("concrete, whole")), "on another frame");
        assertNotEquals(usual, new Slope(tiles("22 degrees")), "but laid otherwise, another");
        assertEquals(usual.order(64), new Slope(tiles("red tiles")).order(64));
        final Mesh sheets = usual.sheets(tiles(USUAL), new Bake(1, 1, List.of(), List.of(), 0.5));
        assertEquals(sheets.ons().subList(0, 4), sheets.ons().subList(4, 8), "each slope wears all of it, the"
                + " same way");
        assertEquals(5, roofs.stream().map(roof -> new Slope(roof.tiles())).distinct().count(), "of " + roofs.size());
    }

    @Test
    void aSlopeWearingItsBakeBesideItsTilesFromSeveralDistances() throws IOException {
        try (Card card = new Card(); Canvas small = card.canvas(1_920, 1_080); Canvas large = card.canvas(3_840,
                2_080)) {
            final Laid laid = new Laid().asking(card.rays());
            try (Roofed place = place(card, laid, Shown.NEAR); Shaded shadows = new Shaded(card, laid, 4_096);
                 Developing developing = new Developing(card)) {
                for (final Canvas on : List.of(small, large)) {
                    final Taking take = new Taking(laid, on, shadows, developing, place);
                    for (final int far : List.of(5, 15, 40, 50, 80, 120)) {
                        compared(take, straight(field(USUAL, true), 100 * far), field(USUAL, true), far + "m-straight");
                        compared(take, low(field(USUAL, true), 100 * far), field(USUAL, true), far + "m-low");
                    }
                }
                for (final double[] sun : List.of(new double[] {42, 60}, new double[] {60, 120}, new double[] {42, 0},
                        new double[] {15, 75}, new double[] {30, 200})) {
                    for (final boolean front : List.of(true, false)) {
                        compared(new Taking(laid, large, shadows, developing, place, sun[0], sun[1]), low(field(USUAL,
                                front), 5_000), field(USUAL, front), "50m-low-" + (front ? "front" : "back") + "-sun-"
                                        + (int) sun[0] + "-" + (int) sun[1]);
                    }
                }
                final Taking take = new Taking(laid, small, shadows, developing, place);
                compared(take, low(field(USUAL, false), 1_500), field(USUAL, false), "back-15m-low");
                compared(take, low(field("red tiles", true), 1_500), field("red tiles", true), "red-15m-low");
                final Field dark = field("dark tiles, white walls", true);
                compared(take, low(dark, 1_500), dark, "dark-15m-low");
                for (final String said : List.of(USUAL, "red tiles", "dark tiles, white walls", "38 degrees")) {
                    for (final boolean front : List.of(true, false)) {
                        final Camera seen = straight(field(said, front), 1_500);
                        final Apart held = new Apart(take.taken(seen, Shown.BAKED), take.taken(seen, Shown.REAL), seen,
                                field(said, front));
                        System.out.println("ROOFS " + said + (front ? ", its front" : ", its back")
                                + ", 15 m straight on: " + held.said());
                        assertTrue(!card.rays() || Math.abs(held.brighter()) < 5 && held.evened() < 8, said + ": "
                                + held.said());
                    }
                }
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    private Roofed place(final Card card, final Laid laid, final Shown first) {
        return new Roofed(card, laid, new TowersPlace(card, laid, stand, () -> scene, Optional.empty()), roofs,
                () -> scene, first);
    }

    private void compared(final Taking take, final Camera seen, final Field of, final String name) throws IOException {
        final Picture real = take.taken(seen, Shown.REAL);
        final Picture baked = take.taken(seen, Shown.BAKED);
        System.out.println("ROOFS " + take.canvas().height() + " high, " + name + ": " + new Apart(baked, real, seen,
                of).said());
        beside(real, baked, "roof-" + take.canvas().height() + "-" + name);
    }

    /**
     * How far apart two pictures are where a field is seen in both: at a pixel, and evened over eight pixels each way,
     * which leaves out how finely each is drawn; and how much brighter the first is, and how bright the second.
     */
    private record Apart(int looked, int most, double mean, double evened, double brighter, double bright) {

        private Apart(final Picture baked, final Picture real, final Camera seen, final Field of) {
            this(new Looking(baked, real, seen, of).told());
        }

        private Apart(final double[] told) {
            this((int) told[0], (int) told[1], told[2] / told[0], told[3] / told[0], told[4] / told[0], told[5]
                    / told[0]);
        }

        private String said() {
            return String.format(Locale.ROOT, "%d pixels, %d of 255 apart at the most, %.1f on the mean, %.1f evened"
                    + " over 8 by 8; the tiles %.1f bright and the bake %+.1f", looked, most, mean, evened, bright,
                    brighter);
        }
    }

    private record Looking(Picture baked, Picture real, Camera seen, Field of) {

        private static final int BLOCK = 8;

        private double[] told() {
            final Mat4 to = seen.seen((double) real.width() / real.height());
            final double[][] corners = of.corners().stream().map(corner -> to.clip(seen.from(corner)).shown()).map(
                    shown -> new double[] {(shown.x() + 1) / 2 * real.width(), (shown.y() + 1) / 2 * real.height()})
                    .toArray(double[][]::new);
            final double[] all = new double[6];
            for (int down = 0; down + BLOCK <= real.height(); down += BLOCK) {
                for (int across = 0; across + BLOCK <= real.width(); across += BLOCK) {
                    if (within(corners, across, down) && within(corners, across + BLOCK, down) && within(corners,
                            across, down + BLOCK) && within(corners, across + BLOCK, down + BLOCK)) {
                        block(all, across, down);
                    }
                }
            }
            return all;
        }

        private void block(final double[] all, final int across, final int down) {
            final double[] less = new double[3];
            for (int y = down; y < down + BLOCK; y++) {
                for (int x = across; x < across + BLOCK; x++) {
                    int most = 0;
                    for (int part = 0; part < 3; part++) {
                        final int apart = baked.part(x, y, part) - real.part(x, y, part);
                        less[part] += apart;
                        most = Math.max(most, Math.abs(apart));
                        all[4] += apart / 3.0;
                        all[5] += real.part(x, y, part) / 3.0;
                    }
                    all[0]++;
                    all[1] = Math.max(all[1], most);
                    all[2] += most;
                }
            }
            all[3] += Math.max(Math.abs(less[0]), Math.max(Math.abs(less[1]), Math.abs(less[2])));
        }

        private boolean within(final double[][] corners, final double x, final double y) {
            int left = 0;
            int right = 0;
            for (int side = 0; side < corners.length; side++) {
                final double[] a = corners[side];
                final double[] b = corners[(side + 1) % corners.length];
                final double turn = (b[0] - a[0]) * (y - a[1]) - (b[1] - a[1]) * (x - a[0]);
                left += turn > 0 ? 1 : 0;
                right += turn < 0 ? 1 : 0;
            }
            return left == 0 || right == 0;
        }
    }

    @Test
    void whatAllOfTheHousesTakeWithTheirRoofsTheirTilesAndBaked() throws IOException {
        final Camera village = new Orbit(new Vec3(1_000, 200, -2_400), 200, 24, 8_600).camera(48, 5);
        for (final Shown how : List.of(Shown.REAL, Shown.BAKED, Shown.BAKED, Shown.NEAR)) {
            try (Card card = new Card(); Canvas small = card.canvas(1_920, 1_080); Canvas large = card.canvas(3_840,
                    2_080)) {
                final Laid laid = new Laid().asking(card.rays());
                final double held = card.memory().carded();
                try (Roofed place = place(card, laid, how); Shaded shadows = new Shaded(card, laid, 1_024);
                     Developing developing = new Developing(card)) {
                    final Taking take = new Taking(laid, small, shadows, developing, place);
                    ImageIO.write(take.taken(village, how).image(), "png", Path.of("target", "card", "houses-all-"
                            + how.name().toLowerCase(Locale.ROOT) + ".png").toFile());
                    System.out.printf("ROOFS all of them, %s: %s%nROOFS %.0f MB of the card's own; a frame %.2f ms at"
                            + " 1,920 by 1,080, %.2f ms at 3,840 by 2,080%n", how, place.said().replace("\n",
                                    "\nROOFS "), card.memory().carded() - held, timed(take, village), timed(new Taking(
                                            laid, large, shadows, developing, place), village));
                    if (how == Shown.BAKED) {
                        assertEquals(5, place.bakes(), "one to each roof laid otherwise than the rest");
                        assertEquals(roofs.size(), place.baked());
                        assertTrue(place.triangles() < 500_000, "a tenth of what the tiles are: " + place.triangles());
                    } else if (how == Shown.REAL) {
                        assertEquals(0, place.bakes(), "and none taken where none is worn");
                    } else {
                        near(place, village);
                    }
                }
                assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
            }
        }
    }

    /** Roofs nearer than is said are their tiles and the rest are baked; one baked stays so till a tenth nearer. */
    private void near(final Roofed place, final Camera village) {
        place.shown(Shown.NEAR);
        place.near(1);
        place.readied(village);
        assertEquals(roofs.size(), place.baked(), "none is within a metre");
        place.near(300);
        place.readied(village);
        assertEquals(0, place.baked(), "all are within three hundred");
        final Field field = field(USUAL, true);
        place.near(50);
        place.readied(low(field, 4_000));
        final int some = place.baked();
        assertTrue(some > 0 && some < roofs.size(), "forty metres off one, some are nearer than fifty: " + some);
        place.readied(low(field, 4_000));
        assertEquals(some, place.baked());
    }

    private double timed(final Taking take, final Camera seen) {
        for (int warm = 0; warm < 15; warm++) {
            take.frame(seen);
        }
        final long began = System.nanoTime();
        for (int picture = 0; picture < TIMED; picture++) {
            take.frame(seen);
        }
        return (System.nanoTime() - began) / 1e6 / TIMED;
    }

    /** The middles of two pictures side by side, the first on the left. */
    private void beside(final Picture one, final Picture other, final String name) throws IOException {
        final int wide = Math.min(1_000, one.width());
        final int high = Math.min(900, one.height());
        final BufferedImage both = new BufferedImage(2 * wide + 6, high, BufferedImage.TYPE_INT_RGB);
        final Graphics2D pen = both.createGraphics();
        final int left = (one.width() - wide) / 2;
        final int top = (one.height() - high) / 2;
        pen.drawImage(one.image().getSubimage(left, top, wide, high), 0, 0, null);
        pen.drawImage(other.image().getSubimage(left, top, wide, high), wide + 6, 0, null);
        pen.dispose();
        ImageIO.write(both, "png", Path.of("target", "card", name + ".png").toFile());
    }
}
