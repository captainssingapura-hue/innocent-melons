package melons.innocent.road.sections.town;

import hue.captains.singapura.tao.ontology.Scalar;

/**
 * A way off the first ring up to a junction over it, or from there down on to it.
 *
 * @param place   the junction, by name
 * @param back    whether it is off the ring's way with the clock, or on to that; or else the one against it
 * @param bearing which way it goes out from the junction, in degrees
 * @param leaves  whether it leaves the ring
 */
record Ramp(String place, boolean back, double bearing, boolean leaves) implements Scalar {

    /** What it is called. */
    String name() {
        return place + (leaves ? " off" : " on");
    }

    /** What is said of where it parts from the ring. */
    String where() {
        return leaves ? "where the way off to " + place + " leaves" : "where the way on from " + place + " joins";
    }
}
