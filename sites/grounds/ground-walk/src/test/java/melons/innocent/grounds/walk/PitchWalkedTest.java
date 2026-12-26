package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bench.Place;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.device.Canvas;
import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import com.example.fxsuite.vulkan.render.Framed;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.Orbit;
import com.example.fxsuite.vulkan.worked.Daylight;
import com.example.fxsuite.vulkan.worked.Picture;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.core.PitchSize;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pitches gone about on foot with no window, and drawn. The pitch of the game's own size has its near goal line 19 m
 * ahead of the start; the cut one stands 67 m to the left, its top 2 m up.
 */
class PitchWalkedTest {

    private final Laid laid = new Laid(new PitchSize(10_500, 6_800, 400));

    private record Ahead(int steps) implements Source {

        @Override
        public Step step(final long step, final int left) {
            return new Step(Set.of("W", "SHIFT"), List.of(), 0, 0, false, 0, 0, false);
        }

        @Override
        public boolean over(final long taken) {
            return taken >= steps;
        }

        @Override
        public long length() {
            return steps;
        }

        @Override
        public boolean ends() {
            return true;
        }
    }

    /** Where a figure set down at {@code start} ends, having walked ahead for {@code seconds}. */
    private Vec3 walked(final Vec3 start, final double seconds, final boolean dog) {
        return walked(laid.scene(), start, seconds, dog);
    }

    /** The same in {@code scene}, with no level ground taken for granted: only what the scene has is stood on. */
    private Vec3 walked(final Scene scene, final Vec3 start, final double seconds, final boolean dog) {
        final InScene setting = new InScene(scene, false);
        final Engines engines = new Engines(setting, List.of(dog ? new FourWalk(setting) : new SurfaceWalk(setting)));
        engines.sent(start, 0);
        final Flown flown = new Flown(new Ahead((int) (120 * seconds)), Optional.empty(), Optional.empty(),
                new Underneath(setting, -100_000), new Bot(), new Aloft(start, 0, 3), new KeptOut(setting), engines);
        while (!flown.over()) {
            flown.stepped(1.0 / 120);
        }
        return flown.shown(1).feet();
    }

    @Test
    void ontoTheSunkPitchFromTheGroundThereIsNoStepAndItsLinesStopNobody() {
        for (final boolean dog : new boolean[] {false, true}) {
            final Vec3 ended = walked(new Vec3(1_500, 2, 1_200), 12, dog);
            assertEquals(0, ended.y(), 0.6, "level with the ground all the way");
            assertTrue(ended.z() > 2_500, "over its margin, its goal line and into its penalty area: " + ended);
        }
    }

    @Test
    void aGoalPostIsInTheWayOfWhoeverWalksAtItAndBetweenThePostsTheyGoStraightIn() {
        final Vec3 round = walked(new Vec3(372, 2, 1_500), 8, false);
        assertTrue(Math.abs(round.x() - 372) > 20, "it goes round the post on the goal line, 19 m ahead: " + round);
        final Vec3 between = walked(new Vec3(150, 2, 1_500), 8, false);
        assertEquals(150, between.x(), 0.01, "between the posts nothing turns it aside");
        assertTrue(between.z() > 1_900 + 100, "and it goes in: " + between);
    }

    @Test
    void offTheEdgeOfThePitchThatStandsOnTheGroundItFallsToTheGround() {
        final Vec3 partway = walked(new Vec3(-6_700, 202, 4_000), 3, false);
        assertEquals(200, partway.y(), 0.6, "on its grass, 2 m up");
        final Vec3 ended = walked(new Vec3(-6_700, 202, 4_000), 16, false);
        assertTrue(ended.z() > 4_000 + 2_200, "past its far edge: " + ended);
        assertEquals(0, ended.y(), 1, "and down on the ground");
    }

    @Test
    void inTheGardenAFigureOnTwoLegsAndOneOnFourFollowItsGroundUpItsHillAndDownIntoItsPondsBasin() {
        final Laid.Stood garden = laid.stood().get(2);
        final melons.innocent.grounds.core.Surface top = laid.pieces(garden).all().getFirst().top().getFirst();
        for (final boolean dog : new boolean[] {false, true}) {
            // a body a metre long says where it is by one spot of it, which on a slope is not over its middle
            final double near = dog ? 60 : 6;
            // from the level ground at its side, ahead over the shoulder that comes down beside the water
            final double base = garden.at().up();
            final Vec3 start = new Vec3(garden.at().across() - 1_300, base + 2, garden.at().along() + 300);
            double highest = 0;
            for (final double seconds : new double[] {1, 2, 3, 4, 5}) {
                final Vec3 feet = walked(start, seconds, dog);
                final double ground = top.high(feet.x() - garden.at().across(), feet.z() - garden.at().along());
                assertEquals(base + ground, feet.y(), near, (dog ? "the dog" : "the bot")
                        + " is on its ground at " + feet);
                highest = Math.max(highest, feet.y() - base);
            }
            assertTrue(highest > 80, "and has been up its hill: " + highest);
            // and from beside its pond, ahead down into the basin
            final Vec3 down = walked(new Vec3(garden.at().across(), base + 2, garden.at().along() - 1_900),
                    dog ? 11 : 5, dog);
            assertTrue(down.y() < base - 40, "down in the basin: " + down);
            assertEquals(base + top.high(down.x() - garden.at().across(), down.z() - garden.at().along()), down.y(),
                    near);
        }
    }

    @Test
    void theGroundIsAThingOfTheSceneWithAPitForWhatIsSetIntoItAndNoLevelGroundIsTakenForGranted() {
        final Yard yard = laid.yard();
        assertEquals(2, yard.pits().size(), "a pit for the sunk pitch and one for the garden");
        final InScene setting = new InScene(laid.scene(), false);
        final Underneath below = new Underneath(setting, -100_000);
        assertEquals(0, below.under(-9_000, -3_000), 1e-6, "on the yard");
        assertEquals(0, below.under(0, 6_000), 1e-6, "on the sunk pitch's grass, level with it");
        final Laid.Stood garden = laid.stood().get(2);
        assertEquals(-160, below.under(garden.at().across(), garden.at().along() - 400), 1e-6,
                "down in the garden's pond, 1.6 m under where height is nothing");
        assertEquals(200, below.under(laid.stood().get(1).at().across(), 4_000), 1e-6, "on the held pitch");
        assertEquals(-100_000, below.under(900_000, 0), 1e-6, "and beyond the yard there is nothing at all");
        // with the yard taken away there is nothing under whoever steps off a fixture, and they fall
        final Scene bare = laid.scene().changes().gone(Laid.GROUND).scene();
        final Vec3 fell = walked(bare, new Vec3(-9_000, 2, -3_000), 3, false);
        assertTrue(fell.y() < -1_000, "nothing holds them up: " + fell);
    }

    @Test
    void pitchesOfTwoSizesAreDrawnFromTheirFacesAlone() throws IOException {
        Files.createDirectories(Path.of("target", "card"));
        final Daylight day = new Daylight();
        final com.example.fxsuite.vulkan.shade.Laid look = new com.example.fxsuite.vulkan.shade.Laid();
        try (Card card = new Card(); Canvas canvas = card.canvas(1_600, 900);
             Place place = new PitchPlace(card, look, laid, Optional.empty())) {
            System.out.println(place.said());
            assertTrue(place.said().startsWith("the pitch, 113 by 76 m and 1.50 m deep in 4 pieces"), place.said());
            final List<Orbit> views = List.of(new Orbit(new Vec3(-1_500, 0, 6_500), 215, 28, 19_000),
                    new Orbit(new Vec3(-6_700, 100, 4_000), 240, 12, 5_500),
                    new Orbit(new Vec3(0, 100, 1_900), 200, 10, 2_200));
            final List<String> names = List.of("pitches", "pitch-cut", "pitch-goal");
            for (int at = 0; at < views.size(); at++) {
                final Camera seen = views.get(at).camera(48, 10);
                canvas.drawn(day.sky(), new Framed(look, seen, day.light()).filling(16.0 / 9), pass -> {
                    place.drawn(pass, seen);
                    place.seenThrough(pass, seen);
                });
                ImageIO.write(new Picture(canvas.width(), canvas.pixels()).image(), "png",
                        Path.of("target", "card", names.get(at) + ".png").toFile());
            }
            assertEquals(List.of(), card.heard(), "the validation layer has nothing to say");
        }
    }
}
