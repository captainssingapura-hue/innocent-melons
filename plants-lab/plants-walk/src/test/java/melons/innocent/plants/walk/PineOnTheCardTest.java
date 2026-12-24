package melons.innocent.plants.walk;

import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Shadows;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.plants.tree.Kind;
import melons.innocent.plants.tree.Stage;
import melons.innocent.plants.tree.Staging;
import melons.innocent.plants.tree.Tree;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A pine on the card with its needles, as grown and at each coarser stage. Each stage, seen from where it begins,
 * hides about as much of the sky as the pine as grown does from there, and is about the same green: so a wood of
 * them neither thins nor pales as it is gone from. The validation layer has nothing to say. The pictures are written
 * to {@code target/card/pine-*.png}, for the eye to judge it as a pine by.
 */
class PineOnTheCardTest {

    private static final int WIDE = 810;
    private static final int HIGH = 1080;
    private static final int SKY = 0xffc9dbe8;
    private static final int BEAM = 4096;

    private final Daylight day = new Daylight();
    private final Laid laid = new Laid();
    private final Tree pine = Kind.PINE.tree(1);

    @Test
    void eachStageHidesAsMuchAndIsAsGreenAsThePineAsGrownFromWhereItBegins() throws IOException {
        final Path folder = Path.of("target", "card");
        Files.createDirectories(folder);
        final Staging staging = new Staging(48, HIGH);
        final double high = pine.height();
        final Vec3 middle = new Vec3(0, high / 2, 0);
        final BufferedImage row = new BufferedImage(5 * 400, 500, BufferedImage.TYPE_INT_RGB);
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDE, HIGH);
             Shadows shadows = new Shadows(card, laid, BEAM); WoodDrawn fine = held(card, Stage.FINE)) {
            for (int number = 1; number <= 3; number++) {
                try (WoodDrawn one = planted(card, Kind.PINE.tree(number), Stage.FINE)) {
                    final Camera whole = new Orbit(middle, 25, 3, high * 1.45).camera(48, 10);
                    ImageIO.write(pictured(canvas, one, whole, shadows).image(), "png",
                            folder.resolve("pine-whole-" + number + ".png").toFile());
                }
            }
            for (final Object[] view : List.of(new Object[] {"among", new Vec3(150, high * 0.55, 100), 112.0, -4.0,
                    560.0},
                    new Object[] {"needles", new Vec3(300, high * 0.42, 100), 60.0, 12.0, 190.0},
                    new Object[] {"trunk", new Vec3(0, 160, 0), 20.0, 4.0, 330.0},
                    new Object[] {"from-its-foot", new Vec3(0, high * 0.45, 0), 200.0, -32.0, 760.0},
                    new Object[] {"above", new Vec3(0, high * 0.7, 0), 25.0, 45.0, 1500.0})) {
                final Camera camera = new Orbit((Vec3) view[1], (double) view[2], (double) view[3], (double) view[4])
                        .camera(48, 5);
                ImageIO.write(pictured(canvas, fine, camera, shadows).image(), "png",
                        folder.resolve("pine-" + view[0] + ".png").toFile());
            }
            for (final Stage stage : Stage.values()) {
                try (WoodDrawn held = held(card, stage)) {
                    final Camera near = new Orbit(middle, 25, 3, high * 1.6).camera(48, 10);
                    final Picture close = pictured(canvas, held, near, shadows);
                    row.createGraphics().drawImage(close.image().getSubimage(5, 40, 800, 1000), stage.ordinal() * 400,
                            0, 400, 500, null);
                    if (stage == Stage.FINE) {
                        continue;
                    }
                    for (final double tilt : new double[] {3, 35}) {
                        final Camera begins = new Orbit(middle, 25, tilt, begins(staging, stage)).camera(48, 10);
                        final Told as = new Told(pictured(canvas, held, begins, shadows));
                        final Told grown = new Told(pictured(canvas, fine, begins, shadows));
                        System.out.printf(Locale.ROOT, "PINE %s from %.0f m, %.0f degrees up: hides %d as grown %d "
                                + "(%.2f); %s as grown %s%n", stage, begins(staging, stage) / 100, tilt, as.hides,
                                grown.hides, (double) as.hides / grown.hides, as, grown);
                        assertTrue(as.hides > 0.75 * grown.hides && as.hides < 1.35 * grown.hides, "as much hidden");
                        assertTrue(as.green > as.red && as.green > as.blue, "green: " + as);
                        assertTrue(Math.abs(as.green - grown.green) < 22, "as green: " + as + " to " + grown);
                    }
                }
            }
            ImageIO.write(row, "png", folder.resolve("pine-stages-side-by-side.png").toFile());
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** How many points of a picture are not sky, and what colour those come to. */
    private static final class Told {
        private int hides;
        private double red;
        private double green;
        private double blue;

        Told(final Picture picture) {
            for (int y = 0; y < HIGH; y++) {
                for (int x = 0; x < WIDE; x++) {
                    final int argb = picture.at(x, y);
                    if (argb != SKY) {
                        hides++;
                        red += argb >> 16 & 0xff;
                        green += argb >> 8 & 0xff;
                        blue += argb & 0xff;
                    }
                }
            }
            red /= hides;
            green /= hides;
            blue /= hides;
        }

        @Override
        public String toString() {
            return String.format(Locale.ROOT, "(%.0f %.0f %.0f)", red, green, blue);
        }
    }

    private WoodDrawn held(final Card card, final Stage stage) {
        return planted(card, pine, stage);
    }

    private WoodDrawn planted(final Card card, final Tree tree, final Stage stage) {
        return new WoodDrawn(card, laid, List.of(new WoodDrawn.Grown(Kind.PINE, tree)),
                List.of(new WoodDrawn.Planted(0, new Mat4(), 1)), Optional.of(stage));
    }

    /** How far off {@code stage} begins. */
    private double begins(final Staging staging, final Stage stage) {
        double at = 100;
        while (staging.coarsest(at, 1).ordinal() < stage.ordinal()) {
            at *= 1.01;
        }
        return at;
    }

    private Picture pictured(final Canvas canvas, final WoodDrawn wood, final Camera camera, final Shadows shadows) {
        final Framed framed = new Framed(laid, camera, day.light());
        final Beam beam = new Beam(new Vec3(0, 0, 0), day.light().sunTowards(), 3600, 5000).settled(BEAM);
        final Consumer<Pass> all = pass -> wood.drawn(pass, camera);
        canvas.drawn(day.sky(), framed.filling((double) WIDE / HIGH, beam, BEAM), shadows.cast(framed, beam, all), all);
        return new Picture(canvas.width(), canvas.pixels());
    }
}
