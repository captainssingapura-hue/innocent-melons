package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bake.Bake;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Plane;
import melons.innocent.grounds.core.Grown;

import java.util.List;

/**
 * The sheet that wears a cell's bake: a grid of points draped over the cell, each as high as the highest of what was
 * baked about it, so a wood stands over the field beside it and keeps its skyline, and a point with no crown about it
 * is on the ground. It has the squares of the grid that are a wood's ({@link WoodSquares}) and no other. Along its edge
 * it is as high as the crowns there, and a wall hangs from it to under the ground, in the colours of the crowns it
 * hangs from: a picture taken straight down has nothing of a tree's side, and would have the ground beside it drawn up
 * there instead.
 *
 * <p>No point of it is under the land, however coarsely that is drawn from as far off as sheets are: a land's coarser
 * blocks go straight between points further apart, and lie here over and there under the land as it is ({@link
 * Coarser}). No card is asked.
 */
final class WoodSheet {

    /** How far over the land a point on open ground is, so that the two are never drawn through each other. */
    private static final double OVER = 30;
    /** How far under the land a wall ends. */
    private static final double UNDER = 100;
    private static final double DEEP = 1e9;

    private final WoodCell cell;
    private final int across;
    private final double apart;
    private final Vec3 base;
    private final Crowns crowns;
    private final WoodSquares squares;
    private final double[] high;
    private final double[] foot;

    /** The sheet of {@code cell}, {@code across} squares each way, over {@code trees}, wearing {@code bake}. */
    WoodSheet(final WoodCell cell, final int across, final List<Grown> trees, final TreesFormed formed, final Bake bake,
              final Plane view) {
        this.cell = cell;
        this.across = across;
        this.apart = WoodCell.SIZE / across;
        this.base = view.middle();
        this.crowns = new Crowns(cell, view, bake);
        this.squares = new WoodSquares(cell, across, trees, formed, crowns);
        this.high = new double[(across + 1) * (across + 1)];
        this.foot = new double[high.length];
        final Coarser land = new Coarser(cell.land());
        for (int point = 0; point < high.length; point++) {
            final int column = point % (across + 1);
            final int row = point / (across + 1);
            if (squares.touches(column, row)) {
                final double x = cell.across() + column * apart;
                final double z = cell.along() + row * apart;
                final double[] ground = land.span(x, z);
                foot[point] = ground[0] - UNDER;
                high[point] = Math.max(ground[1] + OVER, cell.land().high(x, z) + (squares.inside(column, row) ? crowns
                        .about(column * apart, row * apart, apart / 2).top() : crowns.about(column * apart, row
                                * apart, apart).mean()));
            }
        }
    }

    /** Whether no tree is over any of it, and there is no sheet. */
    boolean empty() {
        return squares.empty();
    }

    /** Where it stands: the middle of the plane its bake was taken through. */
    Vec3 stands() {
        return base;
    }

    /** It as a mesh about that spot, each point saying where in the bake's pictures it is ({@link WoodWorn}). */
    Mesh formed() {
        // whichever way it leans at a point, all of a sheet but its walls faces away from far under it
        final Forming forming = new Forming(new Vec3(0, -DEEP, 0));
        final int[] points = new int[high.length];
        for (int point = 0; point < points.length; point++) {
            final int column = point % (across + 1);
            final int row = point / (across + 1);
            points[point] = squares.touches(column, row) ? forming.point(at(column, row, high), leaning(column, row),
                    new Vec3((double) column / across, 1 - (double) row / across, 0)) : -1;
        }
        for (int row = 0; row < across; row++) {
            for (int column = 0; column < across; column++) {
                if (squares.has(column, row)) {
                    final int first = row * (across + 1) + column;
                    forming.triangle(points[first], points[first + 1], points[first + across + 2]);
                    forming.triangle(points[first], points[first + across + 2], points[first + across + 1]);
                    walls(forming, column, row);
                }
            }
        }
        return forming.formed();
    }

    private Vec3 at(final int column, final int row, final double[] up) {
        return new Vec3(cell.across() + column * apart, up[row * (across + 1) + column], cell.along() + row * apart)
                .minus(base);
    }

    /** Which way the sheet faces at a point, by the points of it on each side. */
    private Vec3 leaning(final int column, final int row) {
        final double here = up(column, row, 0);
        return new Vec3(up(column - 1, row, here) - up(column + 1, row, here), 2 * apart, up(column, row - 1, here)
                - up(column, row + 1, here)).unit();
    }

    /** How high the sheet is at a point; {@code otherwise}, where it has none. */
    private double up(final int column, final int row, final double otherwise) {
        return column >= 0 && row >= 0 && column <= across && row <= across && squares.touches(column, row) ? high[row
                * (across + 1) + column] : otherwise;
    }

    /** The walls of a square along each side of it that has no other beside it. */
    private void walls(final Forming forming, final int column, final int row) {
        if (!squares.has(column, row - 1)) {
            wall(forming, column, row, column + 1, row, new Vec3(0, 0, -1));
        }
        if (!squares.has(column, row + 1)) {
            wall(forming, column, row + 1, column + 1, row + 1, new Vec3(0, 0, 1));
        }
        if (!squares.has(column - 1, row)) {
            wall(forming, column, row, column, row + 1, new Vec3(-1, 0, 0));
        }
        if (!squares.has(column + 1, row)) {
            wall(forming, column + 1, row, column + 1, row + 1, new Vec3(1, 0, 0));
        }
    }

    /** One wall, from a point of the grid to the next, facing {@code out}. */
    private void wall(final Forming forming, final int column, final int row, final int nextColumn, final int nextRow,
                      final Vec3 out) {
        final int one = forming.point(at(column, row, high), out, crown(column, row, 1));
        final int next = forming.point(at(nextColumn, nextRow, high), out, crown(nextColumn, nextRow, 1));
        final int under = forming.point(at(nextColumn, nextRow, foot), out, crown(nextColumn, nextRow, 2));
        final int beneath = forming.point(at(column, row, foot), out, crown(column, row, 2));
        forming.faced(one, next, under);
        forming.faced(one, under, beneath);
    }

    /** Where in the bake the top of the crowns about a point of the edge is, and how far down a wall this is. */
    private Vec3 crown(final int column, final int row, final double down) {
        final Crowns.About about = crowns.about(column * apart, row * apart, apart);
        return new Vec3(about.across(), about.down(), down);
    }
}
