package melons.innocent.singapore.drive;

import com.example.fxsuite.texture.materials.Mottle;
import com.example.fxsuite.vulkan.term.Colour;
import com.example.fxsuite.vulkan.term.Point;
import com.example.fxsuite.vulkan.term.Real;
import com.example.fxsuite.vulkan.term.Seen;
import com.example.fxsuite.vulkan.term.Surface;
import com.example.fxsuite.vulkan.term.Term;

import java.util.List;

/** How a hedge of bougainvillea looks: leaves, and over them its flowers in clumps, some of each catching the light. */
record FlowersLook() {

    private static final Colour LEAVES = new Colour("#5f7043");
    private static final Colour SHADED = new Colour("#39442b");
    private static final Colour FLOWERS = new Colour("#a871aa");
    private static final Colour LIT = new Colour("#c996c8");
    private static final Colour DULL = new Colour("#000000");

    /** How far across a clump, a spray and a flower are, in centimetres. */
    private static final double CLUMP = 60;
    private static final double SPRAY = 14;
    private static final double FLOWER = 5;
    /** How much of it each is on, as where its mottle is over that; and how soon it is wholly so from there. */
    private static final double CLUMPED = 0.35;
    private static final double SPRAYED = 0.38;
    private static final double FLOWERED = 0.55;
    private static final double SOON = 5;
    private static final double DARK = 0.7;
    private static final double BRIGHT = 0.8;
    /** What tells one mottle from another. */
    private static final int FIRST = 41;

    Surface surface() {
        final Seen seen = new Seen();
        final Real clumps = patches(seen, CLUMP, 0, CLUMPED);
        final Real sprays = patches(seen, SPRAY, 1, SPRAYED);
        final Real flowers = patches(seen, FLOWER, 2, FLOWERED);
        return new Surface(LEAVES, List.of(
                new Term("shade", SHADED, patches(seen, SPRAY, 3, FLOWERED).times(DARK), SPRAY / 2),
                new Term("sprays", FLOWERS, sprays.times(clumps.times(0.5).plus(new Real(0.5))), SPRAY / 2),
                new Term("flowers", LIT, flowers.times(sprays).times(BRIGHT), FLOWER / 2)), DULL, 1);
    }

    /** Soft patches so far across, here and there. */
    private Real patches(final Seen seen, final double across, final int which, final double over) {
        final Point at = seen.at();
        return new Mottle(across, FIRST + which).soft(at, seen.covers()).plus(new Real(-over)).times(SOON).held(0, 1);
    }
}
