package melons.innocent.road.sections;

import melons.innocent.road.spec.Pose;

import java.util.List;
import java.util.OptionalDouble;

/** What can be told of a section from its specification alone, with no land under it and nothing beside it. */
public sealed interface Works permits PlainWorks, ForkWorks, JunctionWorks {

    Section spec();

    /** The ends traffic comes in by, and those it goes out by, each with which road it is of. */
    List<Gate> comes();

    List<Gate> goes();

    /** How far it is through it from one end to another, in centimetres: of a road, along the edge it is told by. */
    double length(String comes, String goes);

    /** How high its surface is at a place on the map, in centimetres; nothing, where it is not. */
    OptionalDouble height(double x, double z);

    /** Every height its surface has there, more than one where it goes over itself. */
    default List<Double> heights(final double x, final double z) {
        return height(x, z).stream().boxed().toList();
    }

    /** Its edge all the way round, places no further apart than {@code apart}, each as high as it is there. */
    List<Pose> outline(double apart);

    /** Its edges but for its ends: each a line that nothing is driven over. */
    List<List<Pose>> sides(double apart);

    /** Every way through it: each lane that comes in, and each that it may go out by. */
    List<Way> ways();

    /** The middle of the lane {@code way} goes by, from where it comes in, places no further apart than that. */
    List<Pose> path(Way way, double apart);

    /** The end traffic comes in by on {@code road}; and the one it goes out by. */
    default End in(final String road) {
        return comes().stream().filter(gate -> gate.road().equals(road)).findFirst().orElseThrow().end();
    }

    default End out(final String road) {
        return goes().stream().filter(gate -> gate.road().equals(road)).findFirst().orElseThrow().end();
    }

    /** An end of it, and which of its roads that is of. */
    record Gate(String road, End end) {
    }
}
