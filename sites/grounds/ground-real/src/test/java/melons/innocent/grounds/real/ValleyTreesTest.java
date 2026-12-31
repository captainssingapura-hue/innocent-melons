package melons.innocent.grounds.real;

import com.example.fxsuite.vulkan.bench.play.Source;
import com.example.fxsuite.vulkan.bench.play.Step;
import com.example.fxsuite.vulkan.bench.subject.Bot;
import com.example.fxsuite.vulkan.flight.Aloft;
import com.example.fxsuite.vulkan.flight.Flown;
import com.example.fxsuite.vulkan.onfoot.Engines;
import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.KeptOut;
import com.example.fxsuite.vulkan.onfoot.SurfaceWalk;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.grounds.walk.Stacked;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The woods of the farmed valley north of the Ao-Tai ridge, walked into with no window: passed over where the
 * elevation or the land-cover file is not in the cache.
 */
class ValleyTreesTest {

    private record Ahead(int steps) implements Source {

        @Override
        public Step step(final long step, final int left) {
            return new Step(Set.of("W"), List.of(), step % 600 == 599 ? 35 : 0, 0, false, 0, 0, false);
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

    @Test
    void aFigureRunningAboutInAWoodIsNeverInsideATrunkAndAStepIsCheap() {
        final Place place = new Place("valley", 34.055, 107.56, 8_000, 4_000, new Covering(9_999, 3_500, 3_300));
        Assumptions.assumeTrue(new Elevation().has(place.southmost(), place.westmost()) && new LandCover().had(place.north(), place.east()),
                "the elevation or the land-cover file is not in the cache");
        final Scene scene = new Gathering(place).land(5).land().scene();
        assertTrue(scene.roots().contains(Stacked.TREES), "the valley's trees are a thing of its scene");
        final Umbrella trees = scene.thing(Stacked.TREES).umbrella();
        final InScene setting = new InScene(scene, false);
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting)));
        final Vec3 start = new Vec3(120_000, new Underneath(setting, -100_000).under(120_000, 120_000) + 2, 120_000);
        engines.sent(start, 0);
        final Flown flown = new Flown(new Ahead(120 * 90), Optional.empty(), Optional.empty(), new Underneath(setting,
                -100_000), new Bot(), new Aloft(start, 0, 3), new KeptOut(setting), engines);
        double spent = 0;
        double longest = 0;
        int steps = 0;
        int beside = 0;
        while (!flown.over()) {
            final long began = System.nanoTime();
            flown.stepped(1.0 / 120);
            final double took = (System.nanoTime() - began) / 1e6;
            if (++steps > 240) {
                spent += took;
                longest = Math.max(longest, took);
            }
            final Vec3 feet = flown.shown(1).feet();
            assertTrue(trees.parts(new Bounds(new Spot(feet.x() - 2, feet.y() + 30, feet.z() - 2), new Spot(feet.x()
                    + 2, feet.y() + 150, feet.z() + 2))).isEmpty(), "inside a trunk at " + feet);
            beside += trees.parts(new Bounds(new Spot(feet.x() - 60, feet.y() + 30, feet.z() - 60), new Spot(feet.x()
                    + 60, feet.y() + 150, feet.z() + 60))).isEmpty() ? 0 : 1;
        }
        final Vec3 ended = flown.shown(1).feet();
        System.out.println(String.format("in the valley's wood: %d steps, %.3f ms a step (%.2f at most), gone %.0f m"
                + " from the start, %d steps with a trunk within 60 cm", steps, spent / (steps - 240), longest, Math
                        .hypot(ended.x() - start.x(), ended.z() - start.z()) / 100, beside));
        assertTrue(spent / (steps - 240) < 1.0, "a step among the trees is cheap");
    }
}
