package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Laid;
import melons.innocent.road.spec.Strip;
import melons.innocent.road.spec.Strips;
import melons.innocent.road.standard.common.CommonRoad;
import melons.innocent.road.survey.Gathering;

import java.util.ArrayList;
import java.util.List;

/**
 * A made-up street: its two ways roads of their own, each with its line along its inner edge, the side towards the
 * other.
 *
 * @param name  what it is called
 * @param asked what class of road both are
 * @param lanes how many lanes each way has
 * @param gap   how far apart the two are, in centimetres
 */
record Street(String name, CommonRoad.Street asked, int lanes, double gap) implements Scalar {

    private static final double LANE = 350;
    private static final double SHOULDER = 50;

    /** What each way is called: the one that goes the way the street is drawn, and the one that comes back. */
    String there() {
        return name + " 1";
    }

    String back() {
        return name + " 2";
    }

    /** What the mouth is called that one of them goes out by, and comes in by. */
    String out(final String road) {
        return road + " out";
    }

    String in(final String road) {
        return road + " in";
    }

    double wide() {
        return 2 * SHOULDER + lanes * LANE;
    }

    /** The strips of each way, left to right, keeping right. */
    Strips strips() {
        final List<Strip> strips = new ArrayList<>(List.of(new Strip.Shoulder("inner")));
        for (int k = 1; k <= lanes; k++) {
            strips.add(new Strip.Lane("lane " + k, Strip.Way.WITH));
        }
        strips.add(new Strip.Shoulder("outer"));
        return new Strips(strips, 0);
    }

    List<Laid> laid() {
        final List<Laid> laid = new ArrayList<>(List.of(new Laid(SHOULDER)));
        for (int k = 0; k < lanes; k++) {
            laid.add(new Laid(LANE));
        }
        laid.add(new Laid(SHOULDER));
        return laid;
    }

    /**
     * It as it comes to a junction, going out {@code bearing}: what comes in on the left of one who looks out along it,
     * and what goes out on the right. Whether it {@code begins} there, as it is drawn, says which is which.
     */
    Gathering.Street at(final String arm, final double bearing, final boolean begins, final double corner) {
        return new Gathering.Street(arm, bearing, List.of(
                new Gathering.Way(in(begins ? back() : there()), -gap / 2, -wide(), 0),
                new Gathering.Way(out(begins ? there() : back()), gap / 2, 0, wide())), corner);
    }
}
