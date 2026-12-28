package melons.innocent.extended.travel;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.moving.Hinge;
import melons.innocent.parts.moving.Moved;

/**
 * Something held at one place of it and pointing another way than it did: turned the least that does that.
 *
 * @param held where it is held
 * @param was  a place of it, as it was made
 * @param now  a place it points to now
 */
public record Tipped(Vec3 held, Vec3 was, Vec3 now) {

    private static final double NEAR = 1e-9;

    /** Where it has got to. */
    public Moved moved() {
        final Vec3 from = was.minus(held).unit();
        final Vec3 to = now.minus(held).unit();
        final Vec3 about = from.cross(to);
        if (about.length() < NEAR) {
            return new Moved(p -> p);
        }
        final Hinge tip = new Hinge(held, about.unit());
        return new Moved(p -> tip.turned(p, Math.atan2(about.length(), from.dot(to))));
    }
}
