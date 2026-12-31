package melons.innocent.road.sections.listed;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.spec.Requirement;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/**
 * What the classes of road are called where roads are written down: a word to each, that says it to whoever reads it,
 * and nothing of how it is held here.
 *
 * @param named each class by its word
 */
public record Classes(Map<String, Requirement> named) implements Scalar {

    public Classes {
        named = Collections.unmodifiableSortedMap(new TreeMap<>(named));
    }

    String word(final Requirement one) {
        return named.entrySet().stream().filter(entry -> entry.getValue().equals(one)).map(Map.Entry::getKey)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("there is no word for the class " + one));
    }

    Requirement of(final String word) {
        return Optional.ofNullable(named.get(word)).orElseThrow(() -> new IllegalArgumentException(
                "no class of road is called " + word));
    }
}
