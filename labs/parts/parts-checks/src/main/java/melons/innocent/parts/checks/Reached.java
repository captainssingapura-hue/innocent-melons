package melons.innocent.parts.checks;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * How far a place is from the nearest of a form's surface.
 *
 * @param mesh the form
 */
public record Reached(Mesh mesh) {

    public double from(final Vec3 place) {
        double least = Double.POSITIVE_INFINITY;
        for (int t = 0; t < mesh.triangles(); t++) {
            least = Math.min(least, nearest(place, mesh.corner(t, 0), mesh.corner(t, 1), mesh.corner(t, 2)));
        }
        return least;
    }

    private double nearest(final Vec3 place, final Vec3 a, final Vec3 b, final Vec3 c) {
        final Vec3 across = b.minus(a).cross(c.minus(a));
        double least = Math.min(edge(place, a, b), Math.min(edge(place, b, c), edge(place, c, a)));
        if (across.length() > 1e-12) {
            final Vec3 out = across.unit();
            final double off = place.minus(a).dot(out);
            final Vec3 on = place.minus(out.times(off));
            if (inside(on, a, b, out) && inside(on, b, c, out) && inside(on, c, a, out)) {
                least = Math.min(least, Math.abs(off));
            }
        }
        return least;
    }

    private boolean inside(final Vec3 on, final Vec3 a, final Vec3 b, final Vec3 out) {
        return b.minus(a).cross(on.minus(a)).dot(out) >= 0;
    }

    private double edge(final Vec3 place, final Vec3 a, final Vec3 b) {
        final Vec3 way = b.minus(a);
        final double square = way.dot(way);
        final double share = square < 1e-18 ? 0 : Math.clamp(place.minus(a).dot(way) / square, 0, 1);
        return place.minus(a.plus(way.times(share))).length();
    }
}
