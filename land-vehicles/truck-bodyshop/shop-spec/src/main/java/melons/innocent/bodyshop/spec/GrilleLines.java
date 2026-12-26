package melons.innocent.bodyshop.spec;

import java.util.List;

/**
 * A grille over a bonnet's nose, in centimetres: a moulded frame as wide as said and as high as the nose, slats lying
 * across its face, and a net of wire behind. How wide it is is what sellers print; where its slats are and how far they
 * reach is off the reference's side drawing; the rest is chosen.
 *
 * @param half  how far out it reaches
 * @param in    how far within the nose's upper edge it is, and over its lower one
 * @param frame how wide its frame is, all round
 * @param deep  how deep that is, from the nose to its face
 * @param tips  how high over the ground each slat's foremost edge is
 * @param reach how far ahead of the frame's face that is
 * @param drop  how much lower than its upper edge
 * @param mesh  the net behind
 */
public record GrilleLines(double half, double in, double frame, double deep, List<Double> tips, double reach,
                          double drop, Mesh mesh) {

    /**
     * A net of wire.
     *
     * @param apart how far apart its wires are
     * @param wide  how wide each is
     */
    public record Mesh(double apart, double wide) {
    }

    public GrilleLines {
        tips = List.copyOf(tips);
    }

    /** The day cab's. */
    GrilleLines() {
        this(61.6, 1, 4.5, 2.4, List.of(89.8, 104.1, 119.5, 134.9, 150.5), 5, 5, new Mesh(2.5, 0.25));
    }
}
