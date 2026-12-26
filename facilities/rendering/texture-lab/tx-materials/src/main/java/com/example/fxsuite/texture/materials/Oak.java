package com.example.fxsuite.texture.materials;

import com.example.fxsuite.vulkan.term.Colour;

/**
 * Oak, as a species says its wood: a ring to a quarter of a centimetre, large pores in the early wood, broad rays.
 * Its figures and colours are the builder's, from no measured board.
 */
public record Oak() {

    /** What oak says of its wood. */
    public Species species() {
        return new Species(0.26, 0.45, 0.045, 1.4, 0.5, 170, 0.22, new Colour("#d3ad74"), new Colour("#8a5f33"),
                new Colour("#5a4024"), new Colour("#e0c592"), new Colour("#e3c998"));
    }
}
