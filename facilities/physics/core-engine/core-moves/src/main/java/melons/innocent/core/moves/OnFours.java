package melons.innocent.core.moves;

import melons.innocent.core.motion.Carried;
import melons.innocent.core.motion.Spot;

/**
 * A long body on its feet, as one tick leaves it.
 *
 * @param middle where the middle of it is over the ground, as high as midway between its two pairs of feet
 * @param yaw    which way it faces, in degrees
 * @param going  how it goes over the ground, in centimetres a second
 * @param front  its front pair of feet
 * @param rear   its rear pair
 */
public record OnFours(Spot middle, double yaw, Spot going, Pair front, Pair rear) {

    /** It carried along by what it is on, which goes up and down and turns about the upright. */
    public OnFours carried(final Carried by) {
        final Spot to = by.spot(middle);
        final double risen = to.up() - middle.up();
        return new OnFours(to, yaw + by.degrees(), by.way(going), front.raised(risen), rear.raised(risen));
    }

    /** Whether either end of it is falling. */
    public boolean falling() {
        return front.falling() || rear.falling();
    }

    /** The way it faces over the ground, one long. */
    public Spot facing() {
        final double round = Math.toRadians(yaw);
        return new Spot(Math.sin(round), 0, Math.cos(round));
    }

    /** The spot so far toward its front from its middle, on the line through its two pairs, {@code span} apart. */
    public Spot along(final double far, final double span) {
        final Spot spot = middle.plus(facing().times(far));
        return new Spot(spot.across(), (front.high() + rear.high()) / 2 + (front.high() - rear.high()) * far / span,
                spot.along());
    }
}
