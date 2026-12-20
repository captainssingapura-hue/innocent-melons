package melons.innocent.grounds.works.earth;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.grounds.core.Strip;

import java.util.List;
import java.util.Optional;

/**
 * An earthwork, as specified: what it supports, how its sides go where it is dug in and where it is banked up, and how
 * deep its own earth is. Its surface may be stated; where it is not, it is had from what it supports. It is written
 * beforehand, with the land in mind, and says nothing of the land.
 *
 * @param name     what it is called
 * @param supports what lies on it, one after another the way it goes; nothing, where a surface that is stated is all it
 *                 is there for
 * @param surface  its surface, if it is stated: in centimetres, and over the sea
 * @param left     how its side on the left goes, the way it goes
 * @param right    and on its right
 * @param deep     how deep its own earth is under its surface and its sides, in metres
 */
public record Earthwork(String name, List<Part> supports, Optional<Strip> surface, Sides left, Sides right,
                        double deep) implements Scalar {

    /**
     * As much of something built as it supports.
     *
     * @param of   what that is called
     * @param from how far along that it begins, in metres
     * @param to   and how far it ends
     */
    public record Part(String of, double from, double to) implements Scalar {

        public Part {
            if (!(to > from && from >= 0)) {
                throw new IllegalArgumentException("a part of " + of + " goes from somewhere on, not from " + from
                        + " to " + to);
            }
        }

        /** What it is called. */
        public String name() {
            return String.format("%s, %.0f to %.0f m", of, from, to);
        }
    }

    public Earthwork {
        supports = List.copyOf(supports);
        if (supports.isEmpty() && surface.isEmpty()) {
            throw new IllegalArgumentException(name + " supports nothing that it could have its surface from, and"
                    + " states none");
        }
    }
}
