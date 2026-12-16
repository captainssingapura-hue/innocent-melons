package melons.innocent.core.scene;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.index.Index;
import melons.innocent.core.index.While;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * An umbrella object made of parts, each one itself: a building of its storeys, a storey of its rooms and walls. A few
 * parts are gone through one by one; many are put once into an index of its own.
 */
public final class Made implements Umbrella {

    /** How many parts are still gone through one by one. */
    private static final int FEW = 16;

    private final Bounds bounds;
    private final Optional<Leaf<?>> space;
    private final SortedMap<String, Fitted> parts;
    private final SortedMap<String, Bounds> round = new TreeMap<>();
    private final Index index = new Index();

    /**
     * Made of {@code parts} by their names, reaching as far as they do and at least {@code bounds}, which may take in
     * room that is no part's; and a {@code space} of some kind, where it is one to be in.
     */
    public Made(final Optional<Bounds> bounds, final Optional<Leaf<?>> space, final Map<String, Fitted> parts) {
        this.space = space;
        this.parts = new TreeMap<>(parts);
        this.parts.forEach((name, part) -> round.put(name, part.round()));
        this.bounds = round.values().stream().reduce(Bounds::and).map(all -> bounds.map(all::and).orElse(all))
                .or(() -> bounds).orElseThrow(() -> new IllegalArgumentException("made of nothing, and nowhere"));
        if (round.size() > FEW) {
            round.forEach(index::entered);
        }
    }

    /** No space to be in itself, and as big as its {@code parts}. */
    public Made(final Map<String, Fitted> parts) {
        this(Optional.empty(), Optional.empty(), parts);
    }

    @Override
    public Bounds bounds() {
        return bounds;
    }

    @Override
    public Optional<Leaf<?>> space() {
        return space;
    }

    @Override
    public Optional<Form> form() {
        return Optional.empty();
    }

    @Override
    public List<String> parts(final Bounds where) {
        if (!bounds.overlaps(where)) {
            return List.of();
        }
        if (round.size() > FEW) {
            return List.copyOf(index.within(where, new While()));
        }
        return round.entrySet().stream().filter(part -> part.getValue().overlaps(where)).map(Map.Entry::getKey)
                .toList();
    }

    @Override
    public Fitted part(final String name) {
        return Optional.ofNullable(parts.get(name)).orElseThrow(
                () -> new NoSuchElementException("it has no part called " + name));
    }
}
