package melons.innocent.grounds.winter;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.grounds.core.Relief;
import melons.innocent.plants.walk.Mantle;
import melons.innocent.plants.walk.WoodDrawn;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * The slab a land's bare woods are drawn as, cell by cell: over every square of ten metres with a tree in it, and those
 * about it, a piece of top as high over the land as the highest tree, each point saying how the land lies under it;
 * and a side down to the ground wherever the next square has none. Where a cell's slab goes on into the next cell's,
 * the side between them is a mesh of its own, to be drawn only where the next cell is something else.
 */
final class WinterSlabs {

    static final double CELL = 25_000;
    private static final double SQUARE = 1_000;
    private static final int ACROSS = (int) (CELL / SQUARE);
    /** How many squares past one with a tree the slab goes: for crowns that reach out, and for the shadow of a wood. */
    private static final int PAST = 2;
    /** How far to each side the land is asked for how it lies. */
    private static final double LIES = 1_500;
    /** How far into the ground its sides go. */
    private static final double UNDER = 200;

    /** The four ways out of a square. */
    enum Way {
        EAST(1, 0), WEST(-1, 0), NORTH(0, 1), SOUTH(0, -1);

        private final int column;
        private final int row;

        Way(final int column, final int row) {
            this.column = column;
            this.row = row;
        }

        int column() {
            return column;
        }

        int row() {
            return row;
        }
    }

    /**
     * A cell's slab, about its least corner; its sides toward each next cell that goes on from it; and how high it
     * goes.
     */
    record Slabs(Vec3 corner, Mesh mesh, Map<Way, Mesh> between, double top) {
    }

    private final Relief land;
    private final Mantle mantle;
    private final int columns;
    private final int rows;
    private final boolean[] wooded;
    private final Vec3[] stands;
    private final Vec3[] faces;

    WinterSlabs(final Relief land, final Mantle mantle, final List<WoodDrawn.Planted> planted) {
        this.land = land;
        this.mantle = mantle;
        this.columns = (int) Math.round(land.side() / SQUARE);
        this.rows = (int) Math.round(land.deep() / SQUARE);
        this.wooded = new boolean[columns * rows];
        for (final WoodDrawn.Planted tree : planted) {
            final int column = (int) Math.floor((tree.placed().at(0, 3) + land.side() / 2) / SQUARE);
            final int row = (int) Math.floor((tree.placed().at(2, 3) + land.deep() / 2) / SQUARE);
            for (int one = 0; one < (2 * PAST + 1) * (2 * PAST + 1); one++) {
                final int x = column + one % (2 * PAST + 1) - PAST;
                final int z = row + one / (2 * PAST + 1) - PAST;
                if (x >= 0 && z >= 0 && x < columns && z < rows) {
                    wooded[z * columns + x] = true;
                }
            }
        }
        final int points = (columns + 1) * (rows + 1);
        this.stands = new Vec3[points];
        this.faces = new Vec3[points];
        IntStream.range(0, points).parallel().filter(this::touched).forEach(this::lies);
    }

    private boolean has(final int column, final int row) {
        return column >= 0 && row >= 0 && column < columns && row < rows && wooded[row * columns + column];
    }

    private boolean touched(final int point) {
        final int column = point % (columns + 1);
        final int row = point / (columns + 1);
        return has(column, row) || has(column - 1, row) || has(column, row - 1) || has(column - 1, row - 1);
    }

    private void lies(final int point) {
        final double x = point % (columns + 1) * SQUARE - land.side() / 2;
        final double z = point / (columns + 1) * SQUARE - land.deep() / 2;
        stands[point] = new Vec3(x, land.high(x, z), z);
        faces[point] = new Vec3((land.high(x - LIES, z) - land.high(x + LIES, z)) / (2 * LIES), 1, (land.high(x, z -
                LIES)
                - land.high(x, z + LIES)) / (2 * LIES)).unit();
    }

    /** The slab of the cell so many across and along; nothing, where it has none. */
    java.util.Optional<Slabs> of(final int column, final int row) {
        final Vec3 corner = new Vec3(column * CELL - land.side() / 2, 0, row * CELL - land.deep() / 2);
        final Laying top = new Laying(corner);
        final Map<Way, Laying> between = new EnumMap<>(Way.class);
        for (int square = 0; square < ACROSS * ACROSS; square++) {
            final int x = column * ACROSS + square % ACROSS;
            final int z = row * ACROSS + square / ACROSS;
            if (has(x, z)) {
                top.top(x, z);
                for (final Way way : Way.values()) {
                    final int nextX = x + way.column();
                    final int nextZ = z + way.row();
                    if (!has(nextX, nextZ)) {
                        top.side(x, z, way);
                    } else if (Math.floorDiv(nextX, ACROSS) != column || Math.floorDiv(nextZ, ACROSS) != row) {
                        between.computeIfAbsent(way, any -> new Laying(corner)).side(x, z, way);
                    }
                }
            }
        }
        final Map<Way, Mesh> sides = new EnumMap<>(Way.class);
        between.forEach((way, laying) -> sides.put(way, laying.mesh()));
        return top.points.isEmpty() ? java.util.Optional.empty() : java.util.Optional.of(new Slabs(corner, top.mesh(),
                sides,
                top.points.stream().mapToDouble(Vec3::y).max().orElseThrow()));
    }

    /** Pieces of it put together as one mesh. */
    private final class Laying {

        private final Vec3 corner;
        private final List<Vec3> points = new ArrayList<>();
        private final List<Vec3> facings = new ArrayList<>();
        private final List<Integer> corners = new ArrayList<>();
        private final Map<Integer, Integer> tops = new HashMap<>();

        Laying(final Vec3 corner) {
            this.corner = corner;
        }

        private int added(final int point, final double up) {
            points.add(stands[point].plus(new Vec3(0, up, 0)).minus(corner));
            facings.add(faces[point]);
            return points.size() - 1;
        }

        private int point(final int column, final int row) {
            return row * (columns + 1) + column;
        }

        private void top(final int column, final int row) {
            final int[] four = {point(column, row), point(column + 1, row), point(column + 1, row + 1), point(column,
                    row
                    + 1)};
            for (int one = 0; one < four.length; one++) {
                final int at = four[one];
                four[one] = tops.computeIfAbsent(at, any -> added(at, mantle.thick()));
            }
            faced(four, new Vec3(0, 1, 0));
        }

        private void side(final int column, final int row, final Way way) {
            final int first = point(column + Math.max(0, way.column()), row + Math.max(0, way.row()));
            final int next = point(column + (way.column() == 0 ? 1 : Math.max(0, way.column())), row + (way.row() == 0
                    ? 1
                    : Math.max(0, way.row())));
            faced(new int[] {added(first, -UNDER), added(next, -UNDER), added(next, mantle.thick()), added(first, mantle
                    .thick())}, new Vec3(way.column(), 0, way.row()));
        }

        /** Four corners in a round, as two triangles that face {@code out}. */
        private void faced(final int[] four, final Vec3 out) {
            final Vec3 crossed =
                    points.get(four[1]).minus(points.get(four[0])).cross(points.get(four[2]).minus(points.get(
                    four[0])));
            final boolean right = crossed.dot(out) > 0;
            for (final int which : right ? new int[] {0, 1, 2, 0, 2, 3} : new int[] {0, 2, 1, 0, 3, 2}) {
                corners.add(four[which]);
            }
        }

        private Mesh mesh() {
            return new Mesh(points, facings, corners, points);
        }
    }
}
