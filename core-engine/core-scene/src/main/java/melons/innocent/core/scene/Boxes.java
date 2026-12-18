package melons.innocent.core.scene;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;

import java.util.List;

/**
 * A thing as a few boxes in its own frame that all of it is inside: the answer to the first, coarse look for what may
 * be met, seen or wanted. It may be more than the thing and is never less, so that what misses every box misses the
 * thing.
 */
public record Boxes(List<Bounds> all) implements Scalar {

    public Boxes {
        all = List.copyOf(all);
        if (all.isEmpty()) {
            throw new IllegalArgumentException("a thing is inside one box at least");
        }
    }

    /** Whether {@code box} is wholly inside one of them. */
    public boolean hold(final Bounds box) {
        return all.stream().anyMatch(one -> one.least().across() <= box.least().across()
                && one.least().up() <= box.least().up() && one.least().along() <= box.least().along()
                && one.most().across() >= box.most().across() && one.most().up() >= box.most().up()
                && one.most().along() >= box.most().along());
    }

    /** The one box round all of them. */
    public Bounds round() {
        return all.stream().reduce(Bounds::and).orElseThrow();
    }
}
