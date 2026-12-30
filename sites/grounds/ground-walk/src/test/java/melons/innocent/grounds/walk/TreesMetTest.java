package melons.innocent.grounds.walk;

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
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Woods;
import melons.innocent.grounds.core.growing.Claim;
import melons.innocent.grounds.core.growing.Grounds;
import melons.innocent.grounds.core.growing.Part;
import melons.innocent.plants.mocks.Growing;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.function.DoubleBinaryOperator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The trees of a land as things met: a level land with a tree every ten metres, gone about with no window. */
class TreesMetTest {

    /** Level land 50 m up, a broadleaf at the middle of every ten metre square. */
    private record Planted() implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 5_000;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }

        @Override
        public boolean grows() {
            return true;
        }

        @Override
        public List<Grown> grown(final double across, final double along, final double reach,
                                 final DoubleBinaryOperator high) {
            final List<Grown> near = new ArrayList<>();
            for (double x = Math.floor((across - reach) / 1_000) * 1_000 + 500; x <= across + reach; x += 1_000) {
                for (double z = Math.floor((along - reach) / 1_000) * 1_000 + 500; z <= along + reach; z += 1_000) {
                    if (Math.abs(x - across) <= reach && Math.abs(z - along) <= reach) {
                        near.add(new Grown(new Spot(x, high.applyAsDouble(x, z), z), new Spot(0, 1, 0), 0, 1,
                                Growing.BROADLEAF));
                    }
                }
            }
            return near;
        }
    }

    /** The same land with its trees thrice as large, and known only as its woods are: about a spot, with no list. */
    private record Wood(Planted planted) implements Heights, Woods {

        @Override
        public double high(final double across, final double along) {
            return planted.high(across, along);
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.FOREST;
        }

        @Override
        public Optional<Woods> woods() {
            return Optional.of(this);
        }

        @Override
        public double over(final double across, final double along) {
            return 3_900;
        }

        @Override
        public List<Grown> standing(final double across, final double along, final double reach,
                                    final DoubleBinaryOperator high) {
            return planted.grown(across, along, reach, high).stream().map(one -> new Grown(one.foot(), one.up(), one
                    .turned(), 3, one.sort())).toList();
        }
    }

    private record Ahead(int steps) implements Source {

        @Override
        public Step step(final long step, final int left) {
            return new Step(Set.of("W"), List.of(), 0, 0, false, 0, 0, false);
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

    private final Scene scene = scene(new Planted());

    private Scene scene(final Heights heights) {
        return new Stacked(new Relief(heights, 200_000, 200_000, 100_000, 2_500)).scene();
    }

    /** Where a figure set on the land at a spot ends, having run the way it faces for {@code seconds}. */
    private Vec3 run(final double across, final double along, final double yaw, final double seconds) {
        return run(scene, across, along, yaw, seconds);
    }

    private Vec3 run(final Scene on, final double across, final double along, final double yaw,
                     final double seconds) {
        final InScene setting = new InScene(on, false);
        final Engines engines = new Engines(setting, List.of(new SurfaceWalk(setting)));
        final Vec3 start = new Vec3(across, 5_002, along);
        engines.sent(start, yaw);
        final Flown flown = new Flown(new Ahead((int) (120 * seconds)), Optional.empty(), Optional.empty(),
                new Underneath(setting, -100_000), new Bot(), new Aloft(start, yaw, 3), new KeptOut(setting), engines);
        final long began = System.nanoTime();
        while (!flown.over()) {
            flown.stepped(1.0 / 120);
        }
        System.out.println(String.format("a step among the trees: %.3f ms", (System.nanoTime() - began) / 1e6 / (120
                * seconds)));
        return flown.shown(1).feet();
    }

    @Test
    void theTreesAreOneThingBesideTheLandEachMadeFromItsNameWhereItIsMet() {
        assertEquals(Set.of(Stacked.LAND, Stacked.TREES), scene.roots());
        final Umbrella trees = scene.thing(Stacked.TREES).umbrella();
        final List<String> near = trees.parts(new Bounds(new Spot(400, 5_000, 400), new Spot(600, 5_200, 600)));
        assertEquals(List.of("tree 500 500"), near, "the one tree whose trunk is there");
        assertEquals(List.of(), trees.parts(new Bounds(new Spot(900, 5_000, 900), new Spot(1_100, 5_200, 1_100))),
                "and none between four trees");
        assertEquals(List.of(), trees.parts(new Bounds(new Spot(400, 6_000, 400), new Spot(600, 6_200, 600))),
                "nor over a tree's middle, where only leaves are");
        final Bounds trunk = trees.part("tree 500 500").round();
        assertEquals(500, trunk.middle().across(), 1e-6);
        assertEquals(5_800, trunk.most().up(), 1e-6, "its trunk is solid to the middle of its crown, 8 m up");
        assertEquals(56, trunk.most().along() - trunk.least().along(), 1e-6, "and 56 cm through");
    }

    @Test
    void theTreesOfAWoodThatHasNoListAreMetAsTheyStandAndAsLargeAsTheyAre() {
        final Scene wood = scene(new Wood(new Planted()));
        final Umbrella trees = wood.thing(Stacked.TREES).umbrella();
        final Bounds trunk = trees.part("tree 500 500").round();
        assertEquals(168, trunk.most().across() - trunk.least().across(), 1e-6, "thrice as far through");
        assertEquals(5_000 + 2_400, trunk.most().up(), 1e-6, "and thrice as high");
        // the feet of trees 15 m squares apart are looked up by those squares: one at a square's edge reaches past it
        assertEquals(List.of("tree 1500 500"), trees.parts(new Bounds(new Spot(1_420, 5_000, 480), new Spot(1_440,
                5_100, 520))));
        final Vec3 stopped = run(wood, 500, -300, 0, 6);
        assertTrue(stopped.z() < 500 - 84 && stopped.z() > 250, "stopped by the larger trunk: " + stopped);
    }

    @Test
    void aFigureRunningAtATreeIsStoppedByItsTrunkAndOneRunningBetweenTheRowsGoesOn() {
        final Vec3 stopped = run(500, -300, 0, 6);
        assertTrue(stopped.z() < 500 - 28, "stopped this side of the trunk: " + stopped);
        assertTrue(stopped.z() > 300, "having come up to it: " + stopped);
        final Vec3 through = run(1_000, -300, 0, 6);
        assertTrue(through.z() > 2_500, "between the rows it runs on past many trees: " + through);
        assertEquals(1_000, through.x(), 5, "straight");
    }

    /** An oblong of ground, level so high. */
    private List<Flat> oblong(final double west, final double south, final double east, final double north,
                              final double up) {
        return List.of(new Flat(List.of(new Spot(west, up, south), new Spot(east, up, south), new Spot(east, up, north),
                new Spot(west, up, north))));
    }

    @Test
    void eachBlockOfGroundHasTheTreesOnItsOwnAndNoneIsMetWhereARoadIs() {
        final Claim road = new Claim().and(Part.Is.RAISED, oblong(200, -1_000, 1_200, 6_000, 5_100));
        final Claim bridge = new Claim().and(Part.Is.SPANNED, oblong(2_000, -1_000, 4_000, 6_000, 8_000));
        final Scene built = new Stacked(new Relief(new Planted(), 200_000, 200_000, 100_000, 2_500), new Grounds(Map.of(
                "a road", road, "a bridge", bridge))).scene();
        assertEquals(Set.of(Stacked.LAND, Stacked.TREES, "a bridge, its trees"), built.roots(),
                "a groundwork that has none is not there");
        final Bounds round = new Bounds(new Spot(0, 5_000, 0), new Spot(5_000, 5_200, 1_000));
        assertEquals(List.of("tree 1500 500", "tree 4500 500"), built.thing(Stacked.TREES).umbrella().parts(round));
        final Umbrella under = built.thing("a bridge, its trees").umbrella();
        assertEquals(List.of("tree 2500 500", "tree 3500 500"), under.parts(round));
        assertEquals(scene.thing(Stacked.TREES).umbrella().part("tree 2500 500").round(), under.part("tree 2500 500")
                .round(), "each as it was");
        assertThrows(NoSuchElementException.class, () -> built.thing(Stacked.TREES).umbrella().part("tree 2500 500"));
        assertTrue(run(built, 500, -300, 0, 6).z() > 2_500, "along the road nothing is in the way");
        final Vec3 stopped = run(built, 2_500, -300, 0, 6);
        assertTrue(stopped.z() < 500 - 28 && stopped.z() > 300, "and under the bridge a tree is: " + stopped);
    }
}
