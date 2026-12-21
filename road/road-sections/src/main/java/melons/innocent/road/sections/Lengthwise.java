package melons.innocent.road.sections;

import melons.innocent.road.spec.Pose;

import java.util.List;

/** What can be told of a section that goes along one way, however it widens or parts: so far along it, all across. */
public sealed interface Lengthwise extends Works permits PlainWorks, ForkWorks {

    /** How far on it goes, along the edge it is told by, in centimetres. */
    double length();

    /**
     * Its surface from so far along it to so far, the way its traffic goes: lines beside each other from its left edge
     * to its right, between which it is straight across, all told at the same places, no further apart than
     * {@code apart}.
     */
    List<List<Pose>> lines(double apart, double from, double to);
}
