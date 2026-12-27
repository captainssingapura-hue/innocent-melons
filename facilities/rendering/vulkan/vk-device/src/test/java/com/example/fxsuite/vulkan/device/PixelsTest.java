package com.example.fxsuite.vulkan.device;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** A window's frame is drawn on no more pixels than are asked for, in the window's own shape. */
class PixelsTest {

    @Test
    void aLargerWindowIsDrawnOnFewerPixelsOfItsOwnShape() {
        assertEquals(1920, Pixels.P1080.width(3840, 2054), "half as wide");
        assertEquals(1027, Pixels.P1080.height(3840, 2054), "and half as tall");
        assertEquals(608, Pixels.P1080.width(1080, 1920), "a window standing on end keeps its shape");
        assertEquals(1080, Pixels.P1080.height(1080, 1920));
    }

    @Test
    void aWindowWithNoMoreIsDrawnAsItIs() {
        assertEquals(1100, Pixels.P1080.width(1100, 620));
        assertEquals(620, Pixels.P1080.height(1100, 620));
        assertEquals(3840, Pixels.WHOLE.width(3840, 2160));
        assertEquals(2160, Pixels.WHOLE.height(3840, 2160));
    }

    @Test
    void howeverThinAWindowSomethingOfItIsDrawn() {
        assertEquals(1, Pixels.P1080.height(8000, 1));
    }
}
