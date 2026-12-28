package melons.innocent.vehicles.mocks;

import com.example.fxsuite.vulkan.form.Cuboid;
import com.example.fxsuite.vulkan.form.Merged;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.List;

/** The plain forms a mock is made of, each where it is in the vehicle's frame, in centimetres. */
record Forms() {

    /** A box between any two corners opposite each other. */
    Mesh box(final Vec3 one, final Vec3 other) {
        final Vec3 size = other.minus(one);
        return moved(new Cuboid(Math.abs(size.x()), Math.abs(size.y()), Math.abs(size.z())).formed(),
                one.plus(other).times(0.5));
    }

    /** {@code mesh} with its own middle at {@code to}. */
    Mesh moved(final Mesh mesh, final Vec3 to) {
        return new Merged(List.of(new Merged.Placed(mesh, new Mat4(to)))).mesh();
    }

    /** A straight bar from one place to another, so {@code thick} each way. */
    Mesh bar(final Vec3 from, final Vec3 to, final double thick) {
        return bar(from, to, thick, thick);
    }

    /** The same, so {@code wide} across the vehicle and so {@code deep} the other way. */
    Mesh bar(final Vec3 from, final Vec3 to, final double wide, final double deep) {
        final Vec3 way = to.minus(from).unit();
        final Vec3 aside = Math.abs(way.x()) > 0.9 ? new Vec3(0, 0, 1) : new Vec3(1, 0, 0);
        final Vec3 other = aside.cross(way).unit().times(deep / 2);
        final Vec3 one = way.cross(other).unit().times(wide / 2);
        return prism(new Vec3[] {from.minus(one).minus(other), from.plus(one).minus(other), from.plus(one).plus(other),
            from.minus(one).plus(other)}, to.minus(from));
    }

    /** A flat pane with those four corners in order round it, so {@code thick}, half of that to either side. */
    Mesh pane(final double thick, final Vec3... corners) {
        final Vec3 out = corners[1].minus(corners[0]).cross(corners[2].minus(corners[0])).unit().times(thick);
        final Vec3[] under = new Vec3[corners.length];
        for (int corner = 0; corner < corners.length; corner++) {
            under[corner] = corners[corner].minus(out.times(0.5));
        }
        return prism(under, out);
    }

    /** What {@code base}, flat and bulging everywhere, passes through going {@code by}. */
    private Mesh prism(final Vec3[] base, final Vec3 by) {
        final boolean out = base[1].minus(base[0]).cross(base[2].minus(base[0])).dot(by) > 0;
        final Faces faces = new Faces();
        final int all = base.length;
        for (int corner = 0; corner < all; corner++) {
            final Vec3 one = base[out ? corner : all - 1 - corner];
            final Vec3 next = base[out ? (corner + 1) % all : (2 * all - 2 - corner) % all];
            faces.four(one, next, next.plus(by), one.plus(by));
        }
        for (int corner = 1; corner + 1 < all; corner++) {
            final Vec3 one = base[out ? corner : corner + 1];
            final Vec3 next = base[out ? corner + 1 : corner];
            faces.three(base[0], next, one);
            faces.three(base[0].plus(by), one.plus(by), next.plus(by));
        }
        return faces.formed();
    }

    /**
     * Some of a ring standing across the vehicle, as a mudguard is over its wheel.
     *
     * @param middle the ring's middle, at the middle of its width
     * @param radius how far in it reaches
     * @param size   how wide it is across, and how thick
     * @param from   where it begins, in degrees round from straight up, ahead of that; less than nothing, behind
     * @param to     where it ends, further round than that
     */
    Mesh guard(final Vec3 middle, final double radius, final double[] size, final double from, final double to) {
        final int pieces = (int) Math.ceil(Math.abs(to - from) / 18);
        final Faces faces = new Faces();
        final double half = size[0] / 2;
        for (int piece = 0; piece < pieces; piece++) {
            final double one = from + (to - from) * piece / pieces;
            final double next = from + (to - from) * (piece + 1) / pieces;
            final Vec3[] in = ends(middle, radius, one, next);
            final Vec3[] out = ends(middle, radius + size[1], one, next);
            final Vec3 aside = new Vec3(half, 0, 0);
            faces.four(out[0].minus(aside), out[1].minus(aside), out[1].plus(aside), out[0].plus(aside));
            faces.four(in[0].plus(aside), in[1].plus(aside), in[1].minus(aside), in[0].minus(aside));
            faces.four(in[0].plus(aside), out[0].plus(aside), out[1].plus(aside), in[1].plus(aside));
            faces.four(in[0].minus(aside), in[1].minus(aside), out[1].minus(aside), out[0].minus(aside));
            if (piece == 0) {
                faces.four(in[0].minus(aside), out[0].minus(aside), out[0].plus(aside), in[0].plus(aside));
            }
            if (piece == pieces - 1) {
                faces.four(in[1].plus(aside), out[1].plus(aside), out[1].minus(aside), in[1].minus(aside));
            }
        }
        return faces.formed();
    }

    private Vec3[] ends(final Vec3 middle, final double radius, final double one, final double next) {
        return new Vec3[] {round(middle, radius, one), round(middle, radius, next)};
    }

    private Vec3 round(final Vec3 middle, final double radius, final double degrees) {
        final double turned = Math.toRadians(degrees);
        return middle.plus(new Vec3(0, radius * Math.cos(turned), radius * Math.sin(turned)));
    }
}
