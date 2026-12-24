package melons.innocent.extended.travel;

import com.example.fxsuite.vulkan.space.Vec3;

import java.util.OptionalDouble;

/**
 * A line something turns about.
 *
 * @param at  a place on it
 * @param way the way it runs, one long
 */
public record Hinge(Vec3 at, Vec3 way) {

    /** {@code p}, turned {@code angle} about it. */
    public Vec3 turned(final Vec3 p, final double angle) {
        final Vec3 off = p.minus(at);
        final Vec3 along = way.times(off.dot(way));
        final Vec3 out = off.minus(along);
        return at.plus(along).plus(out.times(Math.cos(angle))).plus(way.cross(out).times(Math.sin(angle)));
    }

    /** The least turn about it that brings {@code p} to {@code length} from {@code from}; none, if no turn does. */
    public OptionalDouble reaching(final Vec3 p, final Vec3 from, final double length) {
        final Vec3 off = p.minus(at);
        final Vec3 along = way.times(off.dot(way));
        final Vec3 out = off.minus(along);
        final Vec3 centre = at.plus(along).minus(from);
        final double a = 2 * centre.dot(out);
        final double b = 2 * centre.dot(way.cross(out));
        final double c = length * length - centre.dot(centre) - out.dot(out);
        final double most = Math.hypot(a, b);
        if (Math.abs(c) > most) {
            return OptionalDouble.empty();
        }
        final double middle = Math.atan2(b, a);
        final double apart = Math.acos(c / most);
        final double one = Math.IEEEremainder(middle + apart, 2 * Math.PI);
        final double other = Math.IEEEremainder(middle - apart, 2 * Math.PI);
        return OptionalDouble.of(Math.abs(one) < Math.abs(other) ? one : other);
    }
}
