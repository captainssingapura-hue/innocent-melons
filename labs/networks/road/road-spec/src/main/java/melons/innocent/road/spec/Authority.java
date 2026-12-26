package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;
import java.util.Optional;

/**
 * Who governs roads: a country's, a province's, a city's. Within another, what it does not say for itself the other
 * says for it.
 *
 * @param name   what it is called
 * @param within the one it is within; none, if it answers to nobody
 * @param keeps  which side its traffic keeps to
 */
public record Authority(String name, Optional<Authority> within, Side keeps) implements Scalar {

    public Authority {
        Measure.INSTANCE.named(name, "an authority");
        Objects.requireNonNull(within, "within");
        Objects.requireNonNull(keeps, "keeps");
    }
}
