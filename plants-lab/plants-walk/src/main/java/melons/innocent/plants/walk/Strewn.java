package melons.innocent.plants.walk;

import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.space.Clip;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.plants.tree.Bough;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleBinaryOperator;
import java.util.stream.IntStream;

/**
 * How much light from straight above a land's trees let by to each spot of it, as a picture of the whole land: a spot
 * every two and a half metres, each the mean over small squares of what the boughs over each let by. It is reckoned
 * from
 * where every bough of every tree is; the land is taken a tile at a time, many at once. The picture's left is the least
 * across, and its first row the least along. Beside it is how high the land is at each spot, in the picture's second
 * and
 * third numbers ({@link com.example.fxsuite.vulkan.term.Pictured#finely}), of the most it is said to be anywhere; and,
 * where a picture says how solid it is, how much of what stands at the spot is evergreen, of all of it.
 *
 * @param grown the trees as grown, by their numbers
 * @param wide  how far across the land is, about the world's middle, in centimetres
 * @param deep  how far along
 * @param most  no spot of the land is higher, nor any lower than nothing
 */
public record Strewn(List<WoodDrawn.Grown> grown, double wide, double deep, double most) {

    private static final double SPOT = 250;
    private static final double TILE = 25_000;
    /** How many small squares there are across a spot, and how far a tree may reach from its foot. */
    private static final int FINE = 8;
    private static final double REACH = 1_500;

    /** Some of a tree's wood: where in its own frame, and how much, seen from straight above. */
    private record Splat(double x, double y, double z, double wood) {
    }

    /** The picture of the land with {@code planted} on it, so {@code high} at each spot across and along. */
    public Layers picture(final List<WoodDrawn.Planted> planted, final DoubleBinaryOperator high) {
        final int across = (int) Math.round(wide / SPOT);
        final int along = (int) Math.round(deep / SPOT);
        final int columns = (int) Math.ceil(wide / TILE);
        final int rows = (int) Math.ceil(deep / TILE);
        final List<List<Splat>> splats = grown.stream().map(this::splats).toList();
        final Map<Integer, List<WoodDrawn.Planted>> over = new HashMap<>();
        for (final WoodDrawn.Planted tree : planted) {
            final double x = tree.placed().at(0, 3) + wide / 2;
            final double z = tree.placed().at(2, 3) + deep / 2;
            for (int row = (int) Math.floor((z - REACH) / TILE); row <= Math.floor((z + REACH) / TILE); row++) {
                for (int column = (int) Math.floor((x - REACH) / TILE); column <= Math.floor((x + REACH) / TILE);
                        column++) {
                    if (row >= 0 && column >= 0 && row < rows && column < columns) {
                        over.computeIfAbsent(row * columns + column, tile -> new java.util.ArrayList<>()).add(tree);
                    }
                }
            }
        }
        final int[] picture = new int[across * along];
        Arrays.fill(picture, 0xff0000);
        final boolean[] green = new boolean[grown.size()];
        IntStream.range(0, green.length).forEach(one -> green[one] = grown.get(one).kind().evergreen());
        IntStream.range(0, rows * columns).parallel().filter(over::containsKey).forEach(tile -> laid(picture, across,
                along,
                tile % columns, tile / columns, over.get(tile), splats, green));
        IntStream.range(0, along).parallel().forEach(row -> {
            for (int column = 0; column < across; column++) {
                // the outermost spots are told as low as may be: past the edge there is no land for a line to come to
                final boolean edge = row == 0 || column == 0 || row == along - 1 || column == across - 1;
                picture[row * across + column] |= (edge ? 0 : (int) Math.round(65_535 * Math.clamp(high
                        .applyAsDouble((column + 0.5) * SPOT - wide / 2, (row + 0.5) * SPOT - deep / 2) / most, 0, 1)));
            }
        });
        return new Layers(across, along, List.of(picture));
    }

    private void laid(final int[] picture, final int across, final int along, final int column, final int row,
                      final List<WoodDrawn.Planted> trees, final List<List<Splat>> splats, final boolean[] green) {
        final int spots = (int) Math.round(TILE / SPOT);
        final int side = spots * FINE;
        final double square = SPOT / FINE;
        final float[] wood = new float[side * side];
        final double[][] each = new double[2][spots * spots + 1];
        for (final WoodDrawn.Planted tree : trees) {
            final double much = tree.times() * tree.times() / (square * square);
            for (final Splat splat : splats.get(tree.grown())) {
                final Clip at = tree.placed().clip(new Vec3(splat.x(), splat.y(), splat.z()));
                final int x = (int) Math.floor((at.x() + wide / 2 - column * TILE) / square);
                final int z = (int) Math.floor((at.z() + deep / 2 - row * TILE) / square);
                if (x >= 0 && z >= 0 && x < side && z < side) {
                    wood[z * side + x] += (float) (splat.wood() * much);
                    each[green[tree.grown()] ? 1 : 0][z / FINE * spots + x / FINE] += splat.wood() * much;
                    each[green[tree.grown()] ? 1 : 0][spots * spots] += splat.wood() * much;
                }
            }
        }
        for (int spot = 0; spot < spots * spots; spot++) {
            final int x = column * spots + spot % spots;
            final int z = row * spots + spot / spots;
            if (x < across && z < along) {
                double left = 0;
                for (int one = 0; one < FINE * FINE; one++) {
                    left += Math.exp(-wood[(spot / spots * FINE + one / FINE) * side + spot % spots * FINE + one %
                            FINE]);
                }
                // a spot with nothing over it is said as the ground about it is, for where spots are looked at together
                final int of = each[0][spot] + each[1][spot] > 0 ? spot : spots * spots;
                picture[z * across + x] = (int) Math.round(255 * each[1][of] / Math.max(1e-9, each[0][of]
                        + each[1][of])) << 24 | (int) Math.round(255 * left / (FINE * FINE)) << 16;
            }
        }
    }

    /** A grown tree's wood gathered into small pieces, as it lies seen from straight above. */
    private List<Splat> splats(final WoodDrawn.Grown tree) {
        final double square = SPOT / FINE;
        final Map<Long, double[]> gathered = new HashMap<>();
        for (final Bough bough : tree.tree().reckoned()) {
            for (int point = 1; point < bough.points().size(); point++) {
                final Vec3 from = bough.points().get(point - 1);
                final Vec3 on = bough.points().get(point).minus(from);
                final double length = Math.hypot(on.x(), on.z());
                final int pieces = Math.max(1, (int) Math.ceil(length / square * 2));
                final double each = length * (bough.thick().get(point - 1) + bough.thick().get(point)) / pieces;
                for (int piece = 0; piece < pieces; piece++) {
                    final Vec3 at = from.plus(on.times((piece + 0.5) / pieces));
                    final double[] sum = gathered.computeIfAbsent((long) Math.floor(at.x() / square) * 100_000 +
                            (long) Math
                            .floor(at.z() / square), key -> new double[4]);
                    sum[0] += at.x() * each;
                    sum[1] += at.y() * each;
                    sum[2] += at.z() * each;
                    sum[3] += each;
                }
            }
        }
        return gathered.values().stream().filter(sum -> sum[3] > 0).map(sum -> new Splat(sum[0] / sum[3], sum[1] /
                sum[3],
                sum[2] / sum[3], sum[3])).toList();
    }
}
