package com.example.fxsuite.vulkan.term;

/**
 * How much of the light there is reaches a point of a surface, for a surface that stands for a finer one than its own
 * form has: of the light that falls on everything alike, {@code sky}, one where the point sees all the open sky; and of
 * the sun's, {@code sun}, beside what the way it faces and any shadow on it already say.
 */
public record Reached(Real sky, Real sun) {
}
