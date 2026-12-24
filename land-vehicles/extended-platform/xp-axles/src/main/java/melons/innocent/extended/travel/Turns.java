package melons.innocent.extended.travel;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * How far round each shaft of something running has gone, in turns, by what it is called.
 *
 * @param made the turns each has made; one not in it, none
 */
public record Turns(Map<String, Double> made) {

    public Turns {
        made = Collections.unmodifiableMap(new LinkedHashMap<>(made));
    }

    /** None made. */
    public Turns() {
        this(Map.of());
    }

    /** How many {@code shaft} has made. */
    public double of(final String shaft) {
        return made.getOrDefault(shaft, 0.0);
    }

    /** {@code seconds} on, each going at its {@code speeds}, in turns a minute. */
    public Turns on(final Map<String, Double> speeds, final double seconds) {
        final Map<String, Double> all = new LinkedHashMap<>(made);
        speeds.forEach((shaft, speed) -> all.merge(shaft, speed / 60 * seconds, Double::sum));
        return new Turns(all);
    }
}
