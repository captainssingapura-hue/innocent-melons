package melons.innocent.road.spec;

import melons.innocent.road.core.Crossfall;
import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;

/**
 * How one strip is laid at a section: how wide, how it falls across, and what it is built of. Unless stated, it falls
 * as its road's standard has it, from the crown on a straight and into the bend on a curve, and is built so too.
 *
 * @param wide     how wide, in centimetres; nothing where the strip is not there
 * @param fall     how it falls across
 * @param pavement what it is built of
 */
public record Laid(double wide, Given<Crossfall> fall, Given<Pavement> pavement) implements Scalar {

    public Laid {
        Measure.INSTANCE.least(wide, "a strip's width");
        Objects.requireNonNull(fall, "fall");
        Objects.requireNonNull(pavement, "pavement");
    }

    /** So wide, the rest derived. */
    public Laid(final double wide) {
        this(wide, new Given.Derived<>(), new Given.Derived<>());
    }
}
