package melons.innocent.houses.walk;

import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Developing;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.render.Shaded;
import com.example.fxsuite.vulkan.render.Shadowing;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Beam;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import com.example.fxsuite.vulkan.worked.Truly;
import melons.innocent.core.scene.Scene;
import melons.innocent.towers.core.Matrix;
import melons.innocent.towers.core.Tower;
import melons.innocent.towers.walk.Stand;
import melons.innocent.towers.walk.TowersPlace;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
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
 * The houses drawn, lit by a morning's sun with shadows as the card has them, brightness true: a picture of each kind
 * for whoever looks, the validation layer saying nothing; and what a frame of all of them takes, said and not held.
 */
@Tag("slow")
class HousesOnTheCardTest {

    private static final int WIDTH = 1_920;
    private static final int HEIGHT = 1_080;
    private static final double WARMED = 15;
    private static final int TIMED = 40;

    private final Variations houses = new Variations();
    private final Stand stand = new Stand(houses.house(), new Matrix(new Tower(), houses.stood()));
    private final Scene scene = stand.scene();

    /** What pictures are taken with. */
    private record Taking(Laid laid, Canvas canvas, Shaded shadows, Developing developing, Shadowing way, Place place) {

        /** One frame as {@code seen} has it, by a sun as high as is said and so far round, so many stops lighter. */
        void frame(final Camera seen, final double high, final double round, final double stops) {
            final Daylight day = new Truly().set(high, round, false);
            place.readied(seen);
            final Consumer<Pass> all = pass -> place.drawn(pass, seen);
            final Consumer<Pass> last = pass -> {
                place.drawn(pass, seen);
                place.seenThrough(pass, seen);
            };
            developing.told(canvas, new Asked.Brightness(true, true, stops, 0.02), day.light());
            shadows.drawn(canvas, day.sky(), new Framed(laid, seen, day.light()).brightened(true), way, new Beam(
                    new Vec3(seen.eye().x(), 0, seen.eye().z()), day.light().sunTowards(), 6_000, 6_000), all, last);
        }

        void pictured(final Camera seen, final double high, final double round, final String name) throws IOException {
            pictured(seen, high, round, 0, name);
        }

        void pictured(final Camera seen, final double high, final double round, final double stops, final String name)
                throws IOException {
            frame(seen, high, round, stops);
            ImageIO.write(new Picture(canvas.width(), canvas.pixels()).image(), "png", Path.of("target", "card", name
                    + ".png").toFile());
        }
    }

    private Matrix.Stood called(final String said) {
        return houses.stood().stream().filter(one -> one.said().equals(said)).findFirst().orElseThrow();
    }

    /** The middle of the house called so, {@code up} over the ground. */
    private Vec3 at(final String said, final double x, final double up, final double z) {
        final Matrix.Stood one = called(said);
        return new Vec3(one.across() + x, up, one.along() + z);
    }

    private Camera round(final Vec3 middle, final double yaw, final double pitch, final double far) {
        return new Orbit(middle, yaw, pitch, far).camera(48, 5);
    }

    @Test
    void theHousesAreDrawnWithEveryTileOfTheirRoofs() throws IOException {
        Files.createDirectories(Path.of("target", "card"));
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT)) {
            final Laid laid = new Laid().asking(card.rays());
            final long began = System.nanoTime();
            final Place around = new TowersPlace(card, laid, stand, () -> scene, Optional.empty());
            try (Roofed place = new Roofed(card, laid, around, new Roofs(stand, houses.house()).all(), () -> scene);
                 Shaded shadows = new Shaded(card, laid, 4_096); Developing developing = new Developing(card)) {
                System.out.println(String.format(Locale.ENGLISH, "HOUSES made in %.1f s; %s%n%s", (System.nanoTime()
                        - began) / 1e9, card.memory().said(), place.said()));
                final Taking take = new Taking(laid, canvas, shadows, developing, card.rays() ? Shadowing.RAYS
                        : Shadowing.PICTURE, place);
                pictures(take);
                for (final String said : List.of("RAYS", "PICTURE")) {
                    timed(new Taking(laid, canvas, shadows, developing, Shadowing.valueOf(said), place), said);
                }
                assertTrue(place.tiles() > 100_000);
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    private void pictures(final Taking take) throws IOException {
        final String usual = "the usual three bays";
        take.pictured(round(at(usual, 0, 200, 0), 215, 12, 1_500), 42, 60, "house-whole");
        take.pictured(round(at(usual, 60, 420, 150), 205, 38, 420), 42, 60, "house-roof-from-above");
        take.pictured(round(at(usual, 100, 300, 380), 200, 4, 230), 42, 60, "house-eaves");
        take.pictured(round(at(usual, 250, 470, 0), 235, 22, 260), 42, 60, "house-ridge");
        take.pictured(round(at(usual, -495, 250, 0), 82, 6, 900), 35, 300, "house-gable-end");
        take.pictured(new Camera(at(usual, 60, 165, -230), new Vec3(1, 0, 0), new Vec3(0, 1, 0), new Vec3(0, 0, 1),
                70, 5), 42, 30, 2, "house-inside-to-the-door");
        // the eye 1.6 m over the floor, looking up the length of the room
        take.pictured(round(at(usual, 60, 400, 0), 75, -32, 450), 42, 30, 3.5, "house-inside-looking-up");
        take.pictured(round(at("timber, walled and not roofed", 60, 400, 0), 75, -32, 450), 42, 60, 1,
                "timber-half-built-looking-up");
        take.pictured(round(at("two storeys of timber", 0, 330, 0), 215, 10, 1_700), 42, 60, "house-two-storeys");
        for (final String of : List.of("timber", "concrete")) {
            take.pictured(round(at(of + ", the frame alone", 0, 230, 0), 215, 12, 1_500), 42, 60, of + "-bare");
            take.pictured(round(at(of + ", walled and not roofed", 0, 230, 0), 215, 18, 1_500), 42, 60, of
                    + "-half-built");
            take.pictured(round(at(of + ", whole", 0, 230, 0), 215, 12, 1_500), 42, 60, of + "-whole");
        }
        take.pictured(round(new Vec3(1_000, 200, -2_400), 200, 24, 8_600), 42, 60, "houses-all");
        take.pictured(round(at("ochre render", 0, 200, 0), 195, 9, 4_200), 42, 60, "houses-walls");
    }

    private void timed(final Taking take, final String said) {
        final Camera seen = round(new Vec3(1_000, 200, -2_400), 200, 24, 8_600);
        for (int warm = 0; warm < WARMED; warm++) {
            take.frame(seen, 42, 60, 0);
        }
        final long began = System.nanoTime();
        for (int picture = 0; picture < TIMED; picture++) {
            take.frame(seen, 42, 60, 0);
        }
        System.out.println(String.format(Locale.ENGLISH, "HOUSES a frame of all of them at %d by %d, shadows by %s:"
                + " %.2f ms", WIDTH, HEIGHT, said, (System.nanoTime() - began) / 1e6 / TIMED));
    }
}
