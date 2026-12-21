package melons.innocent.demos.aotai.ride;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.driving.Lie;
import melons.innocent.core.driving.balance.Balanced;

/**
 * A camera behind the motorcycle that follows where it goes and not where it points: set on the road itself so far
 * back along it, half as far aside as the machine is, so high over the road there, and looking at the machine. So it
 * swings with the road and not with each turn of the bars, stays over the deck on a spiral and within a tunnel.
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

    /** The camera on {@code now}, which is drawn at {@code at}. */
    Camera camera(final Balanced now, final Vec3 at) {
        final Lie there = now.course().at(Math.max(0, now.own().along() - back));
        final double aside = now.own().aside() / 2;
        final Vec3 eye = new Vec3(there.x(aside), there.up(aside) + high, there.z(aside)).times(CM);
        final Vec3 ahead = at.plus(new Vec3(0, LOOKED * CM, 0)).minus(eye).unit();
        final Vec3 right = new Vec3(0, 1, 0).cross(ahead).unit();
        return new Camera(eye, right, ahead.cross(right), ahead, FIELD, NEAR);
    }
}
