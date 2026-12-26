package melons.innocent.road.sections;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Requirement;

import java.util.List;

/**
 * An intersection, as a concept on a network: where roads connect, so that traffic may go from one to another. It lies
 * on those roads, which go on through it. Its works, forks, slips and loops among them, are of it and of none of them.
 *
 * @param name  what it is called
 * @param on    the roads it lies on, by name, the one that passes under the others first
 * @param asked what class of road its slips are, unless one says otherwise
 */
public record Intersection(String name, List<String> on, Requirement asked) implements Scalar {

    public Intersection {
        on = List.copyOf(on);
        if (on.stream().distinct().count() < 2) {
            throw new IllegalArgumentException(name + " is where roads connect, and lies on two at least: " + on);
        }
    }
}
