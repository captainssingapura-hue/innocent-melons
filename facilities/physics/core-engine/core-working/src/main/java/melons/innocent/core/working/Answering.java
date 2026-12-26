package melons.innocent.core.working;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.State;
import melons.innocent.core.scene.Umbrella;

import java.util.Optional;

/**
 * An umbrella object that is asked for something and takes its own time over it: a lift, to come or to go to a floor.
 * Being asked changes only what it is yet to do; what then moves it is its own motion. How somebody came to ask, by a
 * key, a typed word or one day a button, is nothing to it.
 */
public interface Answering extends Umbrella {

    /** What may be asked of it by hands at {@code spot} of its own frame; nothing, where they are at none of it. */
    Optional<Asking> at(Spot spot);

    /** It asked by hands there, with {@code word} where one is wanted. */
    Answer asked(Spot spot, String word);

    /**
     * What came of asking.
     *
     * @param state its state from now on; nothing, where it is to stay as it is
     * @param said  what there is to say to whoever asked: why it cannot be, or nothing
     */
    record Answer(Optional<State> state, String said) {
    }
}
