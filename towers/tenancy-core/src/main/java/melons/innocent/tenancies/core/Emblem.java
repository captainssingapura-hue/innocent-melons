package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A brand's emblem: one emoji, taken from an emoji font installed on the machine as a silhouette in one colour, its
 * inner lines open, and drawn by the same lettering as the words; nothing where it has none. On a projecting disc it
 * takes the place of the initials; on a lit box it stands at the left of the main line, as tall; letters standing off
 * have it as one more solid piece at the left of their first line. Where no installed font draws it, it is left out.
 *
 * @param glyph  the emoji, one character however many code units it takes, or nothing for none
 * @param colour the colour it is drawn in
 */
public record Emblem(String glyph, Colour colour) implements Scalar {

    /** None. */
    public Emblem() {
        this("", new Colour(1, 1, 1));
    }

    /** Whether there is one. */
    public boolean any() {
        return !glyph.isBlank();
    }
}
