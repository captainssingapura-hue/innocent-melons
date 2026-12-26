package melons.innocent.core.working;

import com.example.fxsuite.taxonomy.Node;
import melons.innocent.core.interaction.Action;
import melons.innocent.core.scene.State;
import melons.innocent.core.scene.Umbrella;

import java.util.Optional;

/**
 * An umbrella object that can be worked, as it is in the state it is in: a door standing so far open. Asked what comes
 * next it gives that state, and nothing is changed by the asking; no state is as it was designed. It keeps nothing:
 * what state it is in is the scene's to keep.
 */
public interface Operated extends Umbrella {

    /** What kind of thing it is, in the tree of things: what can be done with it is bound to that. */
    Node kind();

    /** Its state once {@code action} has been done with it: as it is, where that is nothing to it. */
    Optional<State> worked(Action action);

    /** Its state a tick of so many {@code seconds} on, with nothing in its way. */
    Optional<State> ticked(double seconds);

    /** Its state a tick of so many {@code seconds} on, something being in its way. */
    Optional<State> held(double seconds);
}
