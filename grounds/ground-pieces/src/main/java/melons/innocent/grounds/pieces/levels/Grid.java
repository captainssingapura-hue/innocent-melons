package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.form.Layers;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Relief;

import java.util.List;
import java.util.stream.IntStream;

/**
 * A square of land had once at every point it is made at: how high each is, which way the land faces there, and what
 * covers each patch between four of them. And how high the land lies at any of them on a plainer level: on the flat
 * triangles of patches so many times as large, whose points are among these, each cut from its first corner to the one
 * opposite as every surface of a land is cut.
 */
final class Grid {

    private static final int FULL = 255;

    private final Relief land;
    private final int patches;
    private final double step;
    private final double edge;
    private final double[] high;
    private final Vec3[] faces;
    private final Ground[] covers;

    Grid(final Relief land) {
        this.land = land;
        this.step = land.apart() / (1 << land.fine());
        this.patches = (int) Math.rint(land.side() / step);
        this.edge = land.side() / 2;
        final int points = patches + 1;
        this.high = IntStream.range(0, points * points).parallel().mapToDouble(at -> land.high(x(at % points), x(at
                / points))).toArray();
        this.faces = IntStream.range(0, points * points).parallel().mapToObj(at -> faces(x(at % points), x(at / points)))
                .toArray(Vec3[]::new);
        this.covers = IntStream.range(0, patches * patches).parallel().mapToObj(at -> broad(at % patches, at / patches,
                1)).toArray(Ground[]::new);
    }

    private Vec3 faces(final double across, final double along) {
        final Spot said = land.faces(across, along).orElseGet(() -> new Spot((land.high(across - step, along) - land
                .high(across + step, along)) / (2 * step), 1, (land.high(across, along - step) - land.high(across, along
                        + step)) / (2 * step)).unit());
        return new Vec3(said.across(), said.up(), said.along());
    }

    /** What covers the patch {@code times} as large whose first corner is a point of this: asked at its middle. */
    Ground broad(final int column, final int row, final int times) {
        final double across = x(column + times / 2.0);
        final double along = x(row + times / 2.0);
        return land.cover(across, along, land.high(across, along), faces(across, along).y());
    }

    /** How many patches it has each way. */
    int patches() {
        return patches;
    }

    /** How far apart its points are, in centimetres. */
    double step() {
        return step;
    }

    /** How far across the land, or along it, the points numbered {@code at} are. */
    double x(final double at) {
        return at * step - edge;
    }

    double high(final int column, final int row) {
        return high[row * (patches + 1) + column];
    }

    Vec3 faces(final int column, final int row) {
        return faces[row * (patches + 1) + column];
    }

    /** What covers the patch between a point and the next each way. */
    Ground cover(final int column, final int row) {
        return covers[row * patches + column];
    }

    /** How high the land is at a point on the level whose patches are {@code times} as large. */
    double plain(final int column, final int row, final int times) {
        final int left = Math.min(column / times * times, patches - times);
        final int back = Math.min(row / times * times, patches - times);
        final double s = (double) (column - left) / times;
        final double t = (double) (row - back) / times;
        final double first = high(left, back);
        final double opposite = high(left + times, back + times);
        if (s >= t) {
            final double beside = high(left + times, back);
            return first + s * (beside - first) + t * (opposite - beside);
        }
        final double beyond = high(left, back + times);
        return first + s * (opposite - beyond) + t * (beyond - first);
    }

    /** Whether one ground covers all of the patch {@code times} as large whose first corner is a point of this. */
    boolean alike(final int column, final int row, final int times) {
        final Ground first = cover(column, row);
        return IntStream.range(0, times * times).allMatch(at -> cover(column + at % times, row + at / times) == first);
    }

    /**
     * Which way it faces at each of its points, as a picture to be worn: a point of the picture to each, its rows from
     * the least along, each of a way's three numbers kept as a half and a half of itself.
     */
    Layers facings() {
        return new Layers(patches + 1, List.of(IntStream.range(0, faces.length).map(at -> 0xff000000 | kept(faces[at]
                .x()) << 16 | kept(faces[at].y()) << 8 | kept(faces[at].z())).toArray()));
    }

    private int kept(final double part) {
        return (int) Math.round(Math.clamp((part + 1) / 2, 0, 1) * FULL);
    }
}
