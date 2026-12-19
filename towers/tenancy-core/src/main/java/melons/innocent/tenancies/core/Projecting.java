package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A sign standing out square to the front, which a shop may have beside its main sign: none, or a round lit disc on a
 * short bracket at the front's left end over head height, both its faces glowing, with a letter or two on each, the
 * brand's initials and never its emblem. Its disc and bracket are in anybody's way who comes there; its letters and
 * glow are drawn only.
 */
public sealed interface Projecting extends Scalar {

    /** How far before its front it reaches at the most, in centimetres. */
    double proud();

    /** None. */
    record None() implements Projecting {

        @Override
        public double proud() {
            return 0;
        }
    }

    /**
     * A disc 70 cm across and 12 cm thick, glowing in {@code face}, carrying {@code letters} in {@code colour} on both
     * its faces, hung from a bracket 20 cm out from the front.
     */
    record Disc(String letters, Colour face, Colour colour) implements Projecting {

        @Override
        public double proud() {
            return 110;
        }
    }
}
