package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * How large a football pitch is, in centimetres: how long its field of play is between its goal lines, how wide between
 * its touchlines, and how far its ground reaches beyond those lines all round.
 */
public record PitchSize(double length, double width, double margin) implements Scalar {

    public PitchSize {
        if (!(length >= 1_000 && width >= 800 && width <= length && margin >= 0)) {
            throw new IllegalArgumentException("a pitch is ten metres long at least, and no wider than long: " + length
                    + " by " + width);
        }
    }
}
