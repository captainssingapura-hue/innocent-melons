package melons.innocent.grounds.roads;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;

import java.util.List;

/**
 * The groundwork under a section of road, as specified: the bed the section lies on, told across it at places along
 * it; how the sides go up where it is dug in and down where it is banked up, and how far; and how far down its own
 * earth goes. This is all of it, out to where it meets the land: it is written beforehand with the land in mind, and
 * asks nothing of the land. In metres, and over the sea.
 *
 * @param name    the section it is for
 * @param crosses the bed, across, from where it begins to where it ends
 * @param dug     its sides where it is dug in
 * @param banked  its sides where it is banked up
 * @param foot    how far down its own earth goes
 */
public record Bed(String name, List<Cross> crosses, Side dug, Side banked, double foot) implements Scalar {

    private static final double METRE = 100;

    /** A place on the map, east and north of its middle, and how high. */
    public record Place(double x, double z, double up) implements Scalar {

        /** In the engine's own measure: centimetres. */
        public Spot spot() {
            return new Spot(x * METRE, up * METRE, z * METRE);
        }
    }

    /** The bed across, from its left edge to its right, the way the road goes. */
    public record Cross(Place left, Place right) implements Scalar {
    }

    /**
     * How its sides go.
     *
     * @param steep how far up or down for a metre out
     * @param out   how far out they go at most: they have met the land by then
     */
    public record Side(double steep, double out) implements Scalar {

        public Side {
            if (!(steep > 0 && out > 0)) {
                throw new IllegalArgumentException("a side goes out, and up or down");
            }
        }
    }

    public Bed {
        crosses = List.copyOf(crosses);
        if (crosses.size() < 2) {
            throw new IllegalArgumentException("the bed of " + name + " is told across at two places at least");
        }
    }

    /** Where its own frame begins: the left edge of where it begins, in centimetres and over the sea. */
    public Spot begins() {
        return crosses.getFirst().left().spot();
    }
}
