package melons.innocent.grounds.core;

/**
 * A piece of something solid: all that is under a flat piece for so far straight down.
 *
 * @param top   its top
 * @param thick how far down it goes, in centimetres
 */
public record Cast(Flat top, double thick) {
}
