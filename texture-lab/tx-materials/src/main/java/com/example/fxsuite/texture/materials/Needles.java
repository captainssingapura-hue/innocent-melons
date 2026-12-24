package com.example.fxsuite.texture.materials;

import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Term;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Scatter;
import com.example.fxsuite.vulkan.term.Seen;

import java.util.List;

/**
 * A pine's needles, seen as the brushes they grow in and not one by one: a dense dark green, each brush its own shade
 * of it, streaked along where needles lie side by side, yellower toward their tips, and darker the deeper in the
 * crown they are, where less of the sky reaches them. They are dull: a needle's own small shine is not here.
 *
 * <p>A point says where on the needles it is: across, how far along its needle from the twig; up, a number of its
 * brush's own; and third, how deep in the crown, all in centimetres. On a thing that says only where it is, the
 * green and its streaks are there and what is darkened lies as it will. Its colours are their author's, by eye.
 */
public record Needles() {

    private static final int SHADES = 91;
    private static final int STREAKS = 92;
    private static final double BRUSH = 37;
    private static final double STREAK = 0.35;
    /** How long a needle is, and how deep in the crown they are as dark as they come. */
    private static final double LONG = 17;
    private static final double DEEP = 75;
    private static final double DARKEST = 0.86;

    /** Its surface, worked out from where on the tree a point is. */
    public Surface surface() {
        final Seen seen = new Seen();
        final Point at = seen.at();
        final Real covers = seen.covers();
        final Real brush = at.up().over(BRUSH).floored();
        return new Surface(new Colour("#65813f"), List.of(
                new Term("each brush's shade", new Colour("#4a6a38"),
                        new Scatter(brush, new Real(0), SHADES, BRUSH).settling(covers).times(0.8), BRUSH),
                new Term("young tips", new Colour("#98a455"),
                        at.across().over(LONG).less(new Real(0.45)).times(0.9).held(0, 0.5), LONG / 2),
                new Term("streaks", new Colour("#40582f"),
                        new Scatter(at.across().over(STREAK * 6).floored(), at.up().over(STREAK).floored(), STREAKS,
                                STREAK).settling(covers).times(0.45), STREAK),
                new Term("the crown's own shade", new Colour("#1a2616"),
                        at.along().over(DEEP).held(0, DARKEST), DEEP)),
                new Colour(0, 0, 0), 8);
    }
}
