package melons.innocent.towers.walk;

import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.core.interaction.Action;
import melons.innocent.core.interaction.Handled;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.working.Working;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The matrix of towers drawn, and a flight among them kept out of their boxes. */
@Tag("slow")
class TowersOnTheCardTest {

    private static final int WIDTH = 1_600;
    private static final int HEIGHT = 900;

    private final Daylight day = new Daylight();
    private final Laid laid = new Laid();

    @Test
    void everyTowerOfTheMatrixIsDrawnFromItsFacesAlone() throws IOException {
        Files.createDirectories(Path.of("target", "card"));
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT);
             Place place = new TowersPlace(card, laid, new Stand())) {
            System.out.println(place.said());
            assertTrue(place.said().startsWith("17 towers of one skeleton, "), place.said());
            pictured(canvas, place, new Orbit(new Vec3(0, 3_000, 7_500), 200, 22, 34_000), "towers-all");
            pictured(canvas, place, new Orbit(new Vec3(0, 3_500, 0), 185, 10, 20_000), "towers-being-built");
            pictured(canvas, place, new Orbit(new Vec3(-3_750, 3_500, 7_500), 185, 10, 17_000), "towers-envelopes");
            pictured(canvas, place, new Orbit(new Vec3(-3_750, 3_500, 15_000), 185, 10, 17_000), "towers-abandoned");
            pictured(canvas, place, new Orbit(new Vec3(0, 3_000, 0), 215, 8, 6_000), "tower-half-built-close");
            pictured(canvas, place, new Orbit(new Vec3(0, 1_200, 6_000), 140, 6, 2_600), "tower-brick-corner");
            pictured(canvas, place, new Orbit(new Vec3(-3_750, 4_000, 22_500), 200, 10, 17_000), "towers-dressed");
            pictured(canvas, place, new Orbit(new Vec3(3_750, 4_000, 15_000), 215, 5, 5_000), "tower-abandoned-close");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void theMeshOfATowerIsMadeAgainWhenAPanelOfItIsCrushedAndOfNoOther() {
        final Stand stand = new Stand();
        final Scene[] scene = {stand.scene()};
        try (Card card = new Card(); TowersPlace place = new TowersPlace(card, laid, stand, () -> scene[0],
                java.util.Optional.empty())) {
            final long before = place.triangles();
            final Camera seen = new Orbit(new Vec3(0, 3_000, 7_500), 200, 22, 34_000).camera(48, 10);
            place.readied(seen);
            assertEquals(0, place.remade(), "nothing changed, nothing made again");
            scene[0] = new Working(new Handled().bindings()).worked(scene[0],
                    new melons.innocent.core.scene.Path("envelopes 1",
                    "pane back 0 3"),
                    Action.CRUSH);
            place.readied(seen);
            place.readied(seen);
            assertEquals(1, place.remade(), "the one tower, once");
            assertEquals(before - 12, place.triangles(), "one box fewer");
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    @Test
    void aFlightIsKeptOutOfATowersBoxesAndSlidesAlongThem() {
        final CoarseLook look = new Stand().look();
        final Vec3 before = new Vec3(0, 1_000, 7_500 - 1_700);
        final Vec3 into = look.allowed(before, new Vec3(30, 1_000, 7_500 - 1_500));
        assertEquals(30, into.x(), 1e-9, "it slides across the face");
        assertEquals(before.z(), into.z(), 1e-9, "and goes no nearer");
        final Vec3 over = new Vec3(0, 9_000, 7_500);
        assertEquals(over, look.allowed(new Vec3(0, 9_000, 7_400), over), "over the roof nothing bars it");
    }

    @Test
    void aFlightGoesThroughTheOpenStoreysOfATowerBeingBuiltAndIsStoppedByWhatStandsThere() {
        final CoarseLook look = new Stand().look();
        // the tower half built stands at the middle: closed in to its seventh floor, 27.9 m up, its frame to 51.3 m
        assertEquals(-1_550, flown(look, new Vec3(250, 1_000, -1_800), new Vec3(0, 0, 10), 400).z(), 0.01,
                "where it is closed in, it is stopped before the face");
        final Vec3 through = flown(look, new Vec3(250, 2_900, -1_800), new Vec3(0, 0, 10), 400);
        assertEquals(-540, through.z(), 0.01, "between two floors and two columns, it goes in as far as the core");
        assertEquals(2_200, flown(look, new Vec3(750, 2_900, -1_800), new Vec3(0, 0, 10), 400).z(), 0.01,
                "and beside the core, right through and out the far side");
        assertEquals(-1_540, flown(look, new Vec3(0, 2_900, -1_800), new Vec3(0, 0, 10), 400).z(), 0.01,
                "a column stops it");
        assertEquals(2_960, flown(look, through, new Vec3(0, 10, 0), 100).y(), 0.01, "and the floor over its head");
        assertEquals(2_790, flown(look, through, new Vec3(0, -10, 0), 100).y(), 0.01, "and the floor under its feet");
    }

    @Test
    void aFlightGoesInWhereAPanelIsGoneAndIsStoppedWhereOneIsWhole() {
        final Stand stand = new Stand();
        final CoarseLook look = stand.look();
        // the last of the abandoned row, 75 m across and 150 m along, blown in about floor 10 on the start's side
        final Vec3 before = new Vec3(7_500 + 250, 4_050, 15_000 - 1_800);
        assertEquals(15_000 - 540, flown(look, before, new Vec3(0, 0, 10), 400).z(), 0.01,
                "through where the panels are gone, in as far as the core");
        assertEquals(15_000 - 1_550, flown(look, new Vec3(7_500 + 250, 1_000, 15_000 - 1_800), new Vec3(0, 0, 10),
                400).z(), 0.01, "and stopped by a whole panel lower down");
        assertTrue(look.boxes() > 13 * 49 + 4_000, "a box a piece of a frame and of a panel: " + look.boxes());
    }

    /** Where a flight is after so many steps of {@code step} from {@code from}. */
    private Vec3 flown(final CoarseLook look, final Vec3 from, final Vec3 step, final int steps) {
        Vec3 now = from;
        for (int taken = 0; taken < steps; taken++) {
            now = look.allowed(now, now.plus(step));
        }
        return now;
    }

    private void pictured(final Canvas canvas, final Place place, final Orbit from, final String name)
            throws IOException {
        final Camera seen = from.camera(48, 10);
        canvas.drawn(day.sky(), new Framed(laid, seen, day.light()).filling((double) WIDTH / HEIGHT), pass -> {
            place.drawn(pass, seen);
            place.seenThrough(pass, seen);
        });
        ImageIO.write(new Picture(canvas.width(), canvas.pixels()).image(), "png",
                Path.of("target", "card", name + ".png").toFile());
    }
}
