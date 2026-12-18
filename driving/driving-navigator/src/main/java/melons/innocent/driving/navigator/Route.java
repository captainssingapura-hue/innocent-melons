package melons.innocent.driving.navigator;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;

/**
 * A way from one place to another: the legs driven, one after another, each going on into the next at a fork or
 * through a junction.
 *
 * @param legs   them, in order
 * @param via    where each goes on into the next: the fork or junction, by name; one fewer than the legs
 * @param length how long it is, all told, in centimetres
 * @param time   how long it takes, driven as fast as each road is made for, in seconds
 */
public record Route(List<Leg> legs, List<String> via, double length, double time) implements Scalar {

    public Route {
        legs = List.copyOf(legs);
        via = List.copyOf(via);
        if (legs.isEmpty() || via.size() != legs.size() - 1) {
            throw new IllegalArgumentException("a route is legs, each but the last going on into the next somewhere: "
                    + legs + " " + via);
        }
    }
}
