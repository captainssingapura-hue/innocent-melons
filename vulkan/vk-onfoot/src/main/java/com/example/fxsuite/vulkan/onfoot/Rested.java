package com.example.fxsuite.vulkan.onfoot;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.physics.existences.Postures;

import java.util.function.Supplier;

/**
 * A figure at rest on something: the posture it rests in, a leaf of the postures' tree, and where the place it rests
 * at lies in the world, asked each time, so that it goes as whatever it rests on goes. While it rests no engine steps
 * it: it is where its place is, and all it does is look about, its head first and then a little of its body.
 *
 * @param posture how it rests
 * @param at      where its place lies in the world, now
 */
public record Rested(Leaf<?> posture, Supplier<Frame> at) {

    /** How far under a seated figure's hips its feet are taken to be, for whatever looks at it, in centimetres. */
    private static final double SEATED = 45;
    /** How far round a head turns on its neck, and how much further the body above the hips turns with it. */
    public static final double HEAD = 70;
    public static final double BODY = 35;

    /** Whether it lies. */
    public boolean lying() {
        return posture.equals(new Postures.GenericLying());
    }

    /** Where its feet are taken to be, for the camera that follows it. */
    Vec3 feet(final double scale) {
        final Spot is = at.get().outward(new Spot(0, lying() ? 0 : -SEATED * scale, 0));
        return new Vec3(is.across(), is.up(), is.along());
    }

    /** Which way its place faces, as a compass has it: from ahead along the world toward its right. */
    double yaw() {
        final Frame frame = at.get();
        final Spot ahead = frame.outward(new Spot(0, 0, 1)).minus(frame.at());
        return Math.toDegrees(Math.atan2(ahead.across(), ahead.along()));
    }

    /** What takes a spot of its place's own frame to the world, now. */
    public com.example.fxsuite.vulkan.space.Mat4 matrix() {
        final Frame frame = at.get();
        final Vec3 own = world(frame, 0, 0, 0);
        final Vec3 right = way(frame, 1, 0, 0);
        final Vec3 up = way(frame, 0, 1, 0);
        final Vec3 ahead = way(frame, 0, 0, 1);
        return new com.example.fxsuite.vulkan.space.Mat4(new double[] {right.x(), up.x(), ahead.x(), own.x(),
                right.y(), up.y(), ahead.y(), own.y(), right.z(), up.z(), ahead.z(), own.z(), 0, 0, 0, 1});
    }

    /** {@code look}, held to as far round as a head and then the body above the hips turn. */
    double held(final double look) {
        return Math.max(-HEAD - BODY, Math.min(HEAD + BODY, look));
    }

    /** A spot of the place's own frame, in the world. */
    Vec3 world(final Frame frame, final double across, final double up, final double along) {
        final Spot is = frame.outward(new Spot(across, up, along));
        return new Vec3(is.across(), is.up(), is.along());
    }

    /** A way of the place's own frame, in the world. */
    Vec3 way(final Frame frame, final double across, final double up, final double along) {
        return world(frame, across, up, along).minus(world(frame, 0, 0, 0));
    }

    /**
     * How a head is held at this place, its eyes at {@code eyes}, turned {@code look} degrees to its right: its face
     * ahead and its crown up; or, {@code onItsBack}, its face up and its crown toward where the place heads, its right
     * hand then being to the place's left.
     */
    com.example.fxsuite.vulkan.flight.Gaze gaze(final Vec3 eyes, final double look, final boolean onItsBack) {
        final Frame frame = at.get();
        final double turned = Math.toRadians(look);
        final Vec3 face = onItsBack ? way(frame, 0, 1, 0) : way(frame, 0, 0, 1);
        final Vec3 crown = onItsBack ? way(frame, 0, 0, 1) : way(frame, 0, 1, 0);
        final Vec3 right = onItsBack ? way(frame, -1, 0, 0) : way(frame, 1, 0, 0);
        return new com.example.fxsuite.vulkan.flight.Gaze(eyes, face.times(Math.cos(turned)).plus(right.times(Math.sin(
                turned))).unit(), crown);
    }
}
