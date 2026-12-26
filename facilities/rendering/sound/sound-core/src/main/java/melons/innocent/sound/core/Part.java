package melons.innocent.sound.core;

/**
 * One voice's step in a mix: what kind of sound it is, and its samples.
 *
 * @param kind  what kind of sound it is
 * @param block its samples
 */
public record Part(Kind kind, Block block) {
}
