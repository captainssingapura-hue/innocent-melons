package melons.innocent.singapore.drive;

import melons.innocent.road.tiles.Key;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.spec.End;
import melons.innocent.road.tiles.Barrier;
import melons.innocent.road.tiles.Roads;
import melons.innocent.road.tiles.Row;
import melons.innocent.road.tiles.Stretch;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The expressways' barriers leave no gap: wherever one ends well over the ground or under it, as where a slip road
 * leaves or joins, another goes on from there, its own road's or the other's.
 */
@Tag("slow")
class WalledTest {

    /** How far over the ground a road is, or under it, whose barriers are looked at: less, and it is driven off. */
    private static final double OVER = 120;
    /** How far from a barrier's end the next one is, at most. */
    private static final double NEXT = 200;

    private final Roads roads = new Kept().roads();

    /** A barrier's inner edge, from end to end. */
    private record Walk(String road, double s, double up, double x0, double z0, double x1, double z1) {

        /** How far a place is from it. */
        double from(final double x, final double z) {
            final double dx = x1 - x0;
            final double dz = z1 - z0;
            final double on = Math.clamp(((x - x0) * dx + (z - z0) * dz) / (dx * dx + dz * dz), 0, 1);
            return Math.hypot(x0 + on * dx - x, z0 + on * dz - z);
        }
    }

    // known to fail: 21 gaps in the barriers
    @Tag("failing")
    @Test
    void aBarrierGoesOnWhereAnotherEnds() {
        final List<Walk> walks = new ArrayList<>();
        for (final Key tile : roads.tiles()) {
            for (final Stretch stretch : roads.in(tile)) {
                roads.barriers(roads.shared(stretch)).forEach(barrier -> walks.add(walk(stretch.road(),
                        barrier)));
            }
        }
        final Map<Key, List<Walk>> near = new HashMap<>();
        for (final Walk walk : walks) {
            final Key at = new Key(walk.x0(), walk.z0());
            for (int k = 0; k < 9; k++) {
                near.computeIfAbsent(new Key(at.across() + k / 3 - 1, at.along() + k % 3 - 1), key -> new ArrayList<>())
                        .add(walk);
            }
        }
        final List<String> gaps = new ArrayList<>();
        for (final Walk walk : walks) {
            if (Math.abs(walk.up()) > OVER && !stops(walk) && !(goesOn(near, walk, walk.x0(), walk.z0())
                    && goesOn(near, walk, walk.x1(), walk.z1()))) {
                gaps.add(String.format("%s at %.0f m, %.1f m up", walk.road(), walk.s() / 100, walk.up() / 100));
            }
        }
        assertTrue(walks.size() > 1_000, walks.size() + " barriers");
        assertEquals(List.of(), gaps);
    }

    private Walk walk(final String road, final Barrier barrier) {
        final Row one = barrier.one();
        final Row other = barrier.other();
        final double a = barrier.right() ? one.edge() : one.left();
        final double b = barrier.right() ? other.edge() : other.left();
        return new Walk(road, one.s(), barrier.up(), one.x(a), one.z(a), other.x(b), other.z(b));
    }

    /** Nobody is let drive over into what comes the other way: the two carriageways of each road keep clear. */
    @Test
    void roomBetweenTheTwoWaysOfARoad() {
        for (final List<String> ways : List.of(List.of("CTE 1", "CTE 2"), List.of("PIE 1", "PIE 2"))) {
            final double length = roads.layout().lines().get(ways.getFirst()).road().length();
            for (double s = 30_000; s < length - 30_000; s += 1_000) {
                final Row row = roads.row(ways.getFirst(), s);
                for (final double out : new double[] {10, 50}) {
                    final double x = row.x(row.edge() + out);
                    final double z = row.z(row.edge() + out);
                    assertTrue(roads.near(x, z, 0).stream().filter(stretch -> stretch.road().equals(ways.getLast()))
                            .allMatch(stretch -> Double.isNaN(roads.piece(stretch).top(x, z))),
                            ways + " at " + s);
                }
            }
        }
    }

    /** Whether it is where a road comes to its end at a street that is not there yet, not high over the ground. */
    private boolean stops(final Walk walk) {
        final Alignment line = roads.layout().lines().get(walk.road());
        return line.road().road().finish() instanceof End.Free && line.road().length() - walk.s() < 600
                && walk.up() < 150 && roads.layout().network().forks().stream().noneMatch(fork ->
                fork.road().equals(walk.road())
                && line.road().length() - fork.at() < 20_000);
    }

    private boolean goesOn(final Map<Key, List<Walk>> near, final Walk walk, final double x, final double z) {
        return near.get(new Key(x, z)).stream().anyMatch(other -> other != walk
                && Math.abs(other.up() - walk.up()) < 100
                && other.from(x, z) < NEXT);
    }
}
