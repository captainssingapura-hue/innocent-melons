package com.example.fxsuite.texture.materials;

import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Patches;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Term;

import java.util.List;

/**
 * The kinds of ground the land is covered with, each with its surface: the least there can be and still build a
 * landscape. Every one is made the same way, of three things at three sizes, so that nothing is seen to repeat
 * however far the ground runs:
 *
 * <ul>
 *   <li>drifts, some metres across: the whole going over, here and there, toward another colour, as turf is drier
 *       on a rise;</li>
 *   <li>patches: each place its own share of a darker colour. Where the ground is of separate things, stones or
 *       blocks or plates of dried mud, the patches have edges and no two are one shape; where it is not, as turf
 *       and earth and sand are not, one patch goes over into the next;</li>
 *   <li>grains, the smallest: a few of them a colour of their own, as blades catch the light, or grit lies in
 *       sand.</li>
 * </ul>
 *
 * <p>Seen from further off the grains go first, then the patches, then the drifts, each to its average, until the
 * ground is one colour: which is how nearly all land is seen. Everything in it comes from numbers scattered over
 * cells, so that what is a paler fleck from a few paces can one day be a stone standing where the fleck was.
 *
 * <p>The soft patches and the grains are in cells that fill the space the ground lies in, not a sheet laid over it,
 * so they are not drawn out on a slope. The patches with edges are laid out on the level, and on a steep bank they
 * are drawn out down it. The sizes and colours are their author's, from no survey.
 */
public enum Grounds {
    /** Grass kept short by grazing or mowing: tufts, with blades that catch the light, drier on the rises. */
    TURF("#6f8f4a", "#587a3c", 45, false, 0.55, "#9ab368", 0.6, 0.22, "#94a05a", 900, 0),
    /** The same half dry, as it is in autumn before the frosts have it, and in spring as the green comes through. */
    FADED_TURF("#93985b", "#7a8049", 45, false, 0.55, "#b5b97b", 0.6, 0.22, "#a59d60", 900, 0),
    /** The same dry, as it is all winter where that is cold: the colour of straw, browner where it lies flat. */
    DRY_TURF("#b3a06c", "#978455", 45, false, 0.55, "#d0c08e", 0.6, 0.22, "#a08d5c", 900, 0),
    /** Bare earth: clods, with small stones in it, paler where it has dried. */
    TOPSOIL("#6b5540", "#54412f", 22, false, 0.6, "#9a8a74", 0.8, 0.1, "#7c654b", 700, 0),
    /** Sand: nearly even, with dark grit in it. */
    SAND("#d8c79c", "#c6b488", 70, false, 0.4, "#a08f6a", 0.15, 0.2, "#e3d6b2", 1200, 0),
    /** Gravel: stones a thumb across, no two one grey, a few of them pale. */
    GRAVEL("#9b968c", "#77736b", 4, true, 0.75, "#c9c4b8", 0.6, 0.2, "#8b877f", 600, 0),
    /** Rock as it lies in the ground: great blocks, each its own grey, speckled with lichen. */
    BEDROCK("#8a8780", "#6e6b66", 140, true, 0.7, "#a09e8c", 0.9, 0.07, "#7b7977", 800, 0),
    /**
     * Dolomite as it stands in a wall: a light grey, streaked darker down it, with a yellowish grain where it broke
     * lately; and in beds, one on another some five metres thick with thinner ones among them, no two of one shade,
     * each petering out some tens of metres along. Beds of the same age near Salzburg are five or six metres thick.
     */
    DOLOMITE("#c0bbaf", "#9f9b91", 170, true, 0.6, "#cbb48c", 1.1, 0.06, "#b0aca2", 1100, 0) {
        @Override
        public Surface surface() {
            final Seen seen = new Seen();
            final Real thick = new Mottle(BED, BEDDED).soft(seen.at().scaled(1 / LONG, 1, 1 / LONG), seen.covers());
            final Real thin = new Mottle(BED / 3, BEDDED + 1).soft(seen.at().scaled(1 / LONG, 1, 1 / LONG), seen
                    .covers());
            return super.surface().marked(new Term("beds", new Colour("#8f8b82"), thick.mixed(thin, new Real(THINLY))
                    .less(new Real(SHOWS)).over(1 - SHOWS).held(0, 1), BED / 4));
        }
    },
    /** What falls from it and lies at its foot: sharp stones up to a hand or two across, paler, as newly broken. */
    DOLOMITE_SCREE("#b9b5aa", "#9a968c", 14, true, 0.7, "#d6d2c7", 1.2, 0.2, "#aaa598", 900, 0),
    /** Mud: wet earth, cracked into plates, with a dull shine where the sun is mirrored. */
    MUD("#4f4336", "#3d342a", 30, true, 0.6, "#6a5c4b", 1.2, 0.1, "#5b4d3e", 500, 0.22),
    /**
     * A wood seen from over it: crowns some metres across, each its own green, darker between them, a few paler
     * where the light is caught, and whole stands of another green; it shines nowhere.
     */
    CANOPY("#40572f", "#2b3d22", 520, true, 0.7, "#5d7740", 140, 0.16, "#4c5e31", 9000, 0),
    /**
     * Snow as it has fallen and lain: white, a little blue where the wind has packed it in slabs some metres
     * across, drifting toward a greyer white over tens of metres, with a few crystals that catch the light; it
     * shines hardly at all.
     */
    SNOW("#f3f5f9", "#dbe3ee", 320, false, 0.45, "#ffffff", 0.4, 0.05, "#e6ebf2", 2600, 0.06),
    /**
     * Ice on a lake with no snow on it: a pale grey blue, darker where it is clear and the deep water shows, whiter
     * where air is frozen into it or frost lies, with a dull shine.
     */
    ICE("#b4c9d1", "#7f9dab", 700, false, 0.6, "#e4edf0", 6, 0.08, "#cddadf", 3400, 0.35),
    /** The floor of a wood in winter: the same with nothing green growing on it, and so brown from however far off. */
    LEAF_LITTER("#6b5236", "#4a3927", 60, false, 0.6, "#94754a", 2.5, 0.2, "#85755c", 800, 0),
    /**
     * The floor of a wood: brown earth under dead leaves and needles, darker where they lie thick and damp, a dry one
     * pale here and there, and going over some metres on toward the grit of the rock it lies on. Far enough off that
     * what grows low on it is not told apart, it goes over into the green of that, which is the green of a wood seen
     * from over it: so a wood's gaps are green from a mountainside, and brown to whoever walks in it.
     */
    FOREST_FLOOR("#6b5236", "#4a3927", 60, false, 0.6, "#94754a", 2.5, 0.2, "#85755c", 800, 0) {
        @Override
        public Surface surface() {
            return super.surface().marked(new Term("undergrowth", new Colour("#41562e"), new Seen().covers().less(new
                    Real(BROWN)).over(GREEN - BROWN).held(0, 1), GREEN));
        }
    };

    /** How much of a wood's floor a pixel covers, in centimetres, up to where it is brown, and from where green. */
    private static final double BROWN = 30;
    private static final double GREEN = 130;

    /** How thick a bed of dolomite is, how many times longer, how much the thin ones count, and when one shows. */
    private static final double BED = 550;
    private static final double LONG = 12;
    private static final double THINLY = 0.4;
    private static final double SHOWS = 0.35;
    /** What tells its beds from any other scatter. */
    private static final int BEDDED = 35;

    /** How far a drift goes toward its colour. */
    private static final double DRIFTED = 0.6;
    /** What tells the patches' own shades and the grains from the patches' middles, which take the first two. */
    private static final int MIDDLES = 31;
    private static final int SHADE = 33;
    private static final int GRAIN = 34;
    private static final double MIDDLE = 0.5;

    private final String base;
    private final String dark;
    private final double patch;
    private final boolean edged;
    private final double darkest;
    private final String fleck;
    private final double grain;
    private final double few;
    private final String drifted;
    private final double drift;
    private final double shine;

    Grounds(final String base, final String dark, final double patch, final boolean edged, final double darkest,
            final String fleck, final double grain, final double few, final String drifted, final double drift,
            final double shine) {
        this.base = base;
        this.dark = dark;
        this.patch = patch;
        this.edged = edged;
        this.darkest = darkest;
        this.fleck = fleck;
        this.grain = grain;
        this.few = few;
        this.drifted = drifted;
        this.drift = drift;
        this.shine = shine;
    }

    /** Its surface, worked out from where on the ground a point is. */
    public Surface surface() {
        final Seen seen = new Seen();
        final Point at = seen.at();
        // drifts wander, and are never in rows: two slow waves each way, one leaning on the other
        final Real drifts = at.across().over(drift).plus(at.along().over(drift * 1.7).sine()).sine()
                .times(at.along().over(drift * 0.8).plus(at.across().over(drift * 2.3).sine().times(1.3)).sine())
                .times(MIDDLE).plus(new Real(MIDDLE)).held(0, 1);
        final Real patches = edged
                ? new Patches(at.across(), at.along(), patch, MIDDLES).scatter(SHADE).settling(seen.covers())
                : new Mottle(patch, SHADE).soft(at, seen.covers());
        final Real grains = new Mottle(grain, GRAIN).cell(at, 0, 0, 0).some(few, seen.covers());
        return new Surface(new Colour(base), List.of(
                new Term("drifts", new Colour(drifted), drifts.times(DRIFTED), drift / 2),
                new Term("patches", new Colour(dark), patches.times(darkest), patch / 2),
                new Term("grains", new Colour(fleck), grains, grain)),
                new Colour(shine, shine, shine), 40);
    }

}
