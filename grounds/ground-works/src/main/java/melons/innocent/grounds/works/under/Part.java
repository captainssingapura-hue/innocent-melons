package melons.innocent.grounds.works.under;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * As much of something built as a groundwork supports.
 *
 * @param of   what that is called
 * @param from how far along that it begins, in metres
 * @param to   and how far it ends
 */
public record Part(String of, double from, double to) implements Scalar {

    public Part {
        if (!(to > from && from >= 0)) {
            throw new IllegalArgumentException("a part of " + of + " goes from somewhere on, not from " + from + " to "
                    + to);
        }
    }

    /** What it is called. */
    public String name() {
        return String.format("%s, %.0f to %.0f m", of, from, to);
    }
}
