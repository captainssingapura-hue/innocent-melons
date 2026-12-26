package melons.innocent.grounds.pieces.levels;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import com.example.fxsuite.vulkan.view.TrueSize;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.stream.IntStream;

/**
 * How far the points of a land move on a game's window as the eye goes a step and for no other reason than that their
 * level changes, by a circle: worked out from the land alone, with no card and no picture, for every point that is ahead
 * of the eye, though something may stand before it.
 */
record Shifted(Grid grid, Setting setting) {

    private static final int SIZE = 32;

    /** The furthest any point moves in the one step, in pixels of a window 2,080 tall; sliding, or at once. */
    double most(final Camera before, final Camera now, final boolean slides) {
        final int points = grid.patches() + 1;
        final double size = new TrueSize().pixels(1, 1);
        return IntStream.range(0, points * points).parallel().mapToDouble(at -> {
            final int column = at % points;
            final int row = at / points;
            final Vec3 own = new Vec3(grid.x(column), grid.high(column, row), grid.x(row));
            final Vec3 from = own.minus(now.eye());
            if (from.dot(now.ahead()) < 0.7 * from.length() || from.length() > setting.band().ends() + 5_000) {
                return 0;
            }
            final double less = Math.abs(own.y() - grid.plain(column, row, setting.ratio()));
            final double share = Math.abs(share(own, column, row, now, slides) - share(own, column, row, before,
                    slides));
            return less * share / from.length() * size;
        }).max().orElseThrow();
    }

    private double share(final Vec3 own, final int column, final int row, final Camera eye, final boolean slides) {
        final Band band = setting.band();
        if (!slides) {
            return new Round().reaches(box(column, row), eye.eye(), eye.ahead(), band) ? 1 : 0;
        }
        final double evenly = Math.clamp((band.ends() - own.minus(eye.eye()).length()) / (band.ends() - 100 * band
                .start()), 0, 1);
        return band.eased() ? evenly * evenly * (3 - 2 * evenly) : evenly;
    }

    /** The square of land a point is of, taken to be as high throughout as the point: near enough for which changes. */
    private Bounds box(final int column, final int row) {
        final int left = Math.min(column / SIZE * SIZE, grid.patches() - SIZE);
        final int back = Math.min(row / SIZE * SIZE, grid.patches() - SIZE);
        final double high = grid.high(left + SIZE / 2, back + SIZE / 2);
        return new Bounds(new Spot(grid.x(left), high, grid.x(back)), new Spot(grid.x(left + SIZE), high, grid.x(back
                + SIZE)));
    }
}
