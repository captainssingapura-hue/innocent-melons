package com.example.fxsuite.catalogue;

import com.example.fxsuite.taxonomy.Design;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

/**
 * One thing in the catalogue: what it is called, the design it is, what is to be said of it, and what it gives. A
 * design made in more than one way, a house of rooms and a house of containers, is as many entries, each called
 * something of its own.
 *
 * <p>Whoever makes a thing says its entry, beside its code. Who knows more of it, how it is driven or how it stands,
 * gives that besides ({@link #giving}), and what comes of it is the one entry for it.
 *
 * @param name   what it is called
 * @param design the design it is
 * @param said   what it is, in a sentence or two
 * @param gives  what it gives, by which
 */
public record Entry(String name, Design<?> design, String said, Map<Gives, Given<?>> gives) {

    public Entry {
        gives = Map.copyOf(gives);
    }

    /** One that gives nothing yet. */
    public Entry(final String name, final Design<?> design, final String said) {
        this(name, design, said, Map.of());
    }

    /** The same, giving {@code what} too, handed over {@code as} that and made when asked for; refused, if it did. */
    public <T> Entry giving(final Gives what, final Class<T> as, final Supplier<? extends T> made) {
        if (gives.containsKey(what)) {
            throw new IllegalArgumentException(name + " gives " + what.said() + " already");
        }
        final Map<Gives, Given<?>> more = new EnumMap<>(Gives.class);
        more.putAll(gives);
        more.put(what, new Given<>(as, made));
        return new Entry(name, design, said, more);
    }

    /** Its {@code what}, made, as {@code as}; nothing, where it gives none or gives it as something else. */
    public <T> Optional<T> given(final Gives what, final Class<T> as) {
        return Optional.ofNullable(gives.get(what)).filter(given -> as.isAssignableFrom(given.as()))
                .map(given -> as.cast(given.had()));
    }

    /** What it does not give. */
    public Set<Gives> gaps() {
        final Set<Gives> gaps = EnumSet.allOf(Gives.class);
        gaps.removeAll(gives.keySet());
        return gaps;
    }
}
