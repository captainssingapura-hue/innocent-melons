package com.example.fxsuite.texture.materials;

import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Surface;

import java.util.List;

/**
 * Coated glass as a surface, as a tower's curtain wall is glazed with: sheet glass with a thin coat of metal on it,
 * so it mirrors a third of what is before it seen square on, with a cast of blue, and nearly all of it at a glance,
 * and lets through only a third of what is behind it. By day it shows the sky and whatever stands across from it
 * far more than the rooms behind.
 */
public record MirrorGlass() {

    private static final double THROUGH = 0.32;

    public Surface surface() {
        return new Surface(new Colour("#0b1d26"), List.of(), new Colour("#ffffff"), 400)
                .mirroring(new Colour(0.34, 0.40, 0.46)).glancing(new Colour(0.92, 0.95, 0.97)).clear(THROUGH);
    }
}
