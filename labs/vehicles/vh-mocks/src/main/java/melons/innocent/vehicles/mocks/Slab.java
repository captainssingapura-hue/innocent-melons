package melons.innocent.vehicles.mocks;

import java.util.List;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.form.Mesh;

/**
 * A closed form from one outline to another with as many corners, flat from each side to the like one: a length of a
 * wing. Neither bends in anywhere, and it does not matter which way round they go.
 *
 * @param from one end's corners, in order round it
 * @param to   the other's
 */
record Slab(List<Vec3> from, List<Vec3> to) {

    Slab {
        from = List.copyOf(from);
        to = List.copyOf(to);
    }

    Mesh mesh() {
        final Vec3 middle = middle(from).plus(middle(to)).times(0.5);
        final Faces faces = new Faces();
        final int all = from.size();
        for (int corner = 0; corner < all; corner++) {
            final int next = (corner + 1) % all;
            three(faces, middle, from.get(corner), from.get(next), to.get(next));
            three(faces, middle, from.get(corner), to.get(next), to.get(corner));
        }
        for (int corner = 1; corner + 1 < all; corner++) {
            three(faces, middle, from.getFirst(), from.get(corner), from.get(corner + 1));
            three(faces, middle, to.getFirst(), to.get(corner), to.get(corner + 1));
        }
        return faces.formed();
    }

    /** One face, its corners in the order that has it seen from outside. */
    private void three(final Faces faces, final Vec3 middle, final Vec3 a, final Vec3 b, final Vec3 c) {
        final Vec3 out = b.minus(a).cross(c.minus(a));
        if (out.dot(a.plus(b).plus(c).times(1.0 / 3).minus(middle)) > 0) {
            faces.three(a, b, c);
        } else {
            faces.three(a, c, b);
        }
    }

    private Vec3 middle(final List<Vec3> some) {
        return some.stream().reduce(new Vec3(0, 0, 0), Vec3::plus).times(1.0 / some.size());
    }
}
