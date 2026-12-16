package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.index.Index;
import melons.innocent.core.index.While;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.SortedMap;
import java.util.SortedSet;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * The world's index: the things that stand in the world itself, each by the upright box round it and all attached to
 * it. It is handed on from one scene to the next, and few roots change from one to the next; so the index they were
 * last put in is kept as it is, and those that have changed since are gone through one by one, until they are many
 * enough for all to be put in a new one.
 */
final class Listing {

    /** How many may have changed, whatever share of them all that is, before all are put in a new index. */
    private static final int FEW = 64;

    private final SortedMap<String, Bounds> boxes;
    private final Index index;
    private final Set<String> since;

    /** No roots. */
    Listing() {
        this(new TreeMap<>(), new Index(), new HashSet<>());
    }

    private Listing(final SortedMap<String, Bounds> boxes, final Index index, final Set<String> since) {
        this.boxes = boxes;
        this.index = index;
        this.since = since;
    }

    /** One like this, to be changed or kept apart from it. */
    Listing copy() {
        final SortedMap<String, Bounds> all = new TreeMap<>(boxes);
        if (since.size() <= Math.max(FEW, all.size() / 8)) {
            return new Listing(all, index, new HashSet<>(since));
        }
        final Index anew = new Index();
        all.forEach(anew::entered);
        return new Listing(all, anew, new HashSet<>());
    }

    /** The root called {@code name}, come or changed, with the box round it and all attached to it. */
    void has(final String name, final Bounds box) {
        if (!box.equals(boxes.put(name, box))) {
            since.add(name);
        }
    }

    /** What is called {@code name} is no root. */
    void lost(final String name) {
        if (boxes.remove(name) != null) {
            since.add(name);
        }
    }

    /** Their names, in order. */
    SortedSet<String> names() {
        return Collections.unmodifiableSortedSet(new TreeSet<>(boxes.keySet()));
    }

    /** Those whose box reaches into {@code where}, in order of name. */
    List<String> within(final Bounds where) {
        final SortedSet<String> found = new TreeSet<>(index.within(where, new While()));
        found.removeAll(since);
        since.stream().filter(name -> Optional.ofNullable(boxes.get(name)).filter(where::overlaps).isPresent())
                .forEach(found::add);
        return List.copyOf(found);
    }
}
