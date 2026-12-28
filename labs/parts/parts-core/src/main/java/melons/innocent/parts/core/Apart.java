package melons.innocent.parts.core;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * How far apart two forms are, at the least: from every corner of each to the other's skin, and from
 * every edge of each to the other's. What is in boxes further apart than the least yet found is not looked at.
 *
 * @param one   the one
 * @param other the other, in the same frame
 */
public record Apart(Mesh one, Mesh other) {

    public double least() {
        final List<Boxed> ones = boxed(one);
        final List<Boxed> others = boxed(other);
        return edges(ones, others, from(other, one, ones, from(one, other, others, Double.MAX_VALUE)));
    }

    /** The box a triangle, or a point, is in. */
    private record Boxed(Vec3 low, Vec3 high) {

        double from(final Boxed other) {
            return new Vec3(between(low.x(), high.x(), other.low.x(), other.high.x()), between(low.y(), high.y(),
                    other.low.y(), other.high.y()), between(low.z(), high.z(), other.low.z(), other.high.z()))
                    .length();
        }

        private double between(final double low, final double high, final double from, final double to) {
            return Math.max(0, Math.max(from - high, low - to));
        }
    }

    private List<Boxed> boxed(final Mesh mesh) {
        final List<Boxed> all = new ArrayList<>();
        for (int t = 0; t < mesh.triangles(); t++) {
            final Vec3 a = mesh.corner(t, 0);
            final Vec3 b = mesh.corner(t, 1);
            final Vec3 c = mesh.corner(t, 2);
            all.add(new Boxed(new Vec3(Math.min(a.x(), Math.min(b.x(), c.x())), Math.min(a.y(), Math.min(b.y(), c.y())),
                    Math.min(a.z(), Math.min(b.z(), c.z()))), new Vec3(Math.max(a.x(), Math.max(b.x(), c.x())),
                    Math.max(a.y(), Math.max(b.y(), c.y())), Math.max(a.z(), Math.max(b.z(), c.z())))));
        }
        return all;
    }

    private double edges(final List<Boxed> ones, final List<Boxed> others, final double found) {
        double least = found;
        for (int t = 0; t < one.triangles(); t++) {
            for (int s = 0; s < other.triangles(); s++) {
                for (int k = 0; k < 9 && ones.get(t).from(others.get(s)) < least; k++) {
                    least = Math.min(least, between(one.corner(t, k / 3), one.corner(t, (k / 3 + 1) % 3),
                            other.corner(s, k % 3), other.corner(s, (k % 3 + 1) % 3)));
                }
            }
        }
        return least;
    }

    /** Between two edges that pass each other; nothing said of any others. */
    private double between(final Vec3 a, final Vec3 b, final Vec3 c, final Vec3 d) {
        final Vec3 one = b.minus(a);
        final Vec3 two = d.minus(c);
        final Vec3 square = one.cross(two);
        final double size = square.dot(square);
        if (size < 1e-9) {
            return Double.MAX_VALUE;
        }
        final Vec3 gap = c.minus(a);
        final double s = gap.cross(two).dot(square) / size;
        final double u = gap.cross(one).dot(square) / size;
        return s < 0 || s > 1 || u < 0 || u > 1 ? Double.MAX_VALUE : Math.abs(gap.dot(square)) / Math.sqrt(size);
    }

    private double from(final Mesh points, final Mesh skin, final List<Boxed> boxes, final double found) {
        double least = found;
        for (final Vec3 p : points.points()) {
            final Boxed at = new Boxed(p, p);
            for (int t = 0; t < skin.triangles(); t++) {
                if (at.from(boxes.get(t)) < least) {
                    least = Math.min(least, to(p, skin.corner(t, 0), skin.corner(t, 1), skin.corner(t, 2)));
                }
            }
        }
        return least;
    }

    /** From {@code p} to a triangle. */
    private double to(final Vec3 p, final Vec3 a, final Vec3 b, final Vec3 c) {
        final Vec3 square = b.minus(a).cross(c.minus(a));
        if (square.length() > 1e-9) {
            final Vec3 way = square.unit();
            final double off = p.minus(a).dot(way);
            final Vec3 on = p.minus(way.times(off));
            if (left(way, a, b, on) && left(way, b, c, on) && left(way, c, a, on)) {
                return Math.abs(off);
            }
        }
        return Math.min(edge(p, a, b), Math.min(edge(p, b, c), edge(p, c, a)));
    }

    private boolean left(final Vec3 way, final Vec3 a, final Vec3 b, final Vec3 p) {
        return b.minus(a).cross(p.minus(a)).dot(way) >= 0;
    }

    private double edge(final Vec3 p, final Vec3 a, final Vec3 b) {
        final Vec3 way = b.minus(a);
        final double long2 = way.dot(way);
        final double share = long2 < 1e-18 ? 0 : Math.clamp(p.minus(a).dot(way) / long2, 0, 1);
        return p.minus(a.plus(way.times(share))).length();
    }
}
