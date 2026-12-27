package melons.innocent.parts.moving;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;

import java.util.function.UnaryOperator;

/**
 * Where something rigid has got to: where each place of it as it was made is now.
 *
 * @param at    where the platform's nought has got to with it
 * @param right the way that was right
 * @param up    the way that was up
 * @param ahead the way that was ahead
 */
public record Moved(Vec3 at, Vec3 right, Vec3 up, Vec3 ahead) {

    /** As {@code moving}, which must be rigid, moves each place. */
    public Moved(final UnaryOperator<Vec3> moving) {
        this(moving.apply(new Vec3(0, 0, 0)),
                moving.apply(new Vec3(1, 0, 0)).minus(moving.apply(new Vec3(0, 0, 0))),
                moving.apply(new Vec3(0, 1, 0)).minus(moving.apply(new Vec3(0, 0, 0))),
                moving.apply(new Vec3(0, 0, 1)).minus(moving.apply(new Vec3(0, 0, 0))));
    }

    /** Not moved at all. */
    public Moved() {
        this(new Vec3(0, 0, 0), new Vec3(1, 0, 0), new Vec3(0, 1, 0), new Vec3(0, 0, 1));
    }

    /** Moved so, and then as {@code next} says. */
    public Moved then(final Moved next) {
        return new Moved(next.of(at), next.turned(right), next.turned(up), next.turned(ahead));
    }

    /** The same on the other side of the middle of what it is of. */
    public Moved mirrored() {
        return new Moved(flipped(at), flipped(right).times(-1), flipped(up), flipped(ahead));
    }

    private Vec3 flipped(final Vec3 v) {
        return new Vec3(-v.x(), v.y(), v.z());
    }

    /** Where {@code p} is now. */
    public Vec3 of(final Vec3 p) {
        return at.plus(turned(p));
    }

    /** The way {@code way} is now. */
    public Vec3 turned(final Vec3 way) {
        return right.times(way.x()).plus(up.times(way.y())).plus(ahead.times(way.z()));
    }

    /** The same, to place a form by. */
    public Mat4 placing() {
        return new Mat4(new double[] {right.x(), up.x(), ahead.x(), at.x(), right.y(), up.y(), ahead.y(), at.y(),
                right.z(), up.z(), ahead.z(), at.z(), 0, 0, 0, 1});
    }
}
