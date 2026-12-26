package melons.innocent.testkit.umbrella;

import com.example.fxsuite.texture.materials.Grounds;
import com.example.fxsuite.vulkan.bench.Asked;
import com.example.fxsuite.vulkan.bench.Dial;
import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.bench.Skies;
import com.example.fxsuite.vulkan.bench.play.Scripted;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.flight.Flying;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.core.motion.Motion;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Scene;
import melons.innocent.testkit.BaseMap;
import melons.innocent.testkit.Outline;
import melons.innocent.testkit.Site;
import melons.innocent.testkit.TestKit;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The bench on the card, with nothing said by the validation layer: each subject stood, turned, a crate put on it and
 * taken away, by the console alone. Its pictures are written to {@code target/card/umbrella-*.png}, for the eye.
 */
@Tag("slow")
class UmbrellaOnTheCardTest {

    private static final int WIDTH = 1_280;
    private static final int HEIGHT = 720;

    private final Daylight day = new Daylight();
    private final Laid laid = new Laid();

    @Test
    void everySubjectIsShownAndWorkedOnByTheConsole() throws IOException {
        Files.createDirectories(Path.of("target", "card"));
        final List<Subject> subjects = new Subjects().all();
        final InScene setting = new InScene(new Scene());
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        final BaseMap map = new BaseMap(Outline.CIRCLE, 60, Grounds.TURF);
        final TestKit kit = new TestKit("tried", map)
                .with((card, laying) -> new UmbrellaPlace(card, laying, subjects, new Stand(subjects.getFirst()),
                        setting, engines, map));
        final List<Spot> feet = List.of(new Spot(60, 0, 70), new Spot(-60, 0, 0), new Spot(-690, 270, 100),
                new Spot(-220, 2, -60));
        final List<Camera> seen = List.of(new Orbit(new Vec3(0, 60, 0), 30, 25, 420).camera(48, 10),
                new Orbit(new Vec3(0, 100, 0), 205, 40, 1_400).camera(48, 10),
                new Orbit(new Vec3(0, 300, 0), 40, 25, 2_900).camera(48, 10),
                new Orbit(new Vec3(0, 60, 0), 25, 30, 900).camera(48, 10));
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT);
             Place place = kit.placing().apply(card, laid)) {
            final List<Dial> dials = place.dials();
            assertEquals(subjects.stream().map(Subject::name).toList(), dials.get(0).steps());
            for (int which = 0; which < subjects.size(); which++) {
                dials.get(0).set(which);
                dials.get(1).set(30);
                dials.get(5).set(which == 1 ? 3 : 1);
                place.moving(new Motion(feet.get(which), new Spot(0, 0, 0), 0));
                pictured(canvas, place, seen.get(which), String.valueOf(which + 1));
                assertTrue(place.said().contains("it holds to all of them"), place.said());
                dials.get(6).chosen(0);
                pictured(canvas, place, seen.get(which), (which + 1) + "-with-a-crate");
                assertTrue(place.said().contains("crate 1"), place.said());
                dials.get(6).chosen(1);
                place.readied(seen.get(which));
                assertTrue(!place.said().contains("crate 1"), place.said());
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    /** Another subject chosen, the figure is before it and on its feet, and not wherever it was, which may be in it. */
    @Test
    void whenAnotherIsChosenTheFigureIsSetDownBeforeIt() {
        final List<Subject> subjects = new Subjects().all();
        final InScene setting = new InScene(new Scene());
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
        final Stand stand = new Stand(subjects.getFirst());
        final Roaming going = new AtWork(stand, setting, engines).told(new Flying((x, z) -> 0, "0,0,0,3",
                new KeptOut(setting), engines)).roaming(new Scripted(":3"), Optional.empty(), new Skies(new Asked(0)));
        try (Card card = new Card(); Place place = new UmbrellaPlace(card, laid, subjects, stand, setting, engines,
                new BaseMap())) {
            place.dials().getFirst().set(2);
            place.readied(new Orbit(new Vec3(0, 60, 0), 30, 25, 420).camera(48, 10));
            while (!going.over()) {
                going.stepped(1.0 / 120);
            }
            final Spot feet = going.motion().orElseThrow().at();
            assertEquals(0, feet.minus(stand.before()).length(), 1, "before it: " + feet);
            assertTrue(stand.subject().equals(subjects.get(2)) && engines.afoot(), engines.said());
            assertEquals(List.of(), card.heard());
        }
    }

    /**
     * Each site laid out round a thing, under all that stands there, and the map's own ground back when that is chosen.
     */
    @Test
    void theGroundIsWhateverSiteIsChosen() throws IOException {
        Files.createDirectories(Path.of("target", "card"));
        final List<Subject> subjects = new Subjects().all();
        final InScene setting = new InScene(new Scene());
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting)));
        final BaseMap map = new BaseMap(Outline.CIRCLE, 1_000, Grounds.TURF);
        final TestKit kit = new TestKit("tried", map).with((card, laying) -> new UmbrellaPlace(card, laying, subjects,
                new Stand(subjects.get(1)), setting, engines, map));
        try (Card card = new Card(); Canvas canvas = card.canvas(WIDTH, HEIGHT);
             Place place = kit.placing().apply(card, laid)) {
            final Dial ground = place.dials().getLast();
            assertEquals(Site.values().length + 1, ground.steps().size());
            for (final Site site : Site.values()) {
                ground.set(site.ordinal() + 1);
                pictured(canvas, place, new Orbit(new Vec3(0, 100, 0), 205, 25, 9_000).camera(48, 10),
                        "on-" + site.name().toLowerCase(java.util.Locale.ROOT));
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }

    private void pictured(final Canvas canvas, final Place place, final Camera seen, final String name)
            throws IOException {
        place.readied(seen);
        canvas.drawn(day.sky(), new Framed(laid, seen, day.light()).filling((double) WIDTH / HEIGHT),
                pass -> place.drawn(pass, seen));
        ImageIO.write(new Picture(canvas.width(), canvas.pixels()).image(), "png",
                Path.of("target", "card", "umbrella-" + name + ".png").toFile());
    }
}
