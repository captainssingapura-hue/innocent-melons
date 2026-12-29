package melons.innocent.grounds.core;

import melons.innocent.plants.mocks.Growing;
import melons.innocent.plants.mocks.Guise;
import melons.innocent.plants.mocks.Look;
import melons.innocent.core.motion.Spot;

/**
 * Where something grows on a land: a tree's foot, or the middle of a patch of what grows low.
 *
 * @param foot   where, on the land, in centimetres from the land's middle and over its base
 * @param up     which way it stands: straight up for a tree, as the land faces for a patch lying on it
 * @param turned how far round it is turned, in degrees
 * @param sized  how many times its sort's own size it is
 * @param sort   what grows
 * @param look   how it looks at the time of the year
 */
public record Grown(Spot foot, Spot up, double turned, double sized, Growing sort, Look look) {

    /** One in full leaf, as each is where nothing is said of the time of the year. */
    public Grown(final Spot foot, final Spot up, final double turned, final double sized, final Growing sort) {
        this(foot, up, turned, sized, sort, new Look());
    }

    /** The same one, looking so. */
    public Grown looking(final Look now) {
        return new Grown(foot, up, turned, sized, sort, now);
    }

    /** What is drawn for it. */
    public Guise guise() {
        return new Guise(sort, look);
    }
}
