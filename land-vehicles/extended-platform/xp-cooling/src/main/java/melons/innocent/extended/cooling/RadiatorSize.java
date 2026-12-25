package melons.innocent.extended.cooling;

/**
 * How big a radiator is, in centimetres.
 *
 * @param half     how far out its core reaches
 * @param high     how high that is
 * @param deep     and how deep
 * @param tubes    how many tubes are in it, one over another
 * @param tank     how wide its tanks are
 * @param tankHigh how high
 * @param tankDeep and how deep
 * @param neck     how round its necks are
 * @param end      how far from its tank's end each is
 * @param side     which side the water comes in on: 1 the right, -1 the left
 */
public record RadiatorSize(double half, double high, double deep, int tubes, double tank, double tankHigh,
                           double tankDeep, double neck, double end, int side) {
}
