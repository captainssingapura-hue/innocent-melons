package melons.innocent.core.scene;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * An umbrella object with no parts: one box, solid or a space to be in. A cup is one, and a table that nobody looks
 * closer at, and the open air over a piece of ground.
 *
 * @param bounds the box
 * @param space  what kind of space it is to be in, if it is one
 */
public record Plain(Bounds bounds, Optional<Leaf<?>> space) implements Umbrella {

    /** Solid. */
    public Plain(final Bounds bounds) {
        this(bounds, Optional.empty());
    }

    /** A space to be in, of the kind {@code space}. */
    public Plain(final Bounds bounds, final Leaf<?> space) {
        this(bounds, Optional.of(space));
    }

    @Override
    public List<String> parts(final Bounds where) {
        return List.of();
    }

    @Override
    public Fitted part(final String name) {
        throw new NoSuchElementException("it has no parts, and so none called " + name);
    }
}
