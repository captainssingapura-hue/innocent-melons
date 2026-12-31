package melons.innocent.demos.roads.ride;

import com.example.fxsuite.vulkan.bench.Roaming;
import com.example.fxsuite.vulkan.space.Vec3;
import java.util.function.BiConsumer;
import java.util.function.Supplier;
import melons.innocent.core.driving.Driven;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Umbrella;

/**
 * A machine on a road in a run of several ({@link Mount}), which the figure may take and leave: what it is called, as
 * the hints over the
 * picture say it; how it is ridden or driven, stepped in the walks' fixed steps; the machine at its last step; how far
 * to its left, in centimetres, one who gets out is set down; and what is told whether anyone is in it.
 *
 * @param name    what it is called
 * @param roaming how it goes
 * @param now     the machine at its last step
 * @param clear   how far to its left one who gets out is set down
 * @param taken   told whether anyone is in it from now on, and whether it is heard
 * @param filled  the room it fills
 */
record RoadMount(String name, Roaming roaming, Supplier<Driven> now, double clear,
            BiConsumer<Boolean, Boolean> taken, Filled filled) implements Mount {

    /** How near its middle the figure takes it from, across and up, in centimetres. */
    private static final double REACH = 300;
    private static final double OVER = 250;

    /** How it lies where it is. */
    @Override
    public Frame lies() {
        return new Lying().frame(now.get());
    }

    /** Where it meets the ground, in centimetres, in the walks' frame. */
    @Override
    public Vec3 at() {
        return new Vec3(now.get().going().at().across(), now.get().going().at().up(), now.get().going().at().along());
    }

    /** Which way it heads, in degrees as a compass goes. */
    @Override
    public double heading() {
        return now.get().going().heading();
    }

    /** How fast it goes, in centimetres a second. */
    @Override
    public double speed() {
        return now.get().going().speed();
    }

    /** Where one who gets out is set down: {@code clear} to its left, a little over where it stands. */
    @Override
    public Vec3 beside(final double over) {
        final double heading = Math.toRadians(heading());
        return at().plus(new Vec3(-Math.cos(heading) * clear, over, Math.sin(heading) * clear));
    }

    @Override
    public double off(final Vec3 feet) {
        final double off = Math.hypot(at().x() - feet.x(), at().z() - feet.z());
        return off <= REACH && Math.abs(at().y() - feet.y()) <= OVER ? off : Double.POSITIVE_INFINITY;
    }

    @Override
    public void held(final boolean in, final boolean heard) {
        taken.accept(in, heard);
    }

    @Override
    public Umbrella standing() {
        return filled.standing();
    }
}
