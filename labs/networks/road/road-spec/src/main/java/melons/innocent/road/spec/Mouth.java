package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.Objects;

/**
 * Where one road ends at a junction: a cut straight across it. Which road, the road says ({@link End.Gate}).
 *
 * @param name     what it is called, its own at its junction
 * @param x        how far across the map the road's line is there from the junction's middle, in centimetres
 * @param z        and how far along it
 * @param facing   which way the road goes out from there, in degrees round from along the map toward across it
 * @param approach the way to it from its road
 */
public record Mouth(String name, double x, double z, double facing, Given<Approach> approach) implements Scalar {

    public Mouth {
        Measure.INSTANCE.named(name, "a mouth");
        Measure.INSTANCE.some(x, "a mouth across from its junction's middle");
        Measure.INSTANCE.some(z, "a mouth along from its junction's middle");
        Measure.INSTANCE.some(facing, "which way a mouth faces");
        Objects.requireNonNull(approach, "approach");
    }

    /** There and facing so, the rest derived. */
    public Mouth(final String name, final double x, final double z, final double facing) {
        this(name, x, z, facing, new Given.Derived<>());
    }
}
