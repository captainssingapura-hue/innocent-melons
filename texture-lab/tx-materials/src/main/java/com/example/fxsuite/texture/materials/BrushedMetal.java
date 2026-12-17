package com.example.fxsuite.texture.materials;

import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Scatter;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Term;

import java.util.List;

/**
 * Stainless steel brushed one way, as a lift's walls and a kitchen's fronts are: a pale grey of its own, drawn over
 * with fine scratches, some darker and some paler, that run along the thing's own first way. The brushing scatters
 * what bare steel would mirror, so it shows only a little of the sky and the ground, and its highlight is broad.
 * Its colours and sizes are the builder's.
 */
public record BrushedMetal() {

    /** How long a scratch is and how far apart two are, in centimetres; and what tells these scratches from others. */
    private static final double LONG = 30;
    private static final double APART = 0.12;
    private static final int BRUSHED = 83;
    private static final double SHOWS = 0.5;

    /** Its surface. */
    public Surface surface() {
        final Seen seen = new Seen();
        final Point at = seen.at();
        final Real row = at.up().plus(at.along()).over(APART).floored();
        // each row's scratches begin elsewhere, so that their ends make no line
        final Real begins = new Scatter(row, new Real(0), BRUSHED, APART).number();
        final Scatter scratch = new Scatter(at.across().over(LONG).plus(begins).floored(), row, BRUSHED + 1, APART);
        return new Surface(new Colour("#b9babb"), List.of(new Term("scratches", new Colour("#85878a"),
                scratch.settling(seen.covers()).times(SHOWS), APART)), new Colour("#8c8e90"), 10)
                .mirroring(new Colour(0.1, 0.1, 0.1)).glancing(new Colour(0.3, 0.3, 0.3));
    }
}
