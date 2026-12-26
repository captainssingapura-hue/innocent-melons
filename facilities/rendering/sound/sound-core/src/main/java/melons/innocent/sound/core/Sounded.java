package melons.innocent.sound.core;

/**
 * What a voice gives for a step: its state after it, and the step's samples.
 *
 * @param state the voice's state after the step
 * @param block the step's samples
 * @param <S>   the voice's state
 */
public record Sounded<S>(S state, Block block) {
}
