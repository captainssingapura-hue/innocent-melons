package melons.innocent.grounds.works;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * An area picked out on a made-up hillside, with no card: its fence goes all round it, a place every two metres, each
 * on the land where it is; and its mesh stands from the land up to the fence's height and no further out than it.
 */
class HighlightedTest {

    private final Relief land = new Relief(new Heights() {

        @Override
        public double high(final double across, final double along) {
            return 30_000 + 0.25 * across;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.SOIL;
        }
    }, 100_000, 100_000, 100_000, 2_500);
    private final Highlighted area = new Highlighted("a platform", new double[] {-2_000, 2_000, 2_000, -2_000},
            new double[] {-1_000, -1_000, 1_000, 1_000});

    @Test
    void itsFenceGoesRoundItOnTheLand() {
        final List<Vec3> round = area.round(land);
        assertEquals(2 * (20 + 10), round.size());
        for (final Vec3 at : round) {
            assertEquals(land.high(at.x(), at.z()), at.y(), 1e-6);
        }
        assertEquals(land.high(-2_000, 0), area.lowest(land), 1e-6);
        assertEquals(land.high(2_000, 0), area.highest(land), 1e-6);
    }

    @Test
    void itsMeshStandsOnTheLandAndNoFurtherOutThanIt() {
        final Vec3 middle = area.middle(land);
        final Mesh mesh = area.fenced(land);
        assertTrue(mesh.points().size() > 1_000);
        for (final Vec3 point : mesh.points()) {
            final Vec3 at = point.plus(middle);
            final double over = at.y() - land.high(at.x(), at.z());
            assertTrue(over > -15 && over < 320, "over the land by " + over);
            assertTrue(Math.abs(at.x()) < 2_020 && Math.abs(at.z()) < 1_020, at.toString());
        }
    }
}
