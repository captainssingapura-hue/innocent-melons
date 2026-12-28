package melons.innocent.frame.pickup.spec;

import melons.innocent.frame.spec.Hole;
import melons.innocent.frame.spec.Mount;

import java.util.List;

/**
 * The front or the rear piece of a rail: from its free end, where the bumper is, to its mouth, which is over the end of
 * the middle piece. In centimetres, each place along the frame, ahead of the front axle; behind it less than nought.
 *
 * @param free   where its free end is
 * @param mouth  where its other end is, over the middle piece
 * @param joint  where the middle piece's end is, inside it
 * @param swell  over how long it widens to its mouth
 * @param outer  the holes in its outer side
 * @param inner  the holes in its inner side
 * @param mounts what meets its sides, and where
 */
public record EndPiece(double free, double mouth, double joint, double swell, List<Hole> outer, List<Hole> inner,
                       List<Mount> mounts) {

    public EndPiece {
        outer = List.copyOf(outer);
        inner = List.copyOf(inner);
        mounts = List.copyOf(mounts);
        if ((free - joint) * (joint - mouth) <= 0 || swell <= 0) {
            throw new IllegalArgumentException("the middle piece's end between its own two: " + free + ", " + joint
                    + ", " + mouth);
        }
        for (final Mount m : mounts) {
            if (m.along() > Math.max(free, mouth) || m.along() < Math.min(free, mouth)) {
                throw new IllegalArgumentException(m.name() + " is not on it, at " + m.along());
            }
        }
    }

    /** How far {@code along} is from the middle piece's end toward the free one; less than nought inside the mouth. */
    public double clear(final double along) {
        return (along - joint) * Math.signum(free - joint);
    }

    /** How long it is, its mouth and all. */
    public double length() {
        return Math.abs(free - mouth);
    }
}
