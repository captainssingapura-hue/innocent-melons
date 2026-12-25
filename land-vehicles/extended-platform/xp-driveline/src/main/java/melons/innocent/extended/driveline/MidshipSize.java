package melons.innocent.extended.driveline;

/**
 * How big a midship shaft is behind its joint, and the bearing its back turns in. In centimetres.
 *
 * @param joint   its joint
 * @param tube    its tube
 * @param before  how far before the bearing's middle its tube ends
 * @param shaft   how far round the shaft in the bearing is
 * @param bearing how far round the bearing is outside
 * @param rubber  how far round the rubber about that is
 * @param half    half as long as the bearing is, along the shaft
 * @param wall    how thick the steel that holds it is
 * @param behind  how far behind the bearing's middle the next shaft is bolted
 */
public record MidshipSize(JointSize joint, Tubing tube, double before, double shaft, double bearing, double rubber,
                          double half, double wall, double behind) {
}
