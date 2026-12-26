package melons.innocent.plants.tree;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * What of a view a tree's boughs fill, seen from far off so many degrees over level, by arithmetic from the boughs as
 * grown and no picture: each bough is so long and so thick as it is seen from there, laid out over a fine grid square
 * to the view; and of a square of the grid each bough that crosses it lets by what it does not fill, one after another,
 * since they lie across it any way. So a bough behind another adds little, and a twig in the open all it is.
 *
 * <p>It is a tree's own figure, for a wood to be reckoned from: where trees stand by no plan, light gets through so
 * many of them as each lets it by, whatever each looks like.
 *
 * @param boughs the tree, in its own frame
 */
public record Screen(List<Bough> boughs) {

    /** How far across a square of the grid is, and from one spot along a bough or across it to the next. */
    private static final double SQUARE = 5;
    private static final double STEP = 2.5;
    /** How many ways round it is seen from, for the mean of them. */
    private static final int ROUND = 6;
    /** The most of a square one bough is taken to fill. */
    private static final double MOST = 0.99;
    private static final long WIDE = 1 << 20;

    public Screen {
        boughs = List.copyOf(boughs);
    }

    /** What it fills of a view from {@code up} degrees over level, in square centimetres: the mean, all ways round. */
    public double from(final double up) {
        double sum = 0;
        for (int round = 0; round < ROUND; round++) {
            sum += filled(up, 360.0 * round / ROUND).values().stream().mapToDouble(this::hidden).sum();
        }
        return sum / ROUND;
    }

    /**
     * Seen from level, what it fills of each of {@code many} bands one above another, the lowest from the ground and
     * each {@code high} centimetres: in square centimetres, the mean of all ways round. The highest takes all above it.
     */
    public double[] bands(final int many, final double high) {
        final double[] bands = new double[many];
        for (int round = 0; round < ROUND; round++) {
            filled(0, 360.0 * round / ROUND).forEach((square, wood) -> {
                final double up = (Math.floorMod(square, WIDE) - WIDE / 2 + 0.5) * SQUARE;
                bands[Math.clamp((int) Math.floor(up / high), 0, many - 1)] += hidden(wood) / ROUND;
            });
        }
        return bands;
    }

    /** How high its highest bough reaches. */
    public double top() {
        return boughs.stream().flatMap(bough -> bough.points().stream()).mapToDouble(Vec3::y).max().orElseThrow();
    }

    /** What of a square is hidden that is so deep in wood. */
    private double hidden(final double deep) {
        return SQUARE * SQUARE * (1 - Math.exp(-deep));
    }

    /**
     * How deep in wood each square of the grid is, seen from {@code up} over level and {@code round}, by its number.
     */
    private Map<Long, Double> filled(final double up, final double round) {
        final double high = Math.toRadians(up);
        final double turned = Math.toRadians(round);
        final Vec3 right = new Vec3(Math.cos(turned), 0, -Math.sin(turned));
        final Vec3 out = new Vec3(Math.sin(turned) * Math.cos(high), Math.sin(high), Math.cos(turned) * Math.cos(high));
        final Vec3 above = out.cross(right);
        final Map<Long, Double> filled = new HashMap<>();
        for (final Bough bough : boughs) {
            final Map<Long, Double> own = new HashMap<>();
            for (int point = 1; point < bough.points().size(); point++) {
                laid(own, bough.points().get(point - 1), bough.points().get(point), (bough.thick().get(point - 1)
                        + bough.thick().get(point)) / 2, right, above);
            }
            own.forEach((square, wood) -> filled.merge(square, -Math.log(1 - Math.min(wood / (SQUARE * SQUARE), MOST)),
                    Double::sum));
        }
        return filled;
    }

    /** A piece of a bough laid out as it is seen: so long, and twice {@code thick} across. */
    private void laid(final Map<Long, Double> filled, final Vec3 from, final Vec3 to, final double thick,
                      final Vec3 right, final Vec3 above) {
        final double x = from.dot(right);
        final double y = from.dot(above);
        final double along = to.dot(right) - x;
        final double rise = to.dot(above) - y;
        final double length = Math.hypot(along, rise);
        final int pieces = Math.max(1, (int) Math.ceil(length / STEP));
        final int across = Math.max(1, (int) Math.ceil(2 * thick / STEP));
        final double each = length * 2 * thick / pieces / across;
        final double unit = Math.max(length, 1e-9);
        for (int piece = 0; piece < pieces; piece++) {
            final double far = (piece + 0.5) / pieces;
            for (int side = 0; side < across; side++) {
                final double aside = ((side + 0.5) / across * 2 - 1) * thick;
                filled.merge(square(x + along * far - rise / unit * aside, y + rise * far + along / unit * aside), each,
                        Double::sum);
            }
        }
    }

    private long square(final double x, final double y) {
        return ((long) Math.floor(x / SQUARE) + WIDE / 2) * WIDE + (long) Math.floor(y / SQUARE) + WIDE / 2;
    }
}
