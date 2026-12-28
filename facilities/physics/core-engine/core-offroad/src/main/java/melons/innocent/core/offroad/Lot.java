package melons.innocent.core.offroad;

import melons.innocent.core.motion.Spot;

/**
 * Where some of a vehicle's bodywork is, as whoever asks what may touch it needs it: all of it is in a box, turned as
 * the vehicle is, and in a ball about the same middle. In metres, in the world's frame.
 *
 * @param middle the middle of both
 * @param across from there to the middle of the box's right side
 * @param up     to that of its top
 * @param along  to that of its front
 * @param reach  how far the ball reaches
 */
public record Lot(Spot middle, Spot across, Spot up, Spot along, double reach) {

    /** How far it reaches at the most in the way {@code out}, which is one long. */
    double toward(final Spot out) {
        return Math.min(reach, Math.abs(across.dot(out)) + Math.abs(up.dot(out)) + Math.abs(along.dot(out)));
    }
}
