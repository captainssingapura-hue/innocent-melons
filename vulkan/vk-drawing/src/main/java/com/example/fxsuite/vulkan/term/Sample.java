package com.example.fxsuite.vulkan.term;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * What is given at one point, for Java's working of an expression there: each thing by the name the shader has it
 * by. Never changed: one with something more given is another sample.
 */
public final class Sample {

    private final Map<String, double[]> given;
    /** The pictures that are read there, where any are given. */
    private final Optional<Layers> worn;

    /** A sample with nothing given: enough for an expression of constants alone. */
    public Sample() {
        this(Map.of(), Optional.empty());
    }

    private Sample(final Map<String, double[]> given, final Optional<Layers> worn) {
        this.given = given;
        this.worn = worn;
    }

    /** This, and {@code numbers} given as {@code name}. */
    public Sample with(final String name, final double... numbers) {
        final Map<String, double[]> more = new HashMap<>(given);
        more.put(name, numbers.clone());
        return new Sample(more, worn);
    }

    /** This, and {@code layers} the pictures that are read there ({@link Worn}). */
    Sample wearing(final Layers layers) {
        return new Sample(given, Optional.of(layers));
    }

    /** The pictures that are read there; asking where none were given is a fault as below. */
    Layers worn() {
        return worn.orElseThrow(() -> new IllegalStateException("no pictures were given to be read"));
    }

    /** What was given as {@code name}; asking for what was not given is a fault in whoever sampled, and says so. */
    public double[] given(final String name) {
        final double[] numbers = given.get(name);
        if (numbers == null) {
            throw new IllegalStateException("nothing was given as " + name);
        }
        return numbers.clone();
    }
}
