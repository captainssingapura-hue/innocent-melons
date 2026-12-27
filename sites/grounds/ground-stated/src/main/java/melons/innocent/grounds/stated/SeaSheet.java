package melons.innocent.grounds.stated;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * The top of a sea standing at one height as a mesh round the land's middle, at that height: squares wherever it
 * reaches, large ones over deep water and as fine as the land was looked at by its shores, where how deep it is shows.
 * It goes on under the shore a little, so its edge is where the land itself comes up through it. No card is asked.
 *
 * @param sea   where it reaches
 * @param level how high it stands, in centimetres over the land's base
 */
record SeaSheet(Sea sea, double level) {

    /** How many of the land's points the largest square is each way. */
    private static final int LARGEST = 32;
    /** Water so deep looks the same however much deeper, centimetres. */
    private static final double DEEP = 3_000;

    /** What a square of it is: no water at all, deep all over, or neither. */
    private enum Kind { DRY, DEEP, MIXED }

    /** It; with nothing in it, where the sea reaches nowhere. */
    Mesh mesh() {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        for (int row = 0; row < sea.rows() - 1; row += LARGEST) {
            for (int column = 0; column < sea.columns() - 1; column += LARGEST) {
                laid(forming, column, row, LARGEST);
            }
        }
        return forming.formed();
    }

    private void laid(final Forming forming, final int column, final int row, final int size) {
        if (column >= sea.columns() - 1 || row >= sea.rows() - 1) {
            return;
        }
        final boolean whole = column + size < sea.columns() && row + size < sea.rows();
        final Kind kind = whole ? kind(column, row, size) : Kind.MIXED;
        if (kind == Kind.DRY) {
            return;
        }
        if (kind == Kind.DEEP || size == 1) {
            final int first = point(forming, column, row);
            point(forming, column + size, row);
            point(forming, column + size, row + size);
            point(forming, column, row + size);
            forming.faced(first, first + 1, first + 2);
            forming.faced(first, first + 2, first + 3);
            return;
        }
        final int half = size / 2;
        for (int child = 0; child < 4; child++) {
            laid(forming, column + child % 2 * half, row + child / 2 * half, half);
        }
    }

    private Kind kind(final int column, final int row, final int size) {
        boolean dry = true;
        boolean deep = true;
        for (int along = row; along <= row + size && (dry || deep); along++) {
            for (int across = column; across <= column + size; across++) {
                final boolean covered = sea.covers(across, along, level);
                dry &= !covered;
                deep &= covered && sea.depth(across, along, level) >= DEEP;
            }
        }
        return dry ? Kind.DRY : deep ? Kind.DEEP : Kind.MIXED;
    }

    private int point(final Forming forming, final int column, final int row) {
        final double across = sea.across(column);
        final double along = sea.along(row);
        return forming.point(new Vec3(across, 0, along), new Vec3(0, 1, 0), new Vec3(across, along, Math.clamp(sea
                .depth(column, row, level), 0, DEEP)));
    }
}
