package melons.innocent.sound.core;

import java.util.EnumMap;
import java.util.Map;

/**
 * A named setting of how the sound is mixed: how much each kind of sound weighs, a kind not said weighing one. It
 * changes emphasis and never what happens: the voices and their facts are the same under every tuning. A value,
 * handed in to whatever mixes ({@link Mix}); more are made by naming them ({@link Tunings}).
 *
 * @param name    what it is called
 * @param weights how much each kind it says weighs
 */
public record Tuning(String name, Map<Kind, Double> weights) {

    public Tuning {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("a tuning has a name");
        }
        weights.values().forEach(w -> {
            if (!(w >= 0 && w <= 4)) {
                throw new IllegalArgumentException(name + ": a weight of nought to four, not " + w);
            }
        });
        weights = weights.isEmpty() ? Map.of() : Map.copyOf(new EnumMap<>(weights));
    }

    /** How much {@code kind} weighs under it. */
    public double of(final Kind kind) {
        return weights.getOrDefault(kind, 1.0);
    }
}
