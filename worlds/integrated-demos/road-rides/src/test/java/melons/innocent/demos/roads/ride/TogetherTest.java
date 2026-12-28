package melons.innocent.demos.roads.ride;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.fxsuite.vulkan.bench.play.Keeping;
import com.example.fxsuite.vulkan.bench.play.Replayed;
import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.FourWalk;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import com.example.fxsuite.vulkan.space.Vec3;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import melons.innocent.core.driving.Course;
import melons.innocent.demos.aotai.road.AoTaiRoadBase;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Composed;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.io.TempDir;

/**
 * A figure, the motorcycle and both cars on the Ao-Tai road in one run, with no window: the figure walks, takes a
 * machine with T beside it and gets out with T at a stand, the same keys riding or driving what it is in; what is
 * left stands where it was left, on the road's steepest climb too; T does nothing far from any machine or at speed;
 * and a run kept is played again the same, step by step. Passed over where the elevation files have not been fetched.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@Tag("slow")
class TogetherTest {

    private static final int SECOND = Ridable.RATE;
    private Composed composed;
    private Base base;
    private Ridable road;

    @BeforeAll
    void theRoadsBase() {
        final Path cache = Path.of(System.getProperty("elevation.cache", System.getProperty("user.home")
                + "/.innocent-melons/elevation/copernicus-glo30"));
        for (final String file : new String[] {"N33", "N34"}) {
            Assumptions.assumeTrue(Files.isRegularFile(cache.resolve("Copernicus_DSM_COG_10_" + file
                    + "_00_E107_00_DEM.tif")), "the elevation cache has not the files");
        }
        base = new AoTaiRoadBase().base();
        composed = new Composed(base);
        road = new Ridge().road(base.called().datum());
        System.setProperty("ride.sound", "false");
        System.setProperty("ride.rider", "false");
    }

    /** A run from {@code along} metres along the road, told by {@code source}, kept by {@code keeping}. */
    private Together run(final double along, final Source source, final Optional<Keeping> keeping) {
        System.setProperty("ride.at", String.valueOf(along));
        try {
            final InScene setting = new InScene(composed.scene(), false);
            final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting), new FourWalk(setting)));
            return new Everyone(new Riding(road), new Aboard(new Cover()), base.over().apply(new Underneath(setting,
                    -30_000)), setting, engines, Optional.empty(), composed.bears()).together(source, keeping, Optional.empty());
        } finally {
            System.clearProperty("ride.at");
        }
    }

    private Hands hands(final double along) {
        final Steered steered = new Steered(Long.MAX_VALUE);
        return new Hands(run(along, steered, Optional.empty()), steered);
    }

    private static double apart(final Vec3 one, final Vec3 other) {
        return one.minus(other).length();
    }

    @Test
    void theFigureTakesTheMotorcycleRidesItGetsOutBesideItAndItStandsWhereItWasLeft() {
        final Hands hands = hands(200).held(SECOND);
        final Together run = hands.run();
        final Mount bike = run.mounts().get(0);
        final Vec3 began = bike.at();
        assertEquals("the figure", run.inHand());
        assertTrue(Math.abs(run.figure().feet().y() - began.y()) < 40, "the figure on the road beside it: "
                + run.figure().feet() + " by " + began);
        final Vec3 suv = run.mounts().get(1).at();
        hands.pressed("T");
        assertEquals("THE MOTORCYCLE", run.inHand());
        hands.held(4 * SECOND, "W");
        hands.held(SECOND * 20, "W");
        final double ridden = apart(bike.at(), began);
        final int braked = hands.stopped(bike, 20 * SECOND);
        System.out.printf(Locale.ROOT, "ridden %.1f m, braked to a stand in %.2f s%n", ridden / 100,
                (double) braked / SECOND);
        assertTrue(ridden > 15_000, "ridden from the keys: " + ridden);
        hands.pressed("T");
        assertEquals("the figure", run.inHand());
        final Vec3 left = bike.at();
        hands.held(SECOND);
        final double beside = apart(run.figure().feet(), left);
        System.out.printf(Locale.ROOT, "set down %.2f m from the motorcycle's middle%n", beside / 100);
        assertTrue(beside > 50 && beside < 200, "set down beside it: " + beside);
        final Vec3 down = run.figure().feet();
        hands.held(SECOND, "W").held(3 * SECOND);
        assertTrue(apart(run.figure().feet(), down) > 300, "and it walks off");
        final double moved = apart(bike.at(), left);
        System.out.printf(Locale.ROOT, "the motorcycle 600 steps after it was left: %.4f cm from where it was%n",
                moved);
        assertTrue(moved < 1, "it stands where it was left: " + moved);
        assertTrue(apart(run.mounts().get(1).at(), suv) < 1, "the SUV never moved");
    }

    @Test
    void theFigureWalksToEachCarTakesItDrivesItAndLeavesItWhereItStands() {
        final Hands hands = hands(200).held(SECOND);
        final Together run = hands.run();
        final Vec3 bike = run.mounts().get(0).at();
        for (final int car : List.of(1, 2)) {
            final Mount mount = run.mounts().get(car);
            final int walked = hands.walked(mount.at(), 150, 30 * SECOND);
            System.out.printf(Locale.ROOT, "walked to %s in %.2f s%n", mount.name(), (double) walked / SECOND);
            hands.pressed("T");
            assertEquals(mount.name(), run.inHand(), "taken beside it");
            final Vec3 from = mount.at();
            hands.held(3 * SECOND, "W");
            assertTrue(apart(mount.at(), from) > 500, "driven by the same keys: " + apart(mount.at(), from));
            hands.stopped(mount, 20 * SECOND);
            hands.pressed("T");
            assertEquals("the figure", run.inHand(), "out of it at a stand");
            final Vec3 left = mount.at();
            hands.held(SECOND, "S").held(4 * SECOND);
            assertTrue(apart(mount.at(), left) < 1, "it stands where it was left: " + apart(mount.at(), left));
        }
        assertTrue(apart(run.mounts().get(0).at(), bike) < 1, "the motorcycle never moved");
    }

    @Test
    void tFarFromAnyMachineOrAtSpeedDoesNothing() {
        final Hands hands = hands(200).held(SECOND).held(2 * SECOND, "S").held(SECOND / 2);
        final Together run = hands.run();
        hands.pressed("T");
        assertEquals("the figure", run.inHand(), "nothing within reach");
        final Hands riding = hands(200).held(SECOND).pressed("T").held(4 * SECOND, "W");
        final Mount bike = riding.run().mounts().get(0);
        riding.pressed("T");
        System.out.printf(Locale.ROOT, "T at %.1f km an hour: %s%n", bike.speed() * 0.036, riding.run().hint());
        assertEquals("THE MOTORCYCLE", riding.run().inHand(), "not got out of at speed");
        assertEquals("SLOW DOWN TO GET OUT", riding.run().hint());
    }

    @Test
    void everyMachineLeftOnTheRoadsSteepestClimbStaysPut() {
        final Course course = new Riding(road).read().sampled();
        double steepest = 0;
        double at = 0;
        for (double s = 100; s < course.length() - 100; s += 1) {
            final double climb = Math.abs(course.at(s).climb());
            if (climb > steepest) {
                steepest = climb;
                at = s;
            }
        }
        final Hands hands = hands(at).held(SECOND);
        for (final Mount mount : hands.run().mounts()) {
            hands.walked(mount.at(), 150, 30 * SECOND);
            hands.pressed("T").held(SECOND, "W");
            final int braked = hands.stopped(mount, 20 * SECOND);
            hands.pressed("T");
            assertEquals("the figure", hands.run().inHand());
            final Vec3 left = mount.at();
            hands.held(5 * SECOND);
            final double moved = apart(mount.at(), left);
            System.out.printf(Locale.ROOT, "%s driven a second and left at %.0f m along, the road climbing %.1f%%:"
                    + " braked in %d steps, then %.4f cm in 600 steps%n", mount.name(), at, 100 * steepest, braked,
                    moved);
            assertTrue(moved < 1, "it stays put: " + moved);
        }
    }

    @Test
    void aRunKeptIsPlayedAgainTheSameInHandTheSameAtEveryStep(@TempDir final Path folder) throws IOException {
        final Path kept = folder.resolve("together.walk");
        final Steered steered = new Steered(Long.MAX_VALUE);
        final List<Vec3> ended = new ArrayList<>();
        final List<String> inHand;
        try (Keeping keeping = new Keeping(kept, "all in one")) {
            final Hands hands = new Hands(run(200, steered, Optional.of(keeping)), steered);
            hands.held(SECOND).pressed("T").held(3 * SECOND, "W").held(2 * SECOND, "S").pressed("T")
                    .held(SECOND).walked(hands.run().mounts().get(1).at(), 150, 20 * SECOND);
            hands.pressed("T").held(2 * SECOND, "W").held(SECOND);
            hands.run().mounts().forEach(mount -> ended.add(mount.at()));
            ended.add(hands.run().figure().feet());
            inHand = hands.inHand();
        }
        final Together again = run(200, new Replayed(kept), Optional.empty());
        final List<String> playedInHand = new ArrayList<>();
        while (!again.over()) {
            again.stepped(1.0 / SECOND);
            playedInHand.add(again.inHand());
        }
        assertEquals(inHand, playedInHand, "in hand the same at every step");
        final List<Vec3> played = new ArrayList<>(again.mounts().stream().map(Mount::at).toList());
        played.add(again.figure().feet());
        assertEquals(ended, played, "every one where it was");
    }

    @Test
    void aStepWithAllFourCostsLittle() {
        final Hands hands = hands(200).held(SECOND);
        final long began = System.nanoTime();
        hands.held(5 * SECOND);
        final double standing = (System.nanoTime() - began) / 1e6 / (5 * SECOND);
        hands.pressed("T");
        assertEquals("THE MOTORCYCLE", hands.run().inHand());
        final long rode = System.nanoTime();
        hands.held(5 * SECOND, "W");
        final double aboard = (System.nanoTime() - rode) / 1e6 / (5 * SECOND);
        hands.stopped(hands.run().mounts().get(0), 20 * SECOND);
        hands.pressed("T");
        final long walked = System.nanoTime();
        hands.held(5 * SECOND, "W");
        final double afoot = (System.nanoTime() - walked) / 1e6 / (5 * SECOND);
        System.out.printf(Locale.ROOT, "a step with all four: %.3f ms standing, %.3f ms walking, %.3f ms on the"
                + " motorcycle%n", standing, afoot, aboard);
        assertTrue(standing < 5 && afoot < 5 && aboard < 5, "a step costs little");
    }

    @Test
    void onFootTheFigureTakesToItsJetsClimbsAndComesDownAgain() {
        final Hands hands = hands(200).held(SECOND);
        final double stood = hands.run().figure().feet().y();
        hands.jets().held(2 * SECOND, "SPACE");
        final double up = hands.run().figure().feet().y() - stood;
        hands.held(SECOND, "W");
        System.out.println(String.format(Locale.ROOT, "on its jets the figure climbed %.1f m in 2 s", up / 100));
        assertTrue(up > 300, "it climbed on its jets: " + up);
        hands.jets().held(4 * SECOND);
        assertTrue(hands.run().figure().feet().y() - stood < 200, "its jets off, it comes down again");
    }
}
