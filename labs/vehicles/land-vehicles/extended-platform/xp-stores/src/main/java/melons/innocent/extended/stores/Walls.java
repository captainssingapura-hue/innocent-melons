package melons.innocent.extended.stores;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.List;

/**
 * A box of flat sheets, square to the vehicle: its bottom and its four sides, and its top or none.
 *
 * @param foot   the middle of its underside
 * @param across how wide it is outside
 * @param high   how high
 * @param along  how long along the vehicle
 * @param wall   how thick its sheets are
 * @param closed whether it has a top
 */
record Walls(Vec3 foot, double across, double high, double along, double wall, boolean closed) {

    /** Its sheets, each a closed form, no two in one another. */
    List<Mesh> meshes() {
        final Shapes shapes = new Shapes(8);
        final double top = closed ? wall : 0;
        final double side = high - wall - top;
        final double middle = wall + side / 2;
        final List<Mesh> all = new ArrayList<>(List.of(shapes.box(up(wall / 2), across, wall, along)));
        if (closed) {
            all.add(shapes.box(up(high - wall / 2), across, wall, along));
        }
        for (final int way : List.of(1, -1)) {
            all.add(shapes.box(up(middle).plus(new Vec3(way * (across - wall) / 2, 0, 0)), wall, side, along));
            all.add(shapes.box(up(middle).plus(new Vec3(0, 0, way * (along - wall) / 2)), across - 2 * wall, side,
                    wall));
        }
        return all;
    }

    private Vec3 up(final double high) {
        return foot.plus(new Vec3(0, high, 0));
    }
}
