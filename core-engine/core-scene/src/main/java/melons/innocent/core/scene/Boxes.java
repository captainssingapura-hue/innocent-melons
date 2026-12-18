package melons.innocent.core.scene;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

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

    /** Whether {@code spot} is in one of them, or on its face. */
    public boolean hold(final Spot spot) {
        return all.stream().anyMatch(one -> one.least().across() <= spot.across() && one.least().up() <= spot.up()
                && one.least().along() <= spot.along() && one.most().across() >= spot.across()
                && one.most().up() >= spot.up() && one.most().along() >= spot.along());
    }

    /**
     * Whether {@code box} is inside them, taken together: looked for at its corners and at spots evenly between them,
     * five each way, so a piece of it thinner than a quarter of it may be missed.
     */
    public boolean hold(final Bounds box) {
        final Spot size = box.most().minus(box.least());
        for (int across = 0; across < 5; across++) {
            for (int up = 0; up < 5; up++) {
                for (int along = 0; along < 5; along++) {
                    if (!hold(box.least().plus(new Spot(size.across() * across / 4, size.up() * up / 4,
                            size.along() * along / 4)))) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /** The one box round all of them. */
    public Bounds round() {
        return all.stream().reduce(Bounds::and).orElseThrow();
    }
}
