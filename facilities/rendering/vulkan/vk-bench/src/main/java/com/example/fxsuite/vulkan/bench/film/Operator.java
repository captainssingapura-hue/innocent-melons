package com.example.fxsuite.vulkan.bench.film;

import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;

/**
 * Whoever aims a flown camera: at what the film is of, with room ahead of it in the picture where it goes across; not
 * after its every shake; and never quite still, as nobody is. All of that is as much of the picture whatever the lens.
 *
 * @param shot   the piece it is aimed in
 * @param trace  where what the film is of goes
 * @param weight what the camera is on
 */
record Operator(Shot shot, Trace trace, Weight weight) {

    private static final double METRE = 100;
    /** For how long before and after a moment where it is counts, in seconds, and how far apart that is looked at. */
    private static final double STEADY = 0.4;
    private static final double LOOKED = 0.1;
    /** How much room it is given ahead, at most, as a share of how high the picture is; and how fast it goes then. */
    private static final double ROOM = 0.16;
    private static final double FAST = 600;
    private static final double WANDERS = 0.012;

    /** What is seen from {@code eye}, {@code at} seconds on, what the film is of being {@code middle}. */
    Camera camera(final double at, final Vec3 eye, final Vec3 middle) {
        final double field = shot.number("fov", 48);
        final Vec3 steady = middle.plus(steady(at).minus(trace.middle(at)));
        final Camera straight = shot.looking(eye, steady, field);
        final double high = 2 * steady.minus(eye).length() * Math.tan(Math.toRadians(field) / 2);
        final double goes = trace.middle(at + 1).minus(trace.middle(at - 1)).times(0.5).dot(straight.right());
        final double room = Math.clamp(0.4 - shot.number("large", 0) * METRE / high / 4, 0, ROOM);
        final double across = room * Math.clamp(goes / FAST, -1, 1) + wandered(at, 0) + trembled(at, 0);
        final double up = wandered(at, 2) / 2 + trembled(at, 1);
        return shot.looking(eye, steady.plus(straight.right().times(across * high)).plus(straight.up().times(up
                * high)), field);
    }

    private Vec3 steady(final double at) {
        Vec3 sum = new Vec3(0, 0, 0);
        int all = 0;
        for (double near = -STEADY; near < STEADY + LOOKED / 2; near += LOOKED) {
            sum = sum.plus(trace.middle(at + near));
            all++;
        }
        return sum.times(1.0 / all);
    }

    /** Slowly this way and that, as a hand does; no two ways alike that are {@code other}. */
    private double wandered(final double at, final double other) {
        return WANDERS * (Math.sin(0.83 * at + other) + 0.6 * Math.sin(1.91 * at + 2.3 * other + 1)
                + 0.3 * Math.sin(3.7 * at + 4.1 * other));
    }

    private double trembled(final double at, final double other) {
        return weight.trembles() * (Math.sin(31 * at + 1.7 * other) + 0.7 * Math.sin(47 * at + 2.9 * other)) / 2;
    }
}
