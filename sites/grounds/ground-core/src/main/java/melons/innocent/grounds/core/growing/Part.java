package melons.innocent.grounds.core.growing;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Flat;

import java.util.Optional;

/**
 * A piece of the ground that a groundwork takes, seen from straight over it.
 *
 * @param flat a flat piece of what the groundwork has there: its own ground, or the underside of what is over it
 * @param is   what that is
 */
public record Part(Flat flat, Is is) implements Scalar {

    /** How near the land something is to be on it, in centimetres. */
    private static final double ON = 0.1;

    /** What a groundwork has over or under the land at a spot. */
    public enum Is {
        /** What is left of land that is dug: the groundwork's where the land was higher. Nothing grows on it. */
        DUG,
        /** The top of earth banked up or of something built: its own where it is over the land. Nothing grows on it. */
        RAISED,
        /** A side of what is dug, going up to the land: the groundwork's as that is, and what is low grows on it. */
        CUT,
        /** A side of earth banked up, going down to the land: its own as that is, and what is low grows on it. */
        BANKED,
        /** Earth laid on something built, wherever the land is: deep enough for what grows low, and for no tree. */
        COVERED,
        /** The underside of something over the land, which lies there as it did: what stays under it may grow. */
        SPANNED
    }

    /** What it leaves at a spot over or under it, where the land lies so high; nothing, where the ground is not its. */
    Optional<Left> left(final double across, final double along, final double land) {
        final double high = flat.plane().high(across, along);
        final boolean its = switch (is) {
            case DUG, CUT -> high <= land + ON;
            case RAISED, BANKED, SPANNED -> high >= land - ON;
            case COVERED -> true;
        };
        if (!its) {
            return Optional.empty();
        }
        return Optional.of(switch (is) {
            case DUG, RAISED -> new Left(high, high, false);
            case CUT, BANKED -> new Left(high, Double.POSITIVE_INFINITY, false, Optional.of(flat.plane().facing()));
            case COVERED -> new Left(high, Double.POSITIVE_INFINITY, false);
            case SPANNED -> new Left(land, high, true);
        });
    }

    /** The same from {@code corner}. */
    Part from(final Spot corner) {
        return new Part(flat.from(corner), is);
    }
}
