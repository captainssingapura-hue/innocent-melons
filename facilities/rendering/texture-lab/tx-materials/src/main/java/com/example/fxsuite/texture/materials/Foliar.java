package com.example.fxsuite.texture.materials;

import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Term;
import com.example.fxsuite.vulkan.term.Tint;

import java.util.List;

/**
 * A broad leaf's blade: the green the leaf is told, with a pale middle rib, paler side veins running out from it
 * toward the tip, a paler and duller underside, and a soft waxy shine on its upper side.
 *
 * <p>A point says where on the leaf it is: across, how far from the middle rib; up, how far along from the blade's
 * foot; and third, nothing on the upper side and one on the underside; in centimetres. Light does not come through
 * it yet. Its colours are their author's, by eye.
 */
public record Foliar() {

    private static final double RIB = 0.11;
    private static final double VEINS = 1.4;
    private static final double VEIN = 0.07;
    private static final double SLANT = 0.75;

    /** Its surface, worked out from where on the leaf a point is. */
    public Surface surface() {
        final Point at = new Seen().at();
        final Real aside = at.across().times(at.across()).root();
        final Real stripe = at.up().less(aside.times(SLANT)).over(VEINS).part().less(new Real(0.5));
        final Real vein = stripe.times(stripe).root().less(new Real(0.5 - VEIN / VEINS)).over(VEIN / VEINS)
                .held(0, 1);
        return new Surface(new Tint().colour(), List.of(
                new Term("side veins", new Colour("#9db565"), vein.times(0.6), VEIN * 2),
                new Term("the middle rib", new Colour("#c3cf8c"),
                        new Real(1).less(aside.over(RIB)).held(0, 1).times(0.85), RIB * 2),
                new Term("the underside", new Colour("#a3b384"), at.along().held(0, 1).times(0.55), 1_000)),
                new Colour(0.22, 0.25, 0.18), 28);
    }
}
