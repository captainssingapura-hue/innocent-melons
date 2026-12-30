package melons.innocent.grounds.works;

import melons.innocent.grounds.core.Dug;
import melons.innocent.grounds.core.growing.Claim;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.DoubleFunction;
import java.util.stream.Stream;

/**
 * What there is on a land besides the buildings sited on it, as far as the land is concerned.
 *
 * @param dug   what is dug for it
 * @param told  the same, told so many centimetres off itself at most
 * @param takes what ground each groundwork of it takes, by its name
 */
record Alongside(List<Dug> dug, DoubleFunction<List<Dug>> told, Map<String, Claim> takes) {

    /** Nothing. */
    Alongside() {
        this(List.of(), off -> List.of());
    }

    /** What is laid along it, {@code told} saying what is dug for that as coarsely as it is asked. */
    Alongside(final List<Stretch> stretches, final DoubleFunction<List<Dug>> told) {
        this(stretches.stream().flatMap(one -> one.dug().stream()).toList(), told, new LinkedHashMap<>());
        stretches.forEach(one -> takes.put(one.name(), one.takes()));
    }

    /** All that is dug for it, and then {@code more}. */
    List<Dug> and(final List<Dug> more) {
        return Stream.concat(dug.stream(), more.stream()).toList();
    }

    /** The same, what is dug for it told so far off itself at most; {@code more} is as it is. */
    List<Dug> and(final List<Dug> more, final double off) {
        return Stream.concat(told.apply(off).stream(), more.stream()).toList();
    }
}
