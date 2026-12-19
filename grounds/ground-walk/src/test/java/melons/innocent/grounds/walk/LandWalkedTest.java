package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.core.Relief;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Natural land stacked in tiles, gone about on foot with no window and with no level ground taken for granted: the
 * land is the only thing there is to stand on.
 */
class LandWalkedTest {

    private final Stacked land = new Stacked();
    private final Relief relief = land.relief();
    private final Scene scene = land.scene();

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

    /** How high the land's surface is at a spot, as the scene has it: straight from point to point of its tiles. */
    private double surface(final double across, final double along) {
        return new Underneath(new InScene(scene, false), -100_000).under(across, along);
    }

    /** Where a figure set on the land at a spot ends, having walked the way it faces for {@code seconds}. */
    private Vec3 walked(final double across, final double along, final double yaw, final double seconds,
                        final boolean dog) {
        final InScene setting = new InScene(scene, false);
        final Engines engines = new Engines(setting, List.of(dog ? new FourWalk(setting) : new SurfaceWalk(setting)));
        final Vec3 start = new Vec3(across, surface(across, along) + 2, along);
        engines.sent(start, yaw);
        final Flown flown = new Flown(new Ahead((int) (120 * seconds)), Optional.empty(), Optional.empty(),
                new Underneath(setting, -100_000), new Bot(), new Aloft(start, yaw, 3), new KeptOut(setting), engines);
        while (!flown.over()) {
            flown.stepped(1.0 / 120);
        }
        return flown.shown(1).feet();
    }

    @Test
    void theLandIsOneThingOfTheSceneAndWhatIsBelowAnySpotIsItsSurfaceThere() {
        assertEquals(Set.of(Stacked.LAND), scene.roots());
        final Underneath below = new Underneath(new InScene(scene, false), -100_000);
        assertEquals(0, below.under(0, -100_000), 1e-6, "the level ground");
        assertEquals(40_000, below.under(150_000, 150_000), 1e-6, "the plateau, 400 m up");
        assertEquals(relief.high(-150_000, -150_000), below.under(-150_000, -150_000), 1e-6, "down in the basin");
        assertTrue(below.under(-150_000, -150_000) < -4_000);
        assertEquals(relief.high(120_000, 60_000), below.under(120_000, 60_000), 1e-6, "on the scarp, through a stack");
        assertEquals(-100_000, below.under(400_000, 0), 1e-6, "and beyond the map there is nothing");
    }

    @Test
    void intoTheBasinTheGroundGoesDownBelowWhereHeightIsNothingAndAFigureGoesDownWithIt() {
        for (final boolean dog : new boolean[] {false, true}) {
            // from 400 m inside its rim, toward its corner
            final Vec3 feet = walked(-120_000, -150_000, 270, 30, dog);
            assertTrue(feet.x() < -120_000 - 3_000, "it has walked on: " + feet);
            assertTrue(feet.y() < relief.high(-120_000, -150_000) - 200, "and down: " + feet);
            assertEquals(surface(feet.x(), feet.z()), feet.y(), dog ? 80 : 3, "on the land's surface there");
            assertEquals(relief.high(feet.x(), feet.z()), feet.y(), dog ? 100 : 30, "which is the relief's, nearly");
            assertTrue(feet.y() < -1_000, "well below where height is nothing");
        }
    }

    @Test
    void onThePlateauItWalksLevelFourHundredMetresUp() {
        final Vec3 feet = walked(150_000, 150_000, 200, 10, false);
        assertEquals(40_000, feet.y(), 1, "on the plateau: " + feet);
        assertTrue(Math.hypot(feet.x() - 150_000, feet.z() - 150_000) > 2_000);
    }

    @Test
    void upTheValleyBothFiguresClimbAndUpTheScarpNeitherDoes() {
        // on the valley's middle line, about a kilometre down from the plateau's corner, heading up it
        for (final boolean dog : new boolean[] {false, true}) {
            final Vec3 feet = walked(90_000, 90_000, 45, 20, dog);
            final double climbed = feet.y() - surface(90_000, 90_000);
            assertTrue(climbed > (dog ? 500 : 1_500), (dog ? "the dog" : "the bot") + " has climbed " + climbed);
            assertEquals(surface(feet.x(), feet.z()), feet.y(), dog ? 100 : 3, "on the valley's floor: " + feet);
        }
        // at the foot of the scarp away from the valley, straight at it
        final Vec3 stopped = walked(150_000, 17_000, 0, 20, false);
        assertTrue(stopped.y() < 15_000, "it does not get far up the scarp: " + stopped);
    }

    @Test
    void noTileIsWorkedOutUntilSomethingReachesIntoItAndAWalkWorksOutOnlyTheFewItCrosses() {
        final long began = System.nanoTime();
        final Stacked fresh = new Stacked();
        final Scene made = fresh.scene();
        final double start = (System.nanoTime() - began) / 1e6;
        assertEquals(0, fresh.shaped(), "making the land and its scene works out no tile");
        assertTrue(fresh.tiles().size() > 300);
        // what is under one spot of the plateau: its column, and never the tiles buried under its top
        final InScene setting = new InScene(made, false);
        assertEquals(40_000, new Underneath(setting, -100_000).under(150_000, 150_000), 1e-6);
        final int column = fresh.shaped();
        assertTrue(column >= 1 && column <= 3, "tiles worked out for one spot: " + column);
        // a walk of 300 m on the plateau
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting)));
        final Vec3 from = new Vec3(150_000, 40_002, 150_000);
        engines.sent(from, 200);
        final Flown flown = new Flown(new Ahead(120 * 40), Optional.empty(), Optional.empty(), new Underneath(setting,
                -100_000), new Bot(), new Aloft(from, 200, 3), new KeptOut(setting), engines);
        while (!flown.over()) {
            flown.stepped(1.0 / 120);
        }
        assertTrue(Math.hypot(flown.shown(1).feet().x() - 150_000, flown.shown(1).feet().z() - 150_000) > 10_000);
        assertTrue(fresh.shaped() <= 12, "tiles worked out by the walk: " + fresh.shaped());
        // what the picture asks: every tile's faces, and no tile's shape
        final int before = fresh.shaped();
        final long asked = System.nanoTime();
        long sheets = 0;
        for (final melons.innocent.grounds.core.TileAt at : fresh.tiles()) {
            sheets += fresh.faces(at).sheets().size();
        }
        assertEquals(before, fresh.shaped(), "asking faces works out no shape");
        System.out.printf("every tile's faces: %.0f ms, %d sheets%n", (System.nanoTime() - asked) / 1e6, sheets);
        System.out.printf("the land: %d tiles, made with its scene in %.1f ms; %d worked out for one spot, %d after"
                + " a walk of %.0f m%n", fresh.tiles().size(), start, column, fresh.shaped(), Math.hypot(
                flown.shown(1).feet().x() - 150_000, flown.shown(1).feet().z() - 150_000) / 100);
    }
}
