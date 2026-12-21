package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

/**
 * A camera behind the motorcycle that follows where it has gone and not where it points: over where that was so far
 * back, so high over the road there, and looking at the machine. So it comes round a bend or through a junction as the
 * machine did, stays over the deck on a spiral and within a tunnel, and does not swing with each turn of the bars.
 *
 * @param back how far back along the road it is, in metres
 * @param high how high over the road it is
 */
record Behind(double back, double high) {

    private static final double CM = 100;
    private static final double LOOKED = 1.0;
    private static final double FIELD = 55;
    private static final double NEAR = 10;

    Behind() {
        this(7, 2.2);
    }

    /** Nearer or further by so many turns of the wheel. */
    Behind scrolled(final double turns) {
        return new Behind(Math.clamp(back * Math.pow(1.15, -turns), 3, 40), Math.clamp(high * Math.pow(1.15, -turns),
                1.5, 12));
    }

    /** The camera on the motorcycle that is drawn at {@code at}, come there along {@code trail}. */
    Camera camera(final Trail trail, final Vec3 at) {
        final Vec3 eye = trail.back(at, back * CM).plus(new Vec3(0, high * CM, 0));
        final Vec3 ahead = at.plus(new Vec3(0, LOOKED * CM, 0)).minus(eye).unit();
        final Vec3 right = new Vec3(0, 1, 0).cross(ahead).unit();
        return new Camera(eye, right, ahead.cross(right), ahead, FIELD, NEAR);
    }
}
