package com.example.fxsuite.vulkan.bench.subject;

import com.example.fxsuite.avatar.look.Pose;
import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Sized;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.physics.existences.Postures;

import java.util.Optional;

/**
 * How the bot rests: seated, its thighs level before it and its shins hanging, its hands on its thighs; or lying on
 * its back at full length. Each in the frame of where it rests: seated, its hips at the origin on the seat, facing
 * ahead; lying, the middle of its back at the origin on what it lies on, its head toward ahead.
 *
 * <p>What it gives is placed as every part of the bot is, in the engine's frame, where down is the way the second
 * number grows: so a lift is less than nothing there, and a turn about the way across goes the other way round.
 *
 * @param build how it is built
 * @param times how many times its own size it is
 */
record Resting(Build build, double times) {

    /** How high its hip joints are over its soles, how thick it is under them seated, and through its back, lying. */
    private static final double HIP = 95;
    private static final double UNDER = 9;
    private static final double BACK = 12;
    private static final double MIDDLE = 100;

    /** How it is framed in {@code posture}, its head turned {@code head} degrees to its right; nothing, where it holds none such. */
    Optional<Framed> framed(final Leaf<?> posture, final double head) {
        final Mat4 sized = new Sized(times).matrix();
        if (posture.equals(new Postures.GenericSeated())) {
            final Pose pose = new Pose(0, 0, 0, 14, 14, 4, 4, 72, 72, 0, head, 0, 0, 0, 0);
            return Optional.of(new Framed(sized.times(new Mat4(new Vec3(0, HIP - UNDER, 0))), new Joints(pose,
                    new Knees(0, 0), build, false).reaching(new Legs(90, 90, 90, 90)), 0));
        }
        if (posture.equals(new Postures.GenericLying())) {
            final Pose pose = new Pose(0, 0, 0, 0, 0, 7, 7, 0, 0, 0, head, 0, 0, 0, 0);
            // turned onto its back, its head toward ahead, and lifted by as much as it is thick through its back
            final Mat4 laid = new Turned(new Vec3(0, 1, 0), 180).matrix().times(new Turned(new Vec3(1, 0, 0), 90)
                    .matrix());
            return Optional.of(new Framed(sized.times(new Mat4(new Vec3(0, -BACK, 0))).times(laid).times(new Mat4(
                    new Vec3(0, MIDDLE, 0))), new Joints(pose, new Knees(0, 0), build, false).reaching(new Legs(0, 0,
                            0, 0)), 0));
        }
        return Optional.empty();
    }
}
