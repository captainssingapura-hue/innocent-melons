package melons.innocent.parts.panels;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * A block standing out of a panel: as many corners round as {@code corners} has, {@code out} high over what it stands
 * on, its top drawn in on every side by so much of its size.
 *
 * @param corners its foot, right and up from its middle, in centimetres, round it one way or the other
 * @param from    how far out of the plate its foot is
 * @param out     how far its top is over that
 * @param in      how much smaller its top is, of its size
 */
record Block(List<double[]> corners, double from, double out, double in) {

    /** One {@code wide} and {@code high}. */
    Block(final double wide, final double high, final double from, final double out, final double in) {
        this(List.of(new double[] {-wide / 2, -high / 2}, new double[] {wide / 2, -high / 2}, new double[] {wide / 2,
            high / 2}, new double[] {-wide / 2, high / 2}), from, out, in);
    }

    /** Its sides, and then its top; its foot is never seen. */
    List<Facet> facets() {
        final List<Facet> facets = new ArrayList<>();
        final int all = corners.size();
        final List<Vec3> top = corners.stream().map(corner -> at(corner, 1 - in, from + out)).toList();
        for (int one = 0; one < all; one++) {
            final int next = (one + 1) % all;
            final Vec3 foot = at(corners.get(one), 1, from);
            final Vec3 beside = at(corners.get(next), 1, from);
            final Vec3 faces = beside.minus(foot).cross(top.get(one).minus(foot)).unit();
            final Vec3 off = foot.plus(beside).times(0.5);
            facets.add(new Facet(List.of(foot, beside, top.get(next), top.get(one)), faces.dot(new Vec3(off.x(), off
                    .y(), 0)) < 0 ? faces.times(-1) : faces));
        }
        facets.add(new Facet(top, new Vec3(0, 0, -1)));
        return facets;
    }

    private Vec3 at(final double[] corner, final double size, final double out) {
        return new Vec3(corner[0] * size, corner[1] * size, -out);
    }
}
