package melons.innocent.grounds.leaves;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.grounds.climate.Climate;

import java.util.Optional;

/** The climate of a place, where one is known. */
public record KnownClimate(Optional<Climate> climate) implements Scalar {

    /** None that is known. */
    public KnownClimate() {
        this(Optional.empty());
    }
}
