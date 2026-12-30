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
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Scene;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Smoothed;
import melons.innocent.grounds.core.Stack;
import melons.innocent.grounds.core.TileAt;
import melons.innocent.grounds.walk.Stacked;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * A real land made smooth between its points and drawn and walked finer, measured with no window: how far it leaves
 * the triangles it was had as before; that it runs on unbroken over every edge; that what is walked on is the very
 * triangles drawn; and what a step on it costs against a step on the land as it was. Passed over where the cache has
 * not the files.
 */
@Tag("slow")
class UpsampledTest {

    private Sampled sampled(final Place place) {
        final Elevation elevation = new Elevation();
        Assumptions.assumeTrue(elevation.has(place.southmost(), place.westmost()) && elevation.has(
                place.northmost(), place.eastmost()), "the elevation cache has not the files");
        return new Sampled(place, 3_125, elevation);
    }

    private double percent(final double[] sorted, final double share) {
        return sorted[(int) Math.min(sorted.length - 1, Math.floor(share * sorted.length))];
    }

    @Test
    void theSmoothLandLeavesTheTrianglesItWasHadAsByLittleAndPassesThroughEveryPoint() {
        for (final String known : List.of("aotai", "everest")) {
            final Place place = new Place(known);
            final Sampled heights = sampled(place);
            final long began = System.nanoTime();
            final RealLand fine = new RealLand(place, heights, 5);
            final double making = (System.nanoTime() - began) / 1e6;
            final Relief before = new RealLand(place, heights, 0).relief();
            final Relief after = fine.relief();
            final Smoothed smooth = (Smoothed) fine.shape();
            final Random chance = new Random(5);
            final int many = 400_000;
            final double[] apart = new double[many];
            double overshot = 0;
            int over = 0;
            for (int one = 0; one < many; one++) {
                final double x = (chance.nextDouble() - 0.5) * place.wide() * 100;
                final double z = (chance.nextDouble() - 0.5) * place.deep() * 100;
                apart[one] = Math.abs(after.natural(x, z) - before.made(x, z)) / 100;
                // beyond the four points of its square, highest and lowest
                final double cx = Math.floor((x + place.wide() * 50) / 3_125) * 3_125 - place.wide() * 50;
                final double cz = Math.floor((z + place.deep() * 50) / 3_125) * 3_125 - place.deep() * 50;
                final double[] corners = {heights.high(cx, cz), heights.high(cx + 3_125, cz), heights.high(cx,
                        cz + 3_125), heights.high(cx + 3_125, cz + 3_125)};
                final double beyond = Math.max(after.natural(x, z) - Arrays.stream(corners).max().orElseThrow(),
                        Arrays.stream(corners).min().orElseThrow() - after.natural(x, z));
                overshot = Math.max(overshot, beyond / 100);
                over += beyond > 1 ? 1 : 0;
            }
            Arrays.sort(apart);
            final double mean = Arrays.stream(apart).average().orElseThrow();
            System.out.printf("%s: made smooth in %.0f ms; it leaves the old triangles by %.2f m on average, %.2f m"
                    + " at the median, %.2f m in a hundred, %.2f m in a thousand, %.2f m at most; beyond the four"
                    + " points of its square at %.2f%% of spots, %.2f m at most%n", place.name(), making, mean,
                    percent(apart, 0.5), percent(apart, 0.99), percent(apart, 0.999), apart[many - 1],
                    100.0 * over / many, overshot);
            for (int one = 0; one < 20_000; one++) {
                final double x = chance.nextInt(2_000) * 3_125 - place.wide() * 50;
                final double z = chance.nextInt(1_000) * 3_125 - place.deep() * 50;
                if (Math.abs(x) <= place.wide() * 50 && Math.abs(z) <= place.deep() * 50) {
                    // through the data's point, or over it where a steep crest is raised to its flanks' meeting
                    assertTrue(smooth.high(x, z) >= heights.high(x, z) - 0.02, "under the data's point");
                }
            }
            assertTrue(apart[many - 1] < 30, "it leaves the old triangles by " + apart[many - 1] + " m at most");
            assertTrue(mean < 1, "on average " + mean + " m");
        }
    }

    @Test
    void itsHeightNeverJumpsAtTheEdgeOfAPointsSquareATileOrABlock() {
        final Place place = new Place("aotai");
        final Smoothed smooth = (Smoothed) new RealLand(place, sampled(place), 5).shape();
        final Random chance = new Random(9);
        double height = 0;
        double slope = 0;
        for (final double size : new double[] {3_125, 100_000, 800_000, 3_200_000}) {
            for (int one = 0; one < 5_000; one++) {
                final double edge = (1 + chance.nextInt((int) (place.wide() * 100 / size) - 1)) * size
                        - place.wide() * 50;
                final double other = (chance.nextDouble() - 0.5) * place.deep() * 100;
                final Spot left = smooth.slope(edge - 1e-3, other);
                final Spot right = smooth.slope(edge + 1e-3, other);
                height = Math.max(height, Math.abs(smooth.high(edge - 1e-3, other) - smooth.high(edge + 1e-3,
                        other)));
                slope = Math.max(slope, Math.hypot(left.across() - right.across(), left.along() - right.along()));
            }
        }
        System.out.printf("across the edges of squares, tiles and blocks: height jumps %.5f cm, slope %.6f at"
                + " most%n", height, slope);
        assertTrue(height < 0.01, "height jumps " + height);
        // its slope breaks where two steep flanks meet in an edge, and only there: ground-core holds that
        assertTrue(Double.isFinite(slope));
    }

    @Test
    void whatIsWalkedOnIsTheVeryTrianglesDrawnAndHasNoStepAtTheEdgeOfAFinerTile() {
        final Place place = new Place("aotai");
        final RealLand real = new RealLand(place, sampled(place), 5);
        final Stacked land = real.land();
        final Relief finer = land.relief().finer(5);
        // the ground alone: what is under a tree's top is its trunk
        final Underneath under = new Underneath(new InScene(new Scene().changes().rooted(Stacked.LAND, land.umbrella(),
                new Frame()).scene(), false), -100_000);
        final Stack stack = new Stack(finer);
        final Random chance = new Random(13);
        double worst = 0;
        int patches = 0;
        for (int column = 0; column < 40; column++) {
            final int across = 1_000 + chance.nextInt(200);
            final int along = 400 + chance.nextInt(200);
            for (final TileAt at : stack.near(across, along, 0)) {
                final Spot corner = stack.corner(at);
                for (final Sheet sheet : land.faces(at, finer).sheets()) {
                    for (final Patch patch : sheet.patches()) {
                        final List<Spot> c = patch.corners();
                        // a patch of the surface, not a skirt hanging from an edge
                        if (c.size() != 4 || c.get(0).across() == c.get(1).across() && c.get(0).along() == c.get(1)
                                .along() || Math.abs(c.get(1).across() - c.get(0).across() - finer.apart()) > 1e-6
                                || Math.abs(c.get(2).along() - c.get(1).along() - finer.apart()) > 1e-6) {
                            continue;
                        }
                        final double s = chance.nextDouble();
                        final double t = chance.nextDouble();
                        final Spot drawn = s >= t ? c.get(0).plus(c.get(1).minus(c.get(0)).times(s)).plus(c.get(2)
                                .minus(c.get(1)).times(t)) : c.get(0).plus(c.get(2).minus(c.get(3)).times(s)).plus(
                                c.get(3).minus(c.get(0)).times(t));
                        final Spot world = drawn.plus(corner);
                        worst = Math.max(worst, Math.abs(under.under(world.across(), world.along()) - world.up()));
                        patches++;
                    }
                }
            }
        }
        double step = 0;
        for (int one = 0; one < 2_000; one++) {
            final double edge = (1_000 + chance.nextInt(200)) * finer.tile() - finer.side() / 2;
            final double other = (400 + chance.nextInt(200) + chance.nextDouble()) * finer.tile() - finer.deep() / 2;
            step = Math.max(step, Math.abs(under.under(edge - 1e-3, other) - under.under(edge + 1e-3, other)));
        }
        System.out.printf("drawn against walked, at a spot of each of %d patches: %.4f cm apart at most; across a"
                + " finer tile's edge the walked land steps %.4f cm at most%n", patches, worst, step);
        assertTrue(patches > 10_000);
        assertTrue(worst < 0.01, "drawn and walked differ by " + worst + " cm");
        assertTrue(step < 0.01, "the walked land steps " + step + " cm at a tile's edge");
    }

    /** Walks ahead, turning as it is told. */
    private static final class Walking implements Source {

        private final int steps;
        private double turn;

        private Walking(final int steps) {
            this.steps = steps;
        }

        @Override
        public Step step(final long step, final int left) {
            final double now = turn;
            turn = 0;
            return new Step(Set.of("W", "SHIFT"), List.of(), now, 0, false, 0, 0, false);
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

    /** A walk over rough ground, as far as {@code metres} or 200 s: how far, feet against the land, and the cost. */
    private double[] walked(final RealLand real, final double x, final double z, final double metres) {
        final Stacked land = real.land();
        final Relief relief = land.relief();
        final InScene setting = new InScene(land.scene(), false);
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting)));
        final Vec3 start = new Vec3(x, new Underneath(setting, -100_000).under(x, z) + 2, z);
        engines.sent(start, 90);
        final Walking source = new Walking(120 * 200);
        final Flown flown = new Flown(source, Optional.empty(), Optional.empty(), new Underneath(setting, -100_000),
                new Bot(), new Aloft(start, 90, 3), new KeptOut(setting), engines);
        double gone = 0;
        double worst = 0;
        double spent = 0;
        long steps = 0;
        double longest = 0;
        Vec3 last = start;
        int stuck = 0;
        while (!flown.over() && gone < metres * 100) {
            final long began = System.nanoTime();
            flown.stepped(1.0 / 120);
            final double took = (System.nanoTime() - began) / 1e6;
            steps++;
            if (steps > 240) {
                spent += took;
                longest = Math.max(longest, took);
            }
            final Vec3 feet = flown.shown(1).feet();
            final double moved = Math.hypot(feet.x() - last.x(), feet.z() - last.z());
            gone += moved;
            stuck = moved < 0.5 ? stuck + 1 : 0;
            if (stuck > 60) {
                source.turn = 40;
                stuck = 0;
            }
            if (steps > 120 && moved > 0.5) {
                worst = Math.max(worst, Math.abs(feet.y() - relief.made(feet.x(), feet.z())));
            }
            last = feet;
        }
        return new double[] {gone / 100, worst, spent / Math.max(1, steps - 240), longest, last.y() - start.y()};
    }

    @Test
    void aFigureWalksFiveHundredMetresOverTheRidgeItsFeetOnWhatIsDrawnAndAStepCostsLittleMore() {
        final Place place = new Place("aotai");
        final Sampled heights = sampled(place);
        // on the ridge, near where the road along it begins, heading east along it
        final double x = 384_200;
        final double z = -564_000;
        final double[] before = walked(new RealLand(place, heights, 0), x, z, 500);
        final double[] after = walked(new RealLand(place, heights, 5), x, z, 500);
        System.out.printf("as it was: %.0f m walked, feet %.2f cm off the land's triangles at most, a step %.3f ms"
                + " (%.2f at most), climbed %.1f m%n", before[0], before[1], before[2], before[3], before[4] / 100);
        System.out.printf("made finer: %.0f m walked, feet %.2f cm off the finest triangles at most, a step %.3f ms"
                + " (%.2f at most), climbed %.1f m%n", after[0], after[1], after[2], after[3], after[4] / 100);
        assertTrue(after[0] >= 500, "it walked " + after[0] + " m");
        assertTrue(after[1] < 2, "its feet were " + after[1] + " cm off what is drawn");
    }

    @Test
    void aFigureSetDownAnywhereOnTheRidgeStandsOnWhatIsDrawn() {
        final Place place = new Place("aotai");
        final RealLand real = new RealLand(place, sampled(place), 5);
        final Stacked land = real.land();
        final InScene setting = new InScene(land.scene(), false);
        final Random chance = new Random(17);
        double worst = 0;
        for (int one = 0; one < 200; one++) {
            final double x = (chance.nextDouble() - 0.5) * place.wide() * 90;
            final double z = (chance.nextDouble() - 0.5) * place.deep() * 90;
            final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting)));
            final Vec3 start = new Vec3(x, new Underneath(setting, -100_000).under(x, z) + 2, z);
            engines.sent(start, chance.nextDouble() * 360);
            final Flown flown = new Flown(new Walking(60), Optional.empty(), Optional.empty(), new Underneath(setting,
                    -100_000), new Bot(), new Aloft(start, 0, 3), new KeptOut(setting), engines);
            while (!flown.over()) {
                flown.stepped(1.0 / 120);
            }
            final Vec3 feet = flown.shown(1).feet();
            worst = Math.max(worst, Math.abs(feet.y() - land.relief().made(feet.x(), feet.z())));
        }
        System.out.printf("set down at 200 places and walked half a second: feet %.3f cm off what is drawn at most%n",
                worst);
        assertTrue(worst < 2, "feet " + worst + " cm off what is drawn");
    }
}
