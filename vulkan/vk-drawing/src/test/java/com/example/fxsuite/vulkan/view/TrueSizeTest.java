package com.example.fxsuite.vulkan.view;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** A picture of any height sees as much as makes what is in it as large as in the game's window. */
class TrueSizeTest {

    private final TrueSize size = new TrueSize(2_080, 48);

    @Test
    void aPictureAsTallAsTheWindowSeesWhatTheWindowDoes() {
        assertEquals(48, size.field(2_080, 1), 1e-9);
    }

    @Test
    void aThingIsAsManyPixelsInAPictureOfAnyHeight() {
        final double pixels = size.pixels(500, 5_000);
        assertEquals(233.6, pixels, 0.1);
        for (final int tall : new int[] {400, 1_000}) {
            // how much of the picture's height it takes, square on, by what the picture sees
            final double seen = 2 * 5_000 * Math.tan(Math.toRadians(size.field(tall, 1)) / 2);
            assertEquals(pixels, tall * 500 / seen, 1e-6);
            final double near = 2 * 5_000 * Math.tan(Math.toRadians(size.field(tall, 4)) / 2);
            assertEquals(4 * pixels, tall * 500 / near, 1e-6);
        }
    }
}
