package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.vulkan.bench.subject.Courier;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.scene.Frame;

import java.util.List;

/**
 * The robot dog at rest, as a dog rests. Seated, on its haunches: its rear down at its place, its back sloping up to
 * its shoulders, its forefeet set down before it and its hind feet under it. Lying, on its belly along its place, its
 * four feet tucked beside it. Its arms are folded either way.
 *
 * @param rested how and where it rests
 * @param size   how big it is, of full size
 */
record HoundRested(Rested rested, double size) {

    /** How far its back slopes seated, in degrees; how high its hips are over its place then, and lying. */
    private static final double SLOPES = 35;
    private static final double HAUNCH = 12;
    private static final double BELLY = 13;
    /** A hound's own measures, which its parts are made by: its hips' height, half its length, half its breadth. */
    private static final double HIPS = 45;
    private static final double HALF = 35;
    private static final double ASIDE = 14;

    private Hound.Stood stood() {
        final Frame frame = rested.at().get();
        final Vec3 right = rested.way(frame, 1, 0, 0);
        if (rested.lying()) {
            final Vec3 up = rested.way(frame, 0, 1, 0);
            final Vec3 forward = rested.way(frame, 0, 0, 1);
            return new Hound.Stood(rested.world(frame, 0, (BELLY - HIPS) * size, 0), right, up, forward, List.of(
                    foot(frame, -1, HALF - 6), foot(frame, 1, HALF - 6), foot(frame, -1, -HALF - 6), foot(frame, 1,
                            -HALF - 6)), 0, 0);
        }
        final double slopes = Math.toRadians(SLOPES);
        final Vec3 forward = rested.way(frame, 0, Math.sin(slopes), Math.cos(slopes));
        final Vec3 up = rested.way(frame, 0, Math.cos(slopes), -Math.sin(slopes));
        // its rear hips so far over its place, and its middle where that puts it
        final Vec3 middle = rested.world(frame, 0, HAUNCH * size, 0).minus(up.times(HIPS * size)).plus(forward.times(
                HALF * size));
        final double fore = 2 * HALF * Math.cos(slopes);
        return new Hound.Stood(middle, right, up, forward, List.of(foot(frame, -1, fore), foot(frame, 1, fore), foot(
                frame, -1, -6), foot(frame, 1, -6)), 0, 0);
    }

    /** A foot set down on its place: to its left or right, so far ahead of where its rear is. */
    private Vec3 foot(final Frame frame, final int side, final double ahead) {
        return rested.world(frame, side * (ASIDE + 3) * size, 0, ahead * size);
    }

    List<Courier.Placed> drawn(final boolean headless) {
        return new Hound(size).held(stood(), headless);
    }

    Vec3 eyes() {
        return new Hound(size).eyes(stood());
    }
}
