package com.example.fxsuite.vulkan.bench.subject;

/**
 * How each of a figure's legs is held, said outright, in degrees: how far its thigh is swung forward from its hip,
 * against the body, and how far its knee is bent. For a figure whose legs are put where they must reach, where a
 * pose that only swings them would not do.
 *
 * @param leftThigh  how far the left thigh is swung forward: less than nothing, back
 * @param leftKnee   how far the left knee is bent: nothing, straight
 * @param rightThigh how far the right thigh is swung forward
 * @param rightKnee  how far the right knee is bent
 */
public record Legs(double leftThigh, double leftKnee, double rightThigh, double rightKnee) {
}
