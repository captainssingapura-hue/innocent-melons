package melons.innocent.core.scene;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.List;
import java.util.Optional;

/**
 * An umbrella object told what it is made of: the very same object, which besides says at any spot of its surface what
 * is there. Said once of a whole thing, it holds for every part of it that says nothing of itself.
 *
 * @param umbrella the object
 * @param stuff    what it is made of, spot by spot, in its own frame
 */
public record Clad(Umbrella umbrella, Stuff stuff) implements Umbrella {

    @Override
    public Bounds bounds() {
        return umbrella.bounds();
    }

    @Override
    public Optional<Leaf<?>> space() {
        return umbrella.space();
    }

    @Override
    public Optional<Form> form() {
        return umbrella.form();
    }

    @Override
    public Umbrella as(final State state) {
        return new Clad(umbrella.as(state), stuff);
    }

    @Override
    public List<String> parts(final Bounds where) {
        return umbrella.parts(where);
    }

    @Override
    public Fitted part(final String name) {
        return umbrella.part(name);
    }

    @Override
    public Optional<Node> madeOf(final Spot spot) {
        return stuff.at(spot);
    }
}
