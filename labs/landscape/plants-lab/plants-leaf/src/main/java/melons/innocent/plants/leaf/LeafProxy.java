package melons.innocent.plants.leaf;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * A leaf's proxy, made from its sheet and nothing else: a flat kite as long and as wide as the blade, at the end of
 * its stalk, two faces to a side. What an engine, or a tree seen from far, takes a leaf for.
 *
 * @param sheet the leaf's sheet
 */
public record LeafProxy(LeafSheet sheet) {

    /** Where along the blade the kite is widest, of its length. */
    private static final double WIDEST = 0.45;

    /** It, as a mesh; a point says where on the leaf it is as a made leaf's does. */
    public Mesh formed() {
        final Forming forming = new Forming(new Vec3(0, sheet.stalk() + sheet.tall() / 2, 0));
        final double[][] corners = {{0, 0}, {sheet.wide() / 2, sheet.tall() * WIDEST}, {0, sheet.tall()},
            {-sheet.wide() / 2, sheet.tall() * WIDEST}};
        for (int side = 0; side < 2; side++) {
            final Vec3 facing = new Vec3(0, 0, side == 0 ? 1 : -1);
            final int[] placed = new int[corners.length];
            for (int corner = 0; corner < corners.length; corner++) {
                placed[corner] = forming.point(new Vec3(corners[corner][0], sheet.stalk() + corners[corner][1], 0),
                        facing, new Vec3(corners[corner][0], corners[corner][1], side));
            }
            forming.faced(placed[0], placed[1], placed[2]);
            forming.faced(placed[0], placed[2], placed[3]);
        }
        return forming.formed();
    }
}
