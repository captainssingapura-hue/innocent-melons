package melons.innocent.singapore.drive;

import melons.innocent.road.tiles.Key;
import melons.innocent.road.tiles.Parapet;
import melons.innocent.road.tiles.Roads;
import melons.innocent.road.tiles.Row;
import melons.innocent.road.tiles.Stretch;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The interchange's parapets leave no gap: wherever one ends well over the ground, as where a slip road leaves or
 * joins, another goes on from there, its own road's or the other's.
 */
class WalledTest {

    /** How high over the ground a road is whose parapets are looked at: the lower end where they begin. */
    private static final double OVER = 120;
    /** How far from a parapet's end the next one is, at most. */
    private static final double NEXT = 200;

    private final Roads roads = new Interchange().roads();

    /** A parapet's inner edge, from end to end. */
    private record Walk(String road, double s, double up, double x0, double z0, double x1, double z1) {

        /** How far a place is from it. */
        double from(final double x, final double z) {
            final double dx = x1 - x0;
            final double dz = z1 - z0;
            final double on = Math.clamp(((x - x0) * dx + (z - z0) * dz) / (dx * dx + dz * dz), 0, 1);
            return Math.hypot(x0 + on * dx - x, z0 + on * dz - z);
        }
    }

    @Test
    void aParapetGoesOnWhereAnotherEnds() {
        final List<Walk> walks = new ArrayList<>();
        for (final Key tile : roads.tiles()) {
            for (final Stretch stretch : roads.in(tile)) {
                roads.parapets(roads.shared(stretch)).forEach(parapet -> walks.add(walk(stretch.road(),
                        parapet)));
            }
        }
        final List<String> gaps = new ArrayList<>();
        for (final Walk walk : walks) {
            if (walk.up() > OVER && !(goesOn(walks, walk, walk.x0(), walk.z0())
                    && goesOn(walks, walk, walk.x1(), walk.z1()))) {
                gaps.add(String.format("%s at %.0f m, %.1f m up", walk.road(), walk.s() / 100, walk.up() / 100));
            }
        }
        assertTrue(walks.size() > 1_000, walks.size() + " parapets");
        assertEquals(List.of(), gaps);
    }

    private Walk walk(final String road, final Parapet parapet) {
        final Row one = parapet.one();
        final Row other = parapet.other();
        final double a = parapet.right() ? one.edge() : one.left();
        final double b = parapet.right() ? other.edge() : other.left();
        return new Walk(road, one.s(), parapet.up(), one.x(a), one.z(a), other.x(b), other.z(b));
    }

    private boolean goesOn(final List<Walk> walks, final Walk walk, final double x, final double z) {
        return walks.stream().anyMatch(other -> other != walk && Math.abs(other.up() - walk.up()) < 100
                && other.from(x, z) < NEXT);
    }
}
