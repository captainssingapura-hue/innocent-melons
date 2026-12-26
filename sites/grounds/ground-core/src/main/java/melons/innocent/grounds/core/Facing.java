package melons.innocent.grounds.core;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;

/**
 * Which way something faces on a land: the way its front points, one long, across and along the land. Everything put
 * on a land is made facing one way, its front toward the most along, its right toward the most across; so how it faces
 * is also how far it is turned about the upright from how it was made. It is a way and not an angle, so a quarter turn
 * is said exactly and nothing turns a hair further than it is told.
 *
 * @param across how far its front points across, for one long
 * @param along  how far its front points along
 */
public record Facing(double across, double along) implements Scalar {

    /** How far from one long a facing may be. */
    private static final double HAIR = 1e-9;

    public Facing {
        if (!(Math.abs(Math.hypot(across, along) - 1) <= HAIR)) {
            throw new IllegalArgumentException("a facing is one long, not " + Math.hypot(across, along));
        }
    }

    /** As everything is made: toward the most along. */
    public Facing() {
        this(0, 1);
    }

    /** The way to its right, on the land. */
    public Facing right() {
        return new Facing(along, 0 - across);
    }

    /** The way behind it. */
    public Facing back() {
        return new Facing(0 - across, 0 - along);
    }

    /** A spot of its own frame, across to its right and along ahead, as it lies on the land: turned, not moved. */
    public Spot outward(final Spot own) {
        return new Spot(own.across() * along + own.along() * across, own.up(), own.along() * along - own.across()
                * across);
    }

    /**
     * How it is turned about the upright from how it was made, as a scene keeps turnings: by half the angle between
     * the two ways, which is had from the ways themselves, so made facing it is not turned at all.
     */
    public Turn turn() {
        return along > -1 ? new Turn(1 + along, 0, across, 0) : new Turn(0, 0, 1, 0);
    }

    /** A spot of the land, as it lies in its own frame: turned back, not moved. */
    public Spot inward(final Spot land) {
        return new Spot(land.across() * along - land.along() * across, land.up(), land.across() * across + land
                .along() * along);
    }
}
