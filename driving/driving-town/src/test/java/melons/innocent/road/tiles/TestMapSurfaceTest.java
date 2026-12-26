package melons.innocent.road.tiles;

import melons.innocent.driving.town.TestMap;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Pose;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The made-up map's pavement is drawn whole where roads part and come together: no ground shows through it. */
@Tag("slow")
class TestMapSurfaceTest {

    /** How far round a fork is looked over, and how finely, in centimetres. */
    private static final double ROUND = 4_000;
    private static final double FINE = 10;
    private static final int ACROSS = (int) (2 * ROUND / FINE);

    private final TestMap map = new TestMap();
    private final Roads roads = new Roads(new Layout(map.network(), map.standards()));

    @Test
    void noHolesAtForks() {
        final List<String> holes = new ArrayList<>();
        for (final Fork fork : roads.layout().network().forks()) {
            if (fork.name().startsWith("Station") || fork.name().contains("Stack")) {
                final Pose at = roads.layout().lines().get(fork.road()).at(fork.at());
                final int bare = bare(at.x() - ROUND, at.z() - ROUND);
                if (bare > 0) {
                    holes.add(fork.name() + ": " + bare);
                }
            }
        }
        assertEquals(List.of(), holes);
    }

    /** How many places of a square are on a road, well within its edges, and have no pavement drawn. */
    private int bare(final double west, final double south) {
        final BitSet drawn = new BitSet(ACROSS * ACROSS);
        final Key low = new Key(west - Key.SIDE, south - Key.SIDE);
        final Key high = new Key(west + 2 * ROUND + Key.SIDE, south + 2 * ROUND + Key.SIDE);
        for (int i = low.across(); i <= high.across(); i++) {
            for (int j = low.along(); j <= high.along(); j++) {
                final Key tile = new Key(i, j);
                for (final Stretch stretch : roads.in(tile)) {
                    if (stretch.box().from(west + ROUND, south + ROUND) < 2 * ROUND) {
                        final Sheet sheet = new Sheet();
                        new Surfaced(roads.shared(stretch)).on(new Drawing(sheet, tile));
                        filled(drawn, sheet, tile.x() - west, tile.z() - south);
                    }
                }
            }
        }
        int bare = 0;
        final List<Piece> near = roads.near(west + ROUND, south + ROUND, 2 * ROUND).stream().map(roads::piece).toList();
        for (int k = drawn.nextClearBit(0); k < ACROSS * ACROSS; k = drawn.nextClearBit(k + 1)) {
            final double x = west + (k % ACROSS + 0.5) * FINE;
            final double z = south + (k / ACROSS + 0.5) * FINE;
            bare += near.stream().filter(piece -> piece.stretch().box().from(x, z) <= 0).map(piece -> piece.spot(
                    x, z)).anyMatch(spot -> spot != null && spot.within() > FINE) ? 1 : 0;
        }
        return bare;
    }

    /** What {@code sheet} covers, looked at from above, marked. */
    private void filled(final BitSet drawn, final Sheet sheet, final double east, final double north) {
        for (int t = 0; t < sheet.corners().size(); t += 3) {
            final double[] x = new double[3];
            final double[] z = new double[3];
            for (int c = 0; c < 3; c++) {
                final Sheet.Point point = sheet.points().get(sheet.corners().get(t + c));
                x[c] = (point.x() + east) / FINE - 0.5;
                z[c] = (point.z() + north) / FINE - 0.5;
            }
            final double lowest = Math.max(0, Math.ceil(Math.min(z[0], Math.min(z[1], z[2])) - 1e-6));
            final double highest = Math.min(ACROSS - 1, Math.max(z[0], Math.max(z[1], z[2])) + 1e-6);
            for (int row = (int) lowest; row <= highest; row++) {
                double left = Double.POSITIVE_INFINITY;
                double right = Double.NEGATIVE_INFINITY;
                for (int c = 0; c < 3; c++) {
                    final int d = (c + 1) % 3;
                    final double on = z[c] == z[d] ? Double.NaN : (row - z[c]) / (z[d] - z[c]);
                    if (on >= -1e-6 && on <= 1 + 1e-6) {
                        left = Math.min(left, x[c] + on * (x[d] - x[c]));
                        right = Math.max(right, x[c] + on * (x[d] - x[c]));
                    }
                }
                final int from = (int) Math.max(0, Math.ceil(left - 1e-6));
                final int to = (int) Math.min(ACROSS - 1, Math.floor(right + 1e-6));
                if (from <= to) {
                    drawn.set(row * ACROSS + from, row * ACROSS + to + 1);
                }
            }
        }
    }
}
