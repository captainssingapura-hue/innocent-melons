package com.example.fxsuite.taxonomy;

import java.util.ArrayList;
import java.util.List;

/**
 * A design of a kind: one way a thing of that kind is built and looks. The kind says how the engines handle it, and
 * what sorts of part it has; the design says what those are here. So two makes of car are two designs of one kind.
 *
 * <p>It is no node of the tree its kind is in, which is the engines' and seldom changes: a design may be written
 * anywhere, by whoever makes it, and what there are is in a catalogue. But it is walked from as if it were under its
 * kind, so whatever is said of the kind, or of any branch over it, is true of it too ({@link #answer}).
 *
 * @param <K> the kind it is a design of
 */
public interface Design<K extends Leaf<?>> extends Concrete {

    /** The kind it is a design of. */
    @Override
    K kind();

    /** It, its kind, and its kind's ancestors, up to the root. */
    @Override
    default List<Node> lineage() {
        final List<Node> lineage = new ArrayList<>(List.of(this));
        lineage.addAll(kind().lineage());
        return lineage;
    }
}
