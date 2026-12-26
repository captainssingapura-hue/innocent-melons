package melons.innocent.core.scene;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * An umbrella object with no parts: one solid of whatever shape, or one space to be in. A cup is one, and a spiral
 * ramp, and the open air over a piece of ground.
 *
 * @param bounds the box round it
 * @param form   its shape, if it is solid
 * @param space  what kind of space it is to be in, if it is one
 */
public record Plain(Bounds bounds, Optional<Form> form, Optional<Leaf<?>> space) implements Umbrella {

    /** A solid box. */
    public Plain(final Bounds bounds) {
        this(bounds, new Boxed(bounds));
    }

    /** A solid of the shape {@code form}, all of it within {@code bounds}. */
    public Plain(final Bounds bounds, final Form form) {
        this(bounds, Optional.of(form), Optional.empty());
    }

    /** A space to be in, of the kind {@code space}. */
    public Plain(final Bounds bounds, final Leaf<?> space) {
        this(bounds, Optional.empty(), Optional.of(space));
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
