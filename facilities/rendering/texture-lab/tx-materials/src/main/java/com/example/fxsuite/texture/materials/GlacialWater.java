package com.example.fxsuite.texture.materials;

import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Term;

import java.util.List;

/**
 * A mountain lake's water as a surface, lying still: milky with the fine rock a glacier grinds, so pale turquoise
 * where it is shallow and a deeper blue-green where it is deep, and hiding its bed within a couple of metres. At its
 * very edge the bed shows through it; seen square on it mirrors little, and at a glance nearly all that stands across
 * from it, as any water does. A point of it says how deep the bed lies under it, in centimetres, by the third number
 * of where on the thing it is; the first two are where it is on the level.
 *
 * <p>Drawn with a look laid out to read what is behind it, in a frame that keeps that, it goes by what is truly
 * behind it and not by what its points say: so whatever stands in it is seen through it by its own depth, and its
 * edge is clear wherever its bed comes up to it. Elsewhere it is as its points say.
 *
 * <p>It stands still: nothing here knows the time, so it has no ripples that move.
 */
public record GlacialWater() {

    /** How deep its colour has come most of the way to its deepest, and how deep its bed is all but hidden. */
    private static final double DEEPENS = 400;
    private static final double HIDES = 70;
    /** How much of what is under it shows where it is no depth at all, seen square on. */
    private static final double THROUGH = 0.9;

    /** Its surface, worked out from how deep the bed lies under a point. */
    public Surface surface() {
        final Real deep = new Seen().at().along().most(new Real(0));
        final Real deeper = new Real(1).less(deep.over(DEEPENS * 4).plus(new Real(1)).raised(-4));
        return new Surface(new Colour(0.30, 0.62, 0.60), List.of(new Term("depth", new Colour(0.07, 0.44, 0.47),
                deeper, DEEPENS)), new Colour("#ffffff"), 420).mirroring(new Colour(0.02, 0.02, 0.02))
                .glancing(new Colour(0.92, 0.95, 0.97)).clear(THROUGH).sunk(HIDES).bending();
    }
}
