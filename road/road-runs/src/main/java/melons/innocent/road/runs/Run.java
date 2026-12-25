package melons.innocent.road.runs;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.standard.ski.SkiRun;

import java.util.List;

/**
 * A run as whoever skis it knows it: a name, the code on its signs, the class it is marked as, and the stretches it
 * goes along, from its top down.
 *
 * @param name      what it is called, its own in its area
 * @param code      what its signs say, if anything
 * @param marked    the class it is marked as
 * @param stretches the stretches it goes along, in order
 */
public record Run(String name, String code, SkiRun marked, List<String> stretches) implements Scalar {

    public Run {
        stretches = List.copyOf(stretches);
        if (name == null || name.isBlank() || code == null || marked == null || stretches.isEmpty()) {
            throw new IllegalArgumentException("a run has a name, is marked, and goes along a stretch: " + name);
        }
    }
}
