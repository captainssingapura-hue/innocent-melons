package melons.innocent.singapore.roads;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Side;

import java.util.List;

/**
 * A way on from where a carriageway ends, on no map but made up, for there to be one: from its end, on one side of it,
 * to a place on another, coming onto that on one side of it.
 *
 * @param name  what it is called
 * @param lanes how many lanes it has
 * @param from  the carriageway it goes on from
 * @param off   on which side of that
 * @param onto  the one it goes onto
 * @param at    how far along that, in centimetres
 * @param side  on which side of that
 * @param parts how it goes, part after part, as near as it is known before it is worked out
 */
record Turn(String name, int lanes, String from, Side off, String onto, double at, Side side, List<Part> parts)
        implements Scalar {

    /**
     * A part of it that bends one way.
     *
     * @param curvature how sharply: one over the radius in centimetres, to the right above nothing
     * @param length    how long it is, in centimetres
     * @param open      whether its length is to be found, and not kept
     */
    record Part(double curvature, double length, boolean open) implements Scalar {
    }

    Turn {
        parts = List.copyOf(parts);
        if (parts.stream().filter(Part::open).count() != 3) {
            throw new IllegalArgumentException(name + " is to have three lengths found: for how far east it comes, how "
                    + "far north, and which way it heads there");
        }
    }
}
