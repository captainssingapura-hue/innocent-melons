package melons.innocent.frame.truck.model;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/**
 * A form made as a rail is, along the frame, turned a quarter round to lie across it: what was its outer side is ahead,
 * or behind.
 *
 * @param of    the form
 * @param ahead whether its outer side comes to be ahead, its front end on the left; else behind, its front end on the
 *              right
 */
record Across(Mesh of, boolean ahead) {

    Mesh mesh() {
        return new Mesh(turned(of.points()), turned(of.facings()), of.corners());
    }

    private List<Vec3> turned(final List<Vec3> all) {
        return all.stream().map(p -> ahead ? new Vec3(-p.z(), p.y(), p.x()) : new Vec3(p.z(), p.y(), -p.x())).toList();
    }
}
