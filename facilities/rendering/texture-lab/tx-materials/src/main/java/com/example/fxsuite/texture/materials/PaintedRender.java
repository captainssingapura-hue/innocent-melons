package com.example.fxsuite.texture.materials;

import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Term;
import java.util.List;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Tint;

/**
 * Painted render as a surface, as the walls of a street's houses are finished: a coat of sand and cement over the
 * masonry, painted the colour the thing is told, matt, and weathered a little darker in patches some way across. It
 * mirrors nothing and has no shine.
 */
public record PaintedRender() {

    private static final int WEATHER = 233;
    private static final double PATCH = 90;

    public Surface surface() {
        final Seen seen = new Seen();
        final Point at = seen.at();
        final Colour told = new Tint().colour();
        return new Surface(told, List.of(new Term("weather", told.scaled(new Real(0.82)), new Mottle(PATCH, WEATHER)
                .soft(at, seen.covers()).times(0.5), PATCH / 2)), new Colour(0, 0, 0), 1);
    }
}
