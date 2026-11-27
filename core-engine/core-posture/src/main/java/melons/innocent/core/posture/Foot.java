package melons.innocent.core.posture;

import melons.innocent.core.motion.Spot;

/**
 * A foot, as a posture says it, in the body's own frame: across is to the body's right, up is up, along is ahead.
 *
 * @param bears  how much it bears on the ground, of one: nothing, where it swings clear or has no ground within a
 *               step
 * @param ahead  how far ahead of the body's middle it is, in centimetres; less than nothing, behind
 * @param aside  how far to the right of the body's middle it is: less than nothing, to the left
 * @param rise   how much higher its ground is than the ground under the body's middle; less than nothing, lower
 * @param lifted how far over its own ground its sole is, swinging: nothing, where it bears
 * @param faces  which way the surface under it faces, one long: straight up, where it is level
 */
public record Foot(double bears, double ahead, double aside, double rise, double lifted, Spot faces) {

    /** A foot so far aside with no ground under it: bearing nothing, level with the body's middle. */
    public Foot(final double aside) {
        this(0, 0, aside, 0, 0, new Spot(0, 1, 0));
    }

    /** This foot so much of the way toward how {@code next} has it, of one. */
    public Foot toward(final Foot next, final double share) {
        return new Foot(bears + (next.bears - bears) * share, ahead + (next.ahead - ahead) * share,
                aside + (next.aside - aside) * share, rise + (next.rise - rise) * share,
                lifted + (next.lifted - lifted) * share, faces.plus(next.faces.minus(faces).times(share)).unit());
    }
}
