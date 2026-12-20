package melons.innocent.road.sections.dressing;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.standard.defaults.Common;

import java.util.Objects;
import java.util.Optional;

/**
 * What a road has along one of its edges, outside the pavement: a kerb, and what stands beyond that.
 *
 * @param kerb  a kerb, if there is one
 * @param guard what stands beyond it, by what carries the road there: a road says it for each, since it does not know
 *              which it is on
 */
public record Edging(Optional<Kerb> kerb, Common<Guard> guard) implements Scalar {

    public Edging {
        Objects.requireNonNull(kerb, "kerb");
        Objects.requireNonNull(guard, "guard");
    }

    /** Nothing at all. */
    public Edging() {
        this(Optional.empty(), new Common<>(new Guard.Nothing(), new Guard.Nothing(), new Guard.Nothing(),
                new Guard.Nothing()));
    }

    /** The same but for its kerb. */
    public Edging with(final Optional<Kerb> other) {
        return new Edging(other, guard);
    }

    /** The same but for what stands beyond it. */
    public Edging with(final Common<Guard> other) {
        return new Edging(kerb, other);
    }
}
