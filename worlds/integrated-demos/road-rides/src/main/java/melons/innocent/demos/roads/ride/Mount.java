package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import melons.innocent.core.driving.Driven;
import melons.innocent.core.scene.Frame;

/**
 * A machine in a run of several, which the figure may take and leave: what it is called, as the hints over the
 * picture say it; how it is ridden or driven, stepped in the walks' fixed steps; the machine at its last step; how far
 * to its left, in centimetres, one who gets out is set down; and what is told whether anyone is in it.
 *
 * @param name    what it is called
 * @param roaming how it goes
 * @param now     the machine at its last step
 * @param clear   how far to its left one who gets out is set down
 * @param held    told whether anyone is in it from now on, and whether it is heard
 * @param filled  the room it fills
 */
record Mount(String name, Roaming roaming, Supplier<Driven> now, double clear,
            BiConsumer<Boolean, Boolean> held, Filled filled) {

    /** How it lies where it is. */
    Frame lies() {
        return new Lying().frame(now.get());
    }

    /** Where it meets the ground, in centimetres, in the walks' frame. */
    Vec3 at() {
        return new Vec3(now.get().going().at().across(), now.get().going().at().up(), now.get().going().at().along());
    }

    /** Which way it heads, in degrees as a compass goes. */
    double heading() {
        return now.get().going().heading();
    }

    /** How fast it goes, in centimetres a second. */
    double speed() {
        return now.get().going().speed();
    }

    /** Where one who gets out is set down: {@code clear} to its left, a little over where it stands. */
    Vec3 beside(final double over) {
        final double heading = Math.toRadians(heading());
        return at().plus(new Vec3(-Math.cos(heading) * clear, over, Math.sin(heading) * clear));
    }
}
