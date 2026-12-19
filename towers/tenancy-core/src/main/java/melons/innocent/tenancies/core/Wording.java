package melons.innocent.tenancies.core;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * What a sign says, apart from how it looks: its main line, and a smaller second line under it, in Chinese or a
 * strapline, nothing where it has none. Either may be in Latin of either case, figures, signs or Chinese.
 *
 * @param main   the main line
 * @param second the second line, or nothing
 */
public record Wording(String main, String second) implements Scalar {

    /** A main line alone. */
    public Wording(final String main) {
        this(main, "");
    }

    /** Whether it has a second line. */
    public boolean seconded() {
        return !second.isBlank();
    }
}
