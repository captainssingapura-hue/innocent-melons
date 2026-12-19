package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A colour a sign is painted or glows in: so much red, green and blue, each of one.
 *
 * @param red   so much red
 * @param green so much green
 * @param blue  so much blue
 */
public record Colour(double red, double green, double blue) implements Scalar {

    /** Pale or dark: how bright it is to the eye, of one. */
    public double bright() {
        return 0.3 * red + 0.59 * green + 0.11 * blue;
    }

    /** As dark as so much of it, {@code share} of one. */
    public Colour darker(final double share) {
        return new Colour(red * share, green * share, blue * share);
    }
}
