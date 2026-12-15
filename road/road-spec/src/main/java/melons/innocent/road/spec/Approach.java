package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;
import java.util.Objects;

/**
 * The way from a road to a junction, a piece of its own between the two: it takes the road from its own slope, bend,
 * falls and widths to those the junction needs at its mouth, so the road keeps to what it was asked to be. Stated,
 * where it is not left to be derived, in part or as a whole.
 */
public sealed interface Approach extends Scalar {

    /**
     * In part: the rest as it is derived.
     *
     * @param landing how long it holds the junction's slope before its mouth, in centimetres
     * @param speed   how fast it is driven, in km/h; unless stated, as its road is
     */
    record Eased(Given<Double> landing, Given<Double> speed) implements Approach {

        public Eased {
            Measure.INSTANCE.least(landing, "a landing");
            Measure.INSTANCE.above(speed, "an approach's speed");
        }
    }

    /**
     * As a whole: section after section, going out from the junction's mouth to its gate, each laying its road's
     * strips: a lane to turn from has its width here, and is nothing wide along the road.
     */
    record Whole(List<Section> sections) implements Approach {

        public Whole {
            sections = List.copyOf(sections);
            if (sections.isEmpty() || sections.stream().anyMatch(s -> s.length().stated().isEmpty())) {
                throw new IllegalArgumentException("an approach stated as a whole, every section's length with it");
            }
        }
    }
}
