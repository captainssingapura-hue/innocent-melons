package melons.innocent.road.standard.defaults;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.CarrierType;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * What is said for some types of carrier. For the others nothing is, and the next is to be asked.
 *
 * @param said what is said for each
 * @param <T>  what that is
 */
public record ByCarrier<T>(Map<CarrierType, T> said) implements Scalar {

    public ByCarrier {
        // in the order there is of them, the same on every machine
        said = Collections.unmodifiableSortedMap(new TreeMap<>(said));
    }

    /** Nothing said for any. */
    public ByCarrier() {
        this(new TreeMap<>());
    }

    /** The same said for all. */
    public ByCarrier(final T value) {
        this(Arrays.stream(CarrierType.values()).collect(Collectors.toMap(on -> on, on -> value)));
    }

    /** What is said for {@code on}, if anything. */
    public Optional<T> on(final CarrierType on) {
        return Optional.ofNullable(said.get(on));
    }
}
