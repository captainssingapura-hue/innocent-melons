package melons.innocent.core.working;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.interaction.Action;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.State;
import melons.innocent.core.scene.Umbrella;

import java.util.List;
import java.util.Optional;

/**
 * A piece of furniture as a thing that is worked: whatever it is made of, of a kind in the tree of things, with its
 * places to rest. It has no state of its own: sitting or lying on it changes whoever does so, not it.
 *
 * @param kind  what kind of thing it is
 * @param made  what it is made of
 * @param rests its places to rest
 */
public record Furnished(Node kind, Umbrella made, List<Rest> rests) implements Operated, Rests {

    public Furnished {
        rests = List.copyOf(rests);
    }

    @Override
    public Optional<State> worked(final Action action) {
        return Optional.empty();
    }

    @Override
    public Optional<State> ticked(final double seconds) {
        return Optional.empty();
    }

    @Override
    public Optional<State> held(final double seconds) {
        return Optional.empty();
    }

    @Override
    public Bounds bounds() {
        return made.bounds();
    }

    @Override
    public Optional<Leaf<?>> space() {
        return made.space();
    }

    @Override
    public Optional<Form> form() {
        return made.form();
    }

    @Override
    public List<String> parts(final Bounds where) {
        return made.parts(where);
    }

    @Override
    public Fitted part(final String name) {
        return made.part(name);
    }
}
