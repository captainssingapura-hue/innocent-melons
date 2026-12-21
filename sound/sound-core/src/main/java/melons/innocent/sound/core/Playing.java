package melons.innocent.sound.core;

import melons.innocent.core.tick.Tick;

/**
 * A voice being played, step by step: the keeper of its state and of what it was last told, as a world is the keeper
 * of its state. Each step it hands the voice its state and the facts before and now, and keeps what comes back. One
 * thread plays it.
 *
 * @param <F> what the voice is told
 * @param <S> its state
 */
public final class Playing<F, S> {

    private final Voice<F, S> voice;
    private S state;
    private F was;

    /** {@code voice} from rest, told {@code first} before its first step. */
    public Playing(final Voice<F, S> voice, final F first) {
        this(voice, voice.rest(), first);
    }

    /** {@code voice} taken up again from {@code state}, kept, having last been told {@code was}. */
    public Playing(final Voice<F, S> voice, final S state, final F was) {
        this.voice = voice;
        this.state = state;
        this.was = was;
    }

    /** The step {@code tick}, told {@code now}: its samples. */
    public Block next(final F now, final Tick tick) {
        final Sounded<S> sounded = voice.sounded(state, was, now, tick);
        state = sounded.state();
        was = now;
        return sounded.block();
    }

    /** Its state as it now stands, to be kept. */
    public S state() {
        return state;
    }

    /** What it was last told. */
    public F was() {
        return was;
    }
}
