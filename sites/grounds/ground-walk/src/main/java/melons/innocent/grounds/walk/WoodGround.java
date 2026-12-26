package melons.innocent.grounds.walk;

import com.example.fxsuite.texture.materials.Material;
import com.example.fxsuite.texture.materials.Surfaced;
import com.example.fxsuite.vulkan.bake.Stood;
import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Relief;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * The ground of a cell of a land as it is baked under the cell's trees: a point every five metres, in patches from
 * point to point, each covered as the land is at its middle, twice as finely as the land-cover map tells grounds
 * apart; and as much besides all round as may hide sky from what is in the cell. No card is asked.
 */
final class WoodGround {

    private static final double APART = 500;
    /** How many patches there are across the cell, and besides on each side of it. */
    private static final int ACROSS = (int) (WoodCell.SIZE / APART);
    private static final int BESIDES = 6;
    private static final int POINTS = ACROSS + 2 * BESIDES + 1;
    /** How far about it the ground beyond the cell is had. */
    static final double REACH = BESIDES * APART;

    private final WoodCell cell;
    private final double[] high = new double[POINTS * POINTS];
    private final Ground[] covers = new Ground[(POINTS - 1) * (POINTS - 1)];

    WoodGround(final WoodCell cell) {
        this.cell = cell;
        final Relief land = cell.land();
        for (int point = 0; point < high.length; point++) {
            high[point] = land.high(across(point % POINTS), along(point / POINTS));
        }
        for (int patch = 0; patch < covers.length; patch++) {
            final double x = across(patch % (POINTS - 1)) + APART / 2;
            final double z = along(patch / (POINTS - 1)) + APART / 2;
            covers[patch] = land.cover(x, z, land.high(x, z), facing(x, z).y());
        }
    }

    private double across(final int column) {
        return cell.across() + (column - BESIDES) * APART;
    }

    private double along(final int row) {
        return cell.along() + (row - BESIDES) * APART;
    }

    /** Which way the land faces at a spot, one long. */
    private Vec3 facing(final double x, final double z) {
        final Relief land = cell.land();
        final Spot faces = land.faces(x, z).orElseGet(() -> new Spot((land.high(x - APART / 2, z) - land.high(x + APART
                / 2, z)) / APART, 1, (land.high(x, z - APART / 2) - land.high(x, z + APART / 2)) / APART));
        return new Vec3(faces.across(), faces.up(), faces.along()).unit();
    }

    double least() {
        return Arrays.stream(high).min().orElseThrow();
    }

    double most() {
        return Arrays.stream(high).max().orElseThrow();
    }

    /** It as pieces to be baked, one to each kind of ground there is, each of the surface {@code surfaced} has. */
    List<Stood> pieces(final Surfaced surfaced) {
        final Vec3 from = new Vec3(cell.middle(), least(), cell.beyond());
        final Map<Ground, Forming> formings = new EnumMap<>(Ground.class);
        for (int patch = 0; patch < covers.length; patch++) {
            if (covers[patch] != Ground.NOTHING) {
                patch(formings.computeIfAbsent(covers[patch], ground -> new Forming(new Vec3(0, 0, 0))), from, patch
                        % (POINTS - 1), patch / (POINTS - 1));
            }
        }
        return formings.entrySet().stream().map(one -> {
            final Cover cover = one.getKey().cover();
            return new Stood(surfaced.of((Material) cover.material()), new Vec3(cover.red(), cover.green(), cover
                    .blue()), one.getValue().formed(), new Mat4(from), true);
        }).toList();
    }

    private void patch(final Forming forming, final Vec3 from, final int column, final int row) {
        int first = 0;
        for (int corner = 0; corner < 4; corner++) {
            final int right = column + (corner == 1 || corner == 2 ? 1 : 0);
            final int ahead = row + corner / 2;
            final Vec3 at = new Vec3(across(right), high[ahead * POINTS + right], along(ahead)).minus(from);
            final int point = forming.point(at, facing(across(right), along(ahead)), new Vec3(at.x(), at.z(), at.y()));
            first = corner == 0 ? point : first;
        }
        forming.faced(first, first + 1, first + 2);
        forming.faced(first, first + 2, first + 3);
    }

    /** All it is: how high each point is, and what covers each patch. */
    @Override
    public String toString() {
        return "ground " + Arrays.toString(high) + " under " + Arrays.toString(covers);
    }
}
