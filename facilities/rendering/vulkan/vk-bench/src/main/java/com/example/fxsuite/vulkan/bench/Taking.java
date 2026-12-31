package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.shade.Light;
import com.example.fxsuite.vulkan.view.Camera;

import java.util.function.UnaryOperator;

/**
 * One of the times a picture is made, where it is made of several gathered.
 *
 * @param camera  where the picture is seen from: what the place is readied for, and what is laid over it by
 * @param through the same, as this time sees through it
 * @param lit     what this time makes of the light
 * @param time    which it is, from nothing
 * @param times   of how many
 */
record Taking(Camera camera, Camera through, UnaryOperator<Light> lit, int time, int times) {

    /** Whether it is the last of them. */
    boolean last() {
        return time == times - 1;
    }
}
