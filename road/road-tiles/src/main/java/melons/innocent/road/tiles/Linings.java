package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Lining;
import melons.innocent.road.spec.SectionValues;

import java.util.List;
import java.util.Optional;

/**
 * What tunnels' walls are lined with, where it is said of a section of road.
 *
 * @param said it
 */
public record Linings(SectionValues<Lining> said) implements Scalar {

    /** None said: every wall as it was built. */
    public Linings() {
        this(new SectionValues<>());
    }

    /** Every course there is in any of them, each once: what there is to be a look of. */
    public List<Lining.Course> courses() {
        return said.said().stream().flatMap(one -> one.value().courses().stream()).distinct().toList();
    }

    /**
     * What is on the wall behind {@code barrier}, along {@code road}: nothing, out of a tunnel or where none is said.
     */
    Optional<Lining> on(final String road, final Barrier barrier) {
        return barrier.on() == Carried.TUNNEL ? said.at(road, (barrier.one().s() + barrier.other().s()) / 2)
                : Optional.empty();
    }
}
