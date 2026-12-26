package melons.innocent.ropeways.scene;

import com.example.fxsuite.taxonomy.Leaf;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.State;
import melons.innocent.core.scene.Umbrella;

import java.util.List;
import java.util.Optional;

/**
 * A carrier whose doors open and shut: as it is designed its doors are open, and whoever is on a platform beside it
 * steps in or out; in the state {@link Shut} it is the same carrier with its doorway closed by a solid, so nobody
 * leaves it on the way. Both are of the same bounds.
 *
 * @param open it with its doors open
 * @param shut it with its doors shut
 */
public record Doored(Umbrella open, Umbrella shut) implements Umbrella {

    /** A carrier's doors being shut: all there is to say of it that its design does not. */
    public record Shut() implements State {
    }

    @Override
    public Bounds bounds() {
        return shut.bounds();
    }

    @Override
    public Optional<Leaf<?>> space() {
        return open.space();
    }

    @Override
    public Optional<Form> form() {
        return open.form();
    }

    @Override
    public Umbrella as(final State state) {
        return state instanceof Shut ? shut : this;
    }

    @Override
    public List<String> parts(final Bounds where) {
        return open.parts(where);
    }

    @Override
    public Fitted part(final String name) {
        return open.part(name);
    }
}
