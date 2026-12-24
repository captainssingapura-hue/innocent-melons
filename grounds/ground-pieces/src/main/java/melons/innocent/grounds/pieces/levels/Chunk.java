package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.form.Levelled;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One square of a land's patches as meshes, no card asked: as finely as it is made, each of its points knowing how high
 * it lies on the plainer level; and as that level has it, whose points know one height only. Both are in the land's own
 * frame, so where two squares meet their points are the very same.
 *
 * @param grid   the land
 * @param column the first of its patches across, and
 * @param row    along
 * @param size   how many patches it has each way
 * @param times  how many times as large the plainer level's patches are
 * @param foot   how high the land's cut face ends, where it is at the land's edge
 * @param skirt  how far down a skirt hangs from its edges, in centimetres, to hide the step where a square at one level
 *               meets one at the other; nothing, where the two meet with none
 */
record Chunk(Grid grid, int column, int row, int size, int times, double foot, double skirt) {

    Chunk {
        if (size % times != 0 || column % times != 0 || row % times != 0) {
            throw new IllegalArgumentException("a square of land is a whole number of the plainer level's patches: "
                    + size + " at " + column + ", " + row + ", each " + times);
        }
    }

    /** All of it, however its points stand: every height between the two they know is between these. */
    Bounds box() {
        double least = Double.MAX_VALUE;
        double most = -Double.MAX_VALUE;
        for (int x = column; x <= column + size; x++) {
            for (int z = row; z <= row + size; z++) {
                least = Math.min(least, grid.high(x, z));
                most = Math.max(most, grid.high(x, z));
            }
        }
        return new Bounds(new Spot(grid.x(column), least, grid.x(row)), new Spot(grid.x(column + size), most, grid.x(row
                + size)));
    }

    /** As finely as it is made: a mesh to each ground, its points sliding from the plainer level. */
    Map<Skin, Levelled> fine() {
        final Map<Skin, Making> made = new LinkedHashMap<>();
        for (int x = column; x < column + size; x++) {
            for (int z = row; z < row + size; z++) {
                made(made, new Skin(grid.cover(x, z), true)).patch(x, z, 1, true);
            }
        }
        rim(made, 1, true);
        return done(made);
    }

    /**
     * The plainer level, lit and covered as the finest shape is: a patch of it that one ground covers is two triangles,
     * and one that several do is its finest patches lying flat on those two, each in its own ground. So it is the fine
     * mesh as it lies when none of its points has slid, in as few triangles as that takes.
     */
    Map<Skin, Levelled> plainAsFine() {
        final Map<Skin, Making> made = new LinkedHashMap<>();
        for (int x = column; x < column + size; x += times) {
            for (int z = row; z < row + size; z += times) {
                if (grid.alike(x, z, times)) {
                    made(made, new Skin(grid.cover(x, z), true)).patch(x, z, times, false);
                } else {
                    for (int at = 0; at < times * times; at++) {
                        final int across = x + at % times;
                        final int along = z + at / times;
                        made(made, new Skin(grid.cover(across, along), true)).patch(across, along, 1, false);
                    }
                }
            }
        }
        rim(made, times, true);
        return done(made);
    }

    /** The plainer level as a land's own coarser blocks have it: lit by its few points, each patch in one ground. */
    Map<Skin, Levelled> plain() {
        final Map<Skin, Making> made = new LinkedHashMap<>();
        for (int x = column; x < column + size; x += times) {
            for (int z = row; z < row + size; z += times) {
                made(made, new Skin(grid.broad(x, z, times), false)).patch(x, z, times, false);
            }
        }
        rim(made, times, false);
        return done(made);
    }

    private Making made(final Map<Skin, Making> all, final Skin skin) {
        return all.computeIfAbsent(skin, one -> new Making());
    }

    private Map<Skin, Levelled> done(final Map<Skin, Making> made) {
        final Map<Skin, Levelled> done = new LinkedHashMap<>();
        made.forEach((skin, making) -> done.put(skin, making.done()));
        return done;
    }

    /** What hangs from its four edges, in pieces so many of the finest patches long, each covered as {@code finest}. */
    private void rim(final Map<Skin, Making> all, final int each, final boolean finest) {
        final int last = grid.patches();
        final int right = column + size;
        final int back = row + size;
        for (int at = 0; at < size; at += each) {
            hung(all, new int[] {column + at + each, row, column + at, row}, new Vec3(0, 0, -1), row == 0, finest);
            hung(all, new int[] {column + at, back, column + at + each, back}, new Vec3(0, 0, 1), back == last, finest);
            hung(all, new int[] {column, row + at, column, row + at + each}, new Vec3(-1, 0, 0), column == 0, finest);
            hung(all, new int[] {right, row + at + each, right, row + at}, new Vec3(1, 0, 0), right == last, finest);
        }
    }

    /**
     * What hangs from one piece of an edge, facing {@code out}: at the land's own edge its cut face, of rock, down to
     * its level foot; at any other the skirt, covered and lit as the ground it hangs from, where one is wanted.
     */
    private void hung(final Map<Skin, Making> all, final int[] ends, final Vec3 out, final boolean border,
                      final boolean finest) {
        final int each = Math.abs(ends[0] - ends[2]) + Math.abs(ends[1] - ends[3]);
        if (border) {
            made(all, new Skin(Ground.ROCK, false)).face(ends, out, each == 1, true);
        } else if (skirt > 0) {
            // the patch it hangs from: the one within, beside the nearer of its two ends
            final int x = Math.min(ends[0], ends[2]) - (out.x() > 0 ? each : 0);
            final int z = Math.min(ends[1], ends[3]) - (out.z() > 0 ? each : 0);
            made(all, new Skin(finest ? grid.cover(x, z) : grid.broad(x, z, each), finest)).face(ends, out, each == 1,
                    false);
        }
    }

    /** A mesh being made of patches between points of the land, each point there once. */
    private final class Making {

        private final Map<Long, Integer> met = new HashMap<>();
        private final List<Vec3> points = new ArrayList<>();
        private final List<Vec3> facings = new ArrayList<>();
        private final List<Vec3> ons = new ArrayList<>();
        private final List<Double> lies = new ArrayList<>();
        private final List<Integer> corners = new ArrayList<>();

        /** The patch {@code across} so many of the finest, its points at their own heights where {@code own}. */
        private void patch(final int x, final int z, final int across, final boolean own) {
            final int first = point(x, z, own);
            final int beside = point(x + across, z, own);
            final int opposite = point(x + across, z + across, own);
            final int beyond = point(x, z + across, own);
            corners.addAll(List.of(first, opposite, beside, first, beyond, opposite));
        }

        /** The land there: at its own height, or as it lies on the plainer level. Its patterns go by the plainer one. */
        private int point(final int x, final int z, final boolean own) {
            return met.computeIfAbsent((long) x << Integer.SIZE | z, at -> {
                final double plain = grid.plain(x, z, times);
                return added(new Vec3(grid.x(x), own ? grid.high(x, z) : plain, grid.x(z)), grid.faces(x, z), plain,
                        plain);
            });
        }

        private int added(final Vec3 at, final Vec3 facing, final double lying, final double on) {
            points.add(at);
            facings.add(facing);
            // where on the surface it is: the same at both levels, however far the point has slid
            ons.add(new Vec3(at.x(), at.z(), on));
            lies.add(lying);
            return points.size() - 1;
        }

        /**
         * A face straight down from the edge between two points, as whoever looks at it from outside has them: to the
         * land's foot, facing out; or as far as a skirt hangs, facing as the ground there.
         */
        private void face(final int[] ends, final Vec3 out, final boolean own, final boolean border) {
            final int[] made = new int[4];
            for (int end = 0; end < 2; end++) {
                final int x = ends[2 * end];
                final int z = ends[2 * end + 1];
                final double plain = grid.plain(x, z, times);
                final double high = own ? grid.high(x, z) : plain;
                final Vec3 facing = border ? out : grid.faces(x, z);
                made[end] = added(new Vec3(grid.x(x), high, grid.x(z)), facing, plain, plain);
                made[2 + end] = added(new Vec3(grid.x(x), border ? foot : high - skirt, grid.x(z)), facing, border ? foot
                        : plain - skirt, plain);
            }
            corners.addAll(List.of(made[0], made[2], made[3], made[0], made[3], made[1]));
        }

        private Levelled done() {
            return new Levelled(new Mesh(points, facings, corners, ons), lies);
        }
    }
}
