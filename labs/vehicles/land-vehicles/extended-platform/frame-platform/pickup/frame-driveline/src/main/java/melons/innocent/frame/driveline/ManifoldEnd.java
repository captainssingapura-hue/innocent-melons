package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Flange;

/**
 * Where in a frame an exhaust manifold ends behind the engine, and the pipe down from it is bolted on.
 *
 * @param out   how far out its middle is
 * @param up    how high over the bottom of the rails' straight middle
 * @param along how far ahead of the front axle; behind it less than nought
 * @param way   the way the pipe down leaves it
 */
record ManifoldEnd(double out, double up, double along, Vec3 way) {

    /** It, {@code side} of the middle, one or less than nought, that bottom {@code ground} over the ground. */
    Flange flange(final double side, final double ground) {
        return new Flange(new Vec3(side * out, ground + up, along), way.unit());
    }
}
