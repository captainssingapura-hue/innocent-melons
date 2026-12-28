package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Forming;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;

/**
 * Whatever is round about a line, as a tyre, a lamp and a chimney are: an outline turned about it.
 *
 * @param about   which way the line goes
 * @param outline its corners, each how far out from the line and how far along it; what it bounds is to the left of
 *                the way they go, seen with the way along up and the way out to the right
 */
record Turned(About about, double[]... outline) {

    private static final int SIDES = 24;

    /** Which way it lies. */
    enum About { ACROSS, UP, ALONG }

    /** A plain drum, its middle at the middle of its frame. */
    Turned(final About about, final double radius, final double length) {
        this(about, new double[] {0, -length / 2}, new double[] {radius, -length / 2}, new double[] {radius,
            length / 2}, new double[] {0, length / 2});
    }

    Mesh mesh() {
        final Forming forming = new Forming(new Vec3(0, 0, 0));
        for (int corner = 0; corner + 1 < outline.length; corner++) {
            band(forming, outline[corner], outline[corner + 1]);
        }
        return forming.formed();
    }

    private void band(final Forming forming, final double[] from, final double[] to) {
        for (int side = 0; side <= SIDES; side++) {
            final double round = 2 * Math.PI * side / SIDES;
            final Vec3 facing = at(to[1] - from[1], round, from[0] - to[0]);
            final int point = forming.point(at(from[0], round, from[1]), facing);
            forming.point(at(to[0], round, to[1]), facing);
            if (side > 0) {
                forming.faced(point - 2, point - 1, point);
                forming.faced(point - 1, point, point + 1);
            }
        }
    }

    private Vec3 at(final double out, final double round, final double along) {
        final double one = out * Math.cos(round);
        final double other = out * Math.sin(round);
        return switch (about) {
            case ACROSS -> new Vec3(along, one, other);
            case UP -> new Vec3(one, along, other);
            case ALONG -> new Vec3(one, other, along);
        };
    }
}
