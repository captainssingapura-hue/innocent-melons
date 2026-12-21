package melons.innocent.figures.walked;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/**
 * How far a spot is from a figure's surface, made of meshes: the least distance to any of its triangles; and whether
 * it is outside it, on the side its nearest triangle faces.
 *
 * @param meshes the surface
 */
record Nearest(List<Mesh> meshes) {

    /** How far {@code at} is from the nearest of the surface's triangles. */
    double distance(final Vec3 at) {
        return closest(at).minus(at).length();
    }

    /** Whether {@code at} is on the outer side of the triangle nearest it. */
    boolean outside(final Vec3 at) {
        double least = Double.MAX_VALUE;
        boolean out = false;
        for (final Mesh mesh : meshes) {
            for (int t = 0; t < mesh.triangles(); t++) {
                final Vec3 near = onTriangle(at, mesh.corner(t, 0), mesh.corner(t, 1), mesh.corner(t, 2));
                final double far = near.minus(at).length();
                if (far < least) {
                    least = far;
                    out = at.minus(near).dot(mesh.crossed(t)) > 0;
                }
            }
        }
        return out;
    }

    private Vec3 closest(final Vec3 at) {
        double least = Double.MAX_VALUE;
        Vec3 best = at;
        for (final Mesh mesh : meshes) {
            for (int t = 0; t < mesh.triangles(); t++) {
                final Vec3 near = onTriangle(at, mesh.corner(t, 0), mesh.corner(t, 1), mesh.corner(t, 2));
                final double far = near.minus(at).length();
                if (far < least) {
                    least = far;
                    best = near;
                }
            }
        }
        return best;
    }

    /** The point of the triangle {@code a}, {@code b}, {@code c} nearest {@code p}, as Ericson's book finds it. */
    private Vec3 onTriangle(final Vec3 p, final Vec3 a, final Vec3 b, final Vec3 c) {
        final Vec3 ab = b.minus(a);
        final Vec3 ac = c.minus(a);
        final Vec3 ap = p.minus(a);
        final double d1 = ab.dot(ap);
        final double d2 = ac.dot(ap);
        if (d1 <= 0 && d2 <= 0) {
            return a;
        }
        final Vec3 bp = p.minus(b);
        final double d3 = ab.dot(bp);
        final double d4 = ac.dot(bp);
        if (d3 >= 0 && d4 <= d3) {
            return b;
        }
        final double vc = d1 * d4 - d3 * d2;
        if (vc <= 0 && d1 >= 0 && d3 <= 0) {
            return a.plus(ab.times(d1 / (d1 - d3)));
        }
        final Vec3 cp = p.minus(c);
        final double d5 = ab.dot(cp);
        final double d6 = ac.dot(cp);
        if (d6 >= 0 && d5 <= d6) {
            return c;
        }
        final double vb = d5 * d2 - d1 * d6;
        if (vb <= 0 && d2 >= 0 && d6 <= 0) {
            return a.plus(ac.times(d2 / (d2 - d6)));
        }
        final double va = d3 * d6 - d5 * d4;
        if (va <= 0 && d4 - d3 >= 0 && d5 - d6 >= 0) {
            return b.plus(c.minus(b).times((d4 - d3) / ((d4 - d3) + (d5 - d6))));
        }
        final double denom = 1 / (va + vb + vc);
        return a.plus(ab.times(vb * denom)).plus(ac.times(vc * denom));
    }
}
