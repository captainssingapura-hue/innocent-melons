package melons.innocent.grounds.core;

import melons.innocent.building.mocks.Housing;
import melons.innocent.core.motion.Spot;

/**
 * Where a house stands on a land that knows only that houses are thereabouts: a stand-in for one, of one of a few
 * houses, with no rooms and no way in. It says that people live here and nothing of how.
 *
 * @param foot   the middle of its floor, on the land, in centimetres from the land's middle and over its base
 * @param turned how far its ridge is turned from lying along the land, in degrees
 * @param sized  how many times the size on its sheet it is
 * @param house  which house it is
 */
public record Housed(Spot foot, double turned, double sized, Housing house) {
}
