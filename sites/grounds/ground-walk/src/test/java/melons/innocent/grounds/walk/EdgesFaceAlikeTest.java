package melons.innocent.grounds.walk;

import melons.innocent.core.faces.Patch;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Stack;
import melons.innocent.grounds.core.TileAt;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Steep land that does not say which way it faces: two tiles have it facing the same where they meet. */
class EdgesFaceAlikeTest {

    private static final double TILE = 20_000;

    /** A steep side with ribs down it. */
    private static final class Ribbed implements Heights {

        @Override
        public double high(final double across, final double along) {
            return 10_000 + 0.4 * across + 700 * Math.sin(along / 2_900) + 500 * Math.sin(across / 2_300);
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.ROCK;
        }
    }

    private final Stacked land = new Stacked(new Relief(new Ribbed(), 80_000, 80_000, TILE, 2_500));

    /** Which way the surface of the tiles in a column faces along the line {@code across}, by how far along it is. */
    private Map<Long, Spot> along(final int column, final double across) {
        final Map<Long, Spot> facings = new HashMap<>();
        final Stack stack = new Stack(land.relief());
        for (int row = 1; row < 3; row++) {
            for (final TileAt at : stack.near(column, row, TILE)) {
                final Spot corner = stack.corner(at);
                land.faces(at).sheets().forEach(sheet -> sheet.patches().stream().filter(this::lies).forEach(
                        patch -> {
                            for (int one = 0; one < patch.corners().size(); one++) {
                                final Spot spot = patch.corners().get(one).plus(corner);
                                if (Math.abs(spot.across() - across) < 1) {
                                    facings.put(Math.round(spot.along()), patch.facings().get(one));
                                }
                            }
                        }));
            }
        }
        return facings;
    }

    /** Whether a patch is of the surface and does not hang from its edge. */
    private boolean lies(final Patch patch) {
        final Spot over = patch.corners().get(2).minus(patch.corners().get(0));
        return Math.abs(over.across()) > 1 && Math.abs(over.along()) > 1;
    }

    @Test
    void theyFaceAlikeOnTheLineTheyShare() {
        final Map<Long, Spot> west = along(1, 0);
        final Map<Long, Spot> east = along(2, 0);
        assertEquals(17, west.size());
        assertEquals(west.keySet(), east.keySet());
        west.forEach((spot, faces) -> assertEquals(1, faces.dot(east.get(spot)), 1e-9, "at " + spot));
    }
}
