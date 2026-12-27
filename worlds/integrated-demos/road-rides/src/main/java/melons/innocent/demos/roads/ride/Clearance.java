package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.Map;
import melons.innocent.glm.motorcycle.BikeFigures;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.PartAt;

/**
 * How far the GLM motorcycle leans before anything but its tyres touches the ground, found as its bench finds it:
 * leaned on its tyres' crowns, a little further each time, until one of its parts reaches under the ground; the less of
 * either way.
 *
 * @param built   it, put together and stood on the ground
 * @param figures where its parts lie
 */
record Clearance(Assembled built, BikeFigures figures) {

    private static final double MOST = 60;
    private static final double STEP = 0.25;

    /** How far it leans, the less of either way, in radians. */
    double leans() {
        return Math.toRadians(Math.min(first(-1), first(1)));
    }

    private double first(final int side) {
        double lean = 0;
        while (lean < MOST && !touches(side * (lean + STEP))) {
            lean += STEP;
        }
        return lean;
    }

    private boolean touches(final double degrees) {
        final Mat4 m = new Turned(new Vec3(1, 0, 0), degrees).matrix(new Vec3(0, BikeFigures.REAR.wide() / 2,
                figures.centre()));
        for (final Map.Entry<PartAt, Vec3> e : built.placed().entrySet()) {
            if (!e.getKey().part().name().contains("tyre")) {
                for (final Vec3 p : e.getKey().shape().form().points()) {
                    final Vec3 at = p.plus(e.getValue());
                    if (m.at(1, 0) * at.x() + m.at(1, 1) * at.y() + m.at(1, 2) * at.z() + m.at(1, 3) < 0) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
