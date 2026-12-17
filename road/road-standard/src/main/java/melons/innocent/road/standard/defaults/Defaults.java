package melons.innocent.road.standard.defaults;
import melons.innocent.road.spec.CarrierType;
import melons.innocent.road.spec.Requirement;
import melons.innocent.road.spec.SectionValues;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.stream.Stream;

/**
 * All that is said of one kind of thing, by all who may say it, the nearest first. {@link Lookup} asks them in turn.
 *
 * @param sections what is said of sections of roads, whatever carries them
 * @param roads    what is said of whole roads, by name
 * @param types    what standards say of their classes
 * @param common   what is so where nobody says anything
 * @param <T>      what is said
 */
public record Defaults<T>(SectionValues<T> sections, Map<String, ByCarrier<T>> roads, List<TypeDefaults<?, T>> types,
                          Common<T> common) {

    public Defaults {
        Objects.requireNonNull(sections, "sections");
        Objects.requireNonNull(common, "common");
        // in the order of their names, the same on every machine
        roads = Collections.unmodifiableSortedMap(new TreeMap<>(roads));
        types = List.copyOf(types);
    }

    /** Everything said by anybody, each once, the nearest first: whatever there may come to be an answer of. */
    public List<T> every() {
        return Stream.of(sections.said().stream().map(SectionValues.Said::value),
                roads.values().stream().flatMap(said -> said.said().values().stream()),
                types.stream().flatMap(this::said),
                Arrays.stream(CarrierType.values()).map(common::on)).flatMap(some -> some).distinct().toList();
    }

    private <A extends Requirement> Stream<T> said(final TypeDefaults<A, T> by) {
        return by.standard().every().stream().flatMap(asked -> by.of(asked).said().values().stream());
    }
}
