package melons.innocent.grounds.walk;

import com.example.fxsuite.vulkan.bake.Bake;
import com.example.fxsuite.vulkan.term.Fact;
import com.example.fxsuite.vulkan.term.Share;
import com.example.fxsuite.vulkan.view.Plane;

import java.util.Arrays;

/** How high what was baked of a cell stands over the land, point by point of the bake, and where of it is a crown. */
final class Crowns {

    /** What stands less over the land than this, in centimetres, is ground and what a tree's foot is among. */
    private static final double LEAST = 250;
    /** Of what stands about a spot, how much is passed over for the highest of it to be had. */
    private static final double PASSED = 0.75;

    /**
     * What stands within so far of a spot.
     *
     * @param covered how much of it is a crown's, of one
     * @param mean    how high over the land the crowns are, on the mean; nothing, where there is none
     * @param top     how high over the land the highest quarter of it is, on the mean
     * @param across  where the very highest of it is, across the bake from its left
     * @param down    and down it from its top
     */
    record About(double covered, double mean, double top, double across, double down) {
    }

    private final int size;
    private final double point;
    private final double[] over;

    /** What {@code bake}, taken of {@code cell} through {@code view}, has. */
    Crowns(final WoodCell cell, final Plane view, final Bake bake) {
        this.size = bake.width();
        this.point = WoodCell.SIZE / size;
        final int[] relief = bake.picture(Fact.RELIEF);
        this.over = new double[relief.length];
        for (int one = 0; one < over.length; one++) {
            over[one] = view.middle().y() + view.high(Share.HEIGHT.of(relief[one])) - cell.land().high(cell.across()
                    + (one % size + 0.5) * point, cell.along() + WoodCell.SIZE - (one / size + 0.5) * point);
        }
    }

    /** What stands within {@code far} of a spot so far from the cell's least corner, across and along. */
    About about(final double x, final double z, final double far) {
        final int left = Math.clamp(Math.round((x - far) / point), 0, size - 1);
        final int right = Math.clamp(Math.round((x + far) / point), left + 1, size);
        final int top = Math.clamp(Math.round((WoodCell.SIZE - z - far) / point), 0, size - 1);
        final int foot = Math.clamp(Math.round((WoodCell.SIZE - z + far) / point), top + 1, size);
        final double[] all = new double[(right - left) * (foot - top)];
        int many = 0;
        int highest = top * size + left;
        int crowns = 0;
        double sum = 0;
        for (int row = top; row < foot; row++) {
            for (int one = row * size + left; one < row * size + right; one++) {
                all[many++] = over[one];
                highest = over[one] > over[highest] ? one : highest;
                crowns += over[one] > LEAST ? 1 : 0;
                sum += over[one] > LEAST ? over[one] : 0;
            }
        }
        Arrays.sort(all);
        return new About((double) crowns / many, crowns == 0 ? 0 : sum / crowns, Arrays.stream(all, (int) (PASSED
                * many), many).average().orElseThrow(), (highest % size + 0.5) / size, (highest / size + 0.5) / size);
    }
}
