package com.example.fxsuite.vulkan.bench;

import com.example.fxsuite.vulkan.device.Clicked;

/**
 * What the mouse does over the picture of a run that stands still, where what is laid over that has it: across from
 * less than nothing at its left, {@code -aspect}, to as much more at its right, and up from -1 at its foot to 1 at its
 * top.
 *
 * @param across  how far across its pointer is
 * @param up      and how far up
 * @param aspect  how many times as wide as high the picture is
 * @param clicked whether its first button has just been pressed there
 * @param turned  how far its wheel has been turned since, away from whoever holds it
 */
public record Pointing(double across, double up, double aspect, boolean clicked, double turned) {

    /** {@code at} a picture {@code width} by {@code height} pixels. */
    Pointing(final Clicked at, final int width, final int height, final boolean clicked, final double turned) {
        this((2 * at.across() / width - 1) * width / height, 1 - 2 * at.down() / height, (double) width
                / height, clicked, turned);
    }
}
