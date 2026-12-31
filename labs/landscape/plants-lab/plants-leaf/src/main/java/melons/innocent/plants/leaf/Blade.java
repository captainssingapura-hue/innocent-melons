package melons.innocent.plants.leaf;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * A leaf made to its design, as a mesh: its blade as its outline runs, scaled to its sheet's length and width, bent
 * as its curl says, with an upper side and an underside, on its stalk. In the leaf's own frame, centimetres.
 *
 * <p>Each point says where on the leaf it is: across, how far from the middle rib, to its right more than nothing;
 * up, how far along from the blade's foot, the stalk less than nothing; and third, nothing on the upper side and
 * one on the underside.
 *
 * @param design the design
 */
public record Blade(LeafDesign design) {

    /** How thick a blade is, and how wide its stalk: so much of the blade's length, and no less than so much. */
    private static final double THICK = 0.03;
    private static final double STALK = 0.018;
    private static final double LEAST = 0.12;
    private static final double NEAR = 0.002;

    /** The leaf, {@code fine} points to its edge where it is plainest. */
    public Mesh formed(final int fine) {
        final LeafSheet sheet = design.sheet();
        final Flat flat = design.outline().flat(fine);
        final double across = sheet.wide() / flat.wide();
        final double along = sheet.tall() / flat.reach();
        final Forming forming = new Forming(new Vec3(0, sheet.stalk() + sheet.tall() / 2, 0));
        for (int side = 0; side < 2; side++) {
            final int[] placed = new int[flat.points().size()];
            for (int point = 0; point < placed.length; point++) {
                final double[] at = flat.points().get(point);
                final Vec3 facing = facing(at, across, along).times(side == 0 ? 1 : -1);
                placed[point] = forming.point(where(at, across, along).plus(facing.times(side == 0 ? 0 : THICK)),
                        facing, new Vec3(at[0] * across, at[1] * along, side));
            }
            for (final int[] triangle : flat.triangles()) {
                forming.faced(placed[triangle[0]], placed[triangle[1]], placed[triangle[2]]);
            }
            stalked(forming, side);
        }
        return forming.formed();
    }

    /** Where a point of the flat blade is on the leaf. */
    private Vec3 where(final double[] at, final double across, final double along) {
        return new Vec3(at[0] * across, design.sheet().stalk() + at[1] * along,
                design.curl().lifted(at[0], at[1], at[2]) * design.sheet().tall());
    }

    /** Which way the upper side faces there, from how the bent blade lies a little to each side. */
    private Vec3 facing(final double[] at, final double across, final double along) {
        final Vec3 here = where(at, across, along);
        final double side = at[0] < 0 ? -NEAR : NEAR;
        final Vec3 aside = where(new double[] {at[0] + side, at[1], at[2]}, across, along).minus(here);
        final Vec3 ahead = where(new double[] {at[0], at[1] + NEAR, at[2]}, across, along).minus(here);
        final Vec3 faces = aside.cross(ahead).unit();
        return faces.z() < 0 ? faces.times(-1) : faces;
    }

    /** The stalk, a narrow strip from the twig to the blade's foot, one of its sides. */
    private void stalked(final Forming forming, final int side) {
        final double length = design.sheet().stalk();
        if (length <= 0) {
            return;
        }
        final Vec3 facing = new Vec3(0, 0, side == 0 ? 1 : -1);
        final double back = side == 0 ? 0 : -THICK;
        final int[] corners = new int[4];
        for (int corner = 0; corner < 4; corner++) {
            final double wide = Math.max(LEAST, design.sheet().tall() * STALK);
            final double aside = (corner % 2 == 0 ? -wide : wide) / 2;
            final double up = corner < 2 ? 0 : length;
            corners[corner] = forming.point(new Vec3(aside, up, back), facing, new Vec3(aside, up - length, side));
        }
        forming.faced(corners[0], corners[1], corners[3]);
        forming.faced(corners[0], corners[3], corners[2]);
    }
}
