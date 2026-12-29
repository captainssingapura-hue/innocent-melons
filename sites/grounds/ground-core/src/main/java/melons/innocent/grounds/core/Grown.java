package melons.innocent.grounds.core;

import melons.innocent.plants.mocks.Growing;
import melons.innocent.core.motion.Spot;

/**
 * Where something grows on a land: a tree's foot, or the middle of a patch of what grows low.
 *
 * @param foot   where, on the land, in centimetres from the land's middle and over its base
 * @param up     which way it stands: straight up for a tree, as the land faces for a patch lying on it
 * @param turned how far round it is turned, in degrees
 * @param sized  how many times its sort's own size it is
 * @param sort   what grows
 */
public record Grown(Spot foot, Spot up, double turned, double sized, Growing sort) {
}
