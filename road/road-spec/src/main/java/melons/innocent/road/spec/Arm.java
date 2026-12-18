package melons.innocent.road.spec;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;
import java.util.Objects;

/**
 * An arm of a junction: one street coming to it, with a mouth for each road of it that ends there. A street whose two
 * ways are roads of their own has two, side by side, what parts them between.
 *
 * @param name   what it is called, its own at its junction
 * @param mouths its mouths, going round the junction with the clock
 * @param corner how far round the corner is to the next arm going so, in centimetres; unless stated, as both their
 *               roads' standards have it
 */
public record Arm(String name, List<Mouth> mouths, Given<Double> corner) implements Scalar {

    public Arm {
        Measure.INSTANCE.named(name, "an arm");
        mouths = List.copyOf(mouths);
        Measure.INSTANCE.above(corner, "a corner's radius");
        Objects.requireNonNull(corner, "corner");
        if (mouths.isEmpty()) {
            throw new IllegalArgumentException("some road ends at " + name);
        }
    }

    /** With these mouths, its corner derived. */
    public Arm(final String name, final List<Mouth> mouths) {
        this(name, mouths, new Given.Derived<>());
    }

    /** A street of one road, its arm and its mouth called alike. */
    public Arm(final Mouth mouth) {
        this(mouth.name(), List.of(mouth));
    }
}
