package com.example.fxsuite.texture.materials;

import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Term;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Patches;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;

import java.util.List;

/**
 * The bark of an old Chinese pine: broken into thick scaly plates longer than they are wide, each its own shade of
 * grey-brown, with dark fissures between; and, where the wood is younger and thinner, as the upper trunk and the
 * boughs are, flaking to a thin orange-brown. It is dull, with no shine.
 *
 * <p>It is laid out over where on its bough's bark a point is (across: how far round; up: how far along; and third,
 * how thick the wood is, which says how orange it is). Far off the fissures run into the share of the bark they are.
 * The plates have no depth to catch the light: that waits for relief. Its colours and sizes are their author's, from
 * no measured tree.
 */
public record PlatedBark() {

    private static final int PLATES = 86;
    private static final int SHADES = 88;
    private static final int STAINS = 89;
    /** How far across a plate is, in centimetres, and how many times as long as that. */
    private static final double PLATE = 6.5;
    private static final double LONGER = 1.9;
    /** How wide a fissure is to either side of its middle, and what share of the bark the fissures are. */
    private static final double FISSURE = 0.3;
    private static final double SHARE = 0.19;
    /** How thick the wood is, from its middle, where it is wholly orange-brown, and where it is not so at all. */
    private static final double YOUNG = 3;
    private static final double OLD = 16;

    /** Its surface, worked out from where on the tree a point is. */
    public Surface surface() {
        final Seen seen = new Seen();
        final Point at = seen.at();
        final Real covers = seen.covers();
        final Patches plates = new Patches(at.across(), at.up().over(LONGER), PLATE, PLATES);
        return new Surface(new Colour("#7d6b5c"), List.of(
                new Term("weather-stains", new Colour("#978a7c"),
                        new Mottle(16, STAINS).soft(at, covers).times(0.6), 8),
                new Slender("#a06a48", YOUNG, OLD).term(),
                new Term("plates", new Colour("#5a4638"), plates.scatter(SHADES).settling(covers).times(0.55), PLATE),
                new Term("fissures", new Colour("#2a201a"), fissured(plates, covers).times(young(at)), FISSURE)),
                new Colour(0, 0, 0), 8);
    }

    /** How much of what a pixel covers is fissure: far off, the share of the bark they are. */
    private Real fissured(final Patches plates, final Real covers) {
        final Real near = new Real(1).less(plates.inside().less(new Real(FISSURE / 2))
                .over(covers.plus(new Real(FISSURE))).held(0, 1));
        return near.mixed(new Real(SHARE), covers.over(PLATE / 2).held(0, 1));
    }

    /** The fissures are cut less deep where the bark is young and thin. */
    private Real young(final Point at) {
        return at.along().less(new Real(2)).over(OLD - 2).held(0.25, 1);
    }
}
