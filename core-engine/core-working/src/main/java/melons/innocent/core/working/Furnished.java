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
 * places to rest. It has no state of its own beyond what it is made of has: sitting or lying on it changes whoever does so, not it.
 *
 * @param kind  what kind of thing it is
 * @param made  what it is made of
 * @param rests its places to rest
 * @param state the state of what it is made of, where that has one: a carrier's doors shut, say
 */
public record Furnished(Node kind, Umbrella made, List<Rest> rests, Optional<State> state)
        implements Operated, Rests {

    public Furnished {
        rests = List.copyOf(rests);
    }

    /** As it is designed. */
    public Furnished(final Node kind, final Umbrella made, final List<Rest> rests) {
        this(kind, made, rests, Optional.empty());
    }

    /** What it is made of in {@code other} state, which is all the state it has: it keeps that from tick to tick. */
    @Override
    public Umbrella as(final State other) {
        return new Furnished(kind, made.as(other), rests, Optional.of(other));
    }

    @Override
    public Optional<State> worked(final Action action) {
        return Optional.empty();
    }

    @Override
    public Optional<State> ticked(final double seconds) {
        return state;
    }

    @Override
    public Optional<State> held(final double seconds) {
        return state;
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
