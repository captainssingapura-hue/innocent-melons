package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Locale;

/**
 * Something that a road's standard does not allow: what, how much of it there is, and how much there may be.
 *
 * @param what what it is, in words
 * @param is   how much there is
 * @param may  how much there may be, at most; or is to be, at least, where {@code is} is the less
 * @param unit what both are in
 */
public record Finding(String what, double is, double may, String unit) implements Scalar {

    /** It in words, with its numbers. */
    public String said() {
        return String.format(Locale.ROOT, "%s: %.1f %s, and %s %.1f %s", what, is, unit, is > may ? "may be at most"
                : "is to be at least", may, unit);
    }
}
