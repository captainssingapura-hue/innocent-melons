package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Seam;
import melons.innocent.road.design.Worked;
import melons.innocent.road.spec.Governed;
import melons.innocent.road.spec.Road;
import melons.innocent.road.standard.Standards;

import java.util.List;

/**
 * How roads are eased from straight into a bend and out of it again, as their standards have it.
 *
 * @param standards what they are built to
 * @param governed  whose standards those are
 */
record Eases(Standards standards, Governed governed) implements Scalar {

    /** How long each change of {@code road}'s bend is, in order, in centimetres. */
    List<Double> of(final Road road) {
        return new Worked(road, standards.rules(road.asked(), governed).orElseThrow()).bend().seams().stream()
                .map(Seam::length).toList();
    }
}
