package melons.innocent.grounds.works;

import melons.innocent.grounds.core.Dug;
import melons.innocent.grounds.core.growing.Claim;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What there is on a land besides the buildings sited on it, as far as the land is concerned.
 *
 * @param dug   what is dug for it
 * @param takes what ground each groundwork of it takes, by its name
 */
record Alongside(List<Dug> dug, Map<String, Claim> takes) {

    /** Nothing. */
    Alongside() {
        this(List.of());
    }

    /** What is laid along it. */
    Alongside(final List<Stretch> stretches) {
        this(stretches.stream().flatMap(one -> one.dug().stream()).toList(), new LinkedHashMap<>());
        stretches.forEach(one -> takes.put(one.name(), one.takes()));
    }
}
