package melons.innocent.driving.guidance;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.sections.Way;

/**
 * Where on the roads a car is. In centimetres.
 *
 * @param of      the road it is on, or the intersection
 * @param section the section, by name
 * @param way     the way through that it is on: in which lane, the first the leftmost, and between which ends
 * @param along   how far it has come from the end it came in by
 * @param length  how long the section is that way
 * @param off     how far it is from the middle of its lane
 * @param up      how high the road is there
 * @param with    whether it heads as the traffic there goes; or else against it
 */
public record Spot(String of, String section, Way way, double along, double length, double off, double up,
                   boolean with) implements Scalar {
}
