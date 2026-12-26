package melons.innocent.grounds.winter;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.plants.tree.Kind;
import melons.innocent.plants.walk.Mantle;
import melons.innocent.plants.walk.WoodDrawn;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Where the slab of a land's woods stands: its top as high over the land everywhere as the highest tree, over the
 * squares
 * with a tree and two about each, and no others; and where it goes on from one cell into the next, at the very same
 * points in both.
 */
class WinterSlabsTest {

    private static final double SIDE = 100_000;
    private final Heights hilly = new Heights() {

        @Override
        public double high(final double across, final double along) {
            return 20_000 + 5_000 * Math.sin(across / 15_000) * Math.cos(along / 11_000);
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.SOIL;
        }
    };
    private final Relief land = new Relief(hilly, SIDE, SIDE, 100_000, 2_500);
    private final Mantle mantle = new Mantle(List.of(new WoodDrawn.Grown(Kind.BIRCH, Kind.BIRCH.tree(1))),
            List.of(1.0), SIDE,
            SIDE, 30_000);
    // a row of trees across the join of the two cells in the middle
    private final List<WoodDrawn.Planted> row = List.of(tree(-1_500), tree(-500), tree(500), tree(1_500));
    private final WinterSlabs slabs = new WinterSlabs(land, mantle, row);

    private WoodDrawn.Planted tree(final double across) {
        return new WoodDrawn.Planted(0, new Mat4(new Vec3(across, land.high(across, 5_500), 5_500)), 1);
    }

    private List<Vec3> stands(final int column) {
        final WinterSlabs.Slabs of = slabs.of(column, 2).orElseThrow();
        return of.mesh().points().stream().map(point -> point.plus(of.corner())).toList();
    }

    @Test
    void itsTopIsAsHighOverTheLandAsTheHighestTreeAndItsSidesGoIntoTheGround() {
        for (final Vec3 point : stands(1)) {
            final double over = point.y() - land.high(point.x(), point.z());
            assertTrue(Math.abs(over - mantle.thick()) < 1e-3 || Math.abs(over + 200) < 1e-3, over + " over the land");
        }
    }

    @Test
    void itReachesTwoSquaresPastATreeAndNoFurther() {
        final List<Vec3> all = java.util.stream.Stream.of(1, 2).flatMap(column -> stands(column).stream()).toList();
        assertEquals(-4_000, all.stream().mapToDouble(Vec3::x).min().orElseThrow(), 1e-6);
        assertEquals(4_000, all.stream().mapToDouble(Vec3::x).max().orElseThrow(), 1e-6);
        assertEquals(3_000, all.stream().mapToDouble(Vec3::z).min().orElseThrow(), 1e-6);
        assertEquals(8_000, all.stream().mapToDouble(Vec3::z).max().orElseThrow(), 1e-6);
        assertTrue(slabs.of(0, 0).isEmpty(), "where no tree is");
    }

    @Test
    void twoCellsMeetAtTheSamePointsWithNoSideBetweenThemButAsAMeshOfItsOwn() {
        final Set<Vec3> left = stands(1).stream().filter(point -> point.x() == 0).collect(Collectors.toSet());
        final Set<Vec3> right = stands(2).stream().filter(point -> point.x() == 0).collect(Collectors.toSet());
        assertEquals(left, right);
        assertEquals(Set.of(WinterSlabs.Way.EAST), slabs.of(1, 2).orElseThrow().between().keySet());
        assertEquals(Set.of(WinterSlabs.Way.WEST), slabs.of(2, 2).orElseThrow().between().keySet());
    }
}
