package melons.innocent.parts.core;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * A form seen in the mirror that stands along the vehicle's middle: the left one of a pair, from the right.
 *
 * @param form the form
 */
public record Mirrored(Mesh form) {

    /** It mirrored across the middle, its triangles turned so they still face out. */
    public Mesh mesh() {
        final List<Integer> corners = new ArrayList<>(form.corners().size());
        for (int k = 0; k + 2 < form.corners().size(); k += 3) {
            corners.add(form.corners().get(k));
            corners.add(form.corners().get(k + 2));
            corners.add(form.corners().get(k + 1));
        }
        return new Mesh(flipped(form.points()), flipped(form.facings()), corners, flipped(form.ons()));
    }

    private List<Vec3> flipped(final List<Vec3> all) {
        return all.stream().map(v -> new Vec3(-v.x(), v.y(), v.z())).toList();
    }
}
