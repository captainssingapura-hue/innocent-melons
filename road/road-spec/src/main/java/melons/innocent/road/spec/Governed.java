package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.time.Year;
import java.util.Objects;

/**
 * Whose standards roads are built to, and as they stood in which year: so a standard made over since changes no road
 * already laid out.
 *
 * @param by whose
 * @param in as of when
 */
public record Governed(Authority by, Year in) implements Scalar {

    public Governed {
        Objects.requireNonNull(by, "by");
        Objects.requireNonNull(in, "in");
    }
}
