package melons.innocent.sound.core;

import melons.innocent.core.tick.Tick;

/**
 * What a thing sounds like: a pure function from its own state before a step, what it was said to be at the step
 * before and what it is said to be at this one, and which step this is, to its state after and the step's samples.
 * The facts are eased across the step's samples, so nothing clicks where they change; chance comes of the step's
 * number and a seed; nothing is read from a clock; and the same state and facts give the same samples on every
 * machine. A voice keeps nothing: whoever plays it keeps its state ({@link Playing}).
 *
 * @param <F> what it is told: its facts at a step
 * @param <S> its state between steps, a value
 */
public interface Voice<F, S> {

    /** Its state before it has ever sounded. */
    S rest();

    /** The step {@code tick}: from {@code before}, told {@code was} at the step before and {@code now} at this one. */
    Sounded<S> sounded(S before, F was, F now, Tick tick);
}
