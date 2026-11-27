package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.flight.Chasing;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.rest.Sight;
import melons.innocent.core.rest.State;

/**
 * A chase camera kept this side of whatever stands between it and the figure it follows. Where something of the
 * world stands on the straight way from the figure's head to where the camera would be, the camera is brought in
 * along that way to a little before it; where nothing does, it is left where it was. What stands between is asked
 * of the core, of the world's own things.
 *
 * @param state the world's things, as they stand
 */
record Unhidden(State state) {

    /** How far this side of what stands between the camera is kept, in centimetres; and half the way, if nearer. */
    private static final double SHORT = 25;
    /** The nearest the camera is ever brought to the head it follows, in centimetres. */
    private static final double LEAST = 10;

    /** {@code chasing}, following a head at {@code head} facing {@code yaw}, brought in where it is hidden. */
    Chasing of(final Chasing chasing, final Vec3 head, final double yaw) {
        // where the camera would be, with nothing to raise it
        final Vec3 eye = chasing.camera(head, yaw, (x, z) -> Double.NEGATIVE_INFINITY).eye();
        final double clear = new Sight(state).clear(new Spot(head.x(), head.y(), head.z()),
                new Spot(eye.x(), eye.y(), eye.z()));
        if (clear >= 1) {
            return chasing;
        }
        final double met = chasing.distance() * clear;
        // never onto the head itself: where the head is in something, the camera stays a little way off it
        return new Chasing(chasing.round(), chasing.down(), Math.max(LEAST, Math.max(met / 2, met - SHORT)));
    }
}
