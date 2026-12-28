package melons.innocent.frame.pickup.axles;

/**
 * How big a coil on a live axle is, in centimetres.
 *
 * @param reach how far from its middle line its wire's middle is
 * @param wire  how far round its wire is
 * @param turns how many times round it goes
 * @param cup   how far round what it stands on is
 * @param under how far under its tower's top its own top is
 */
record CoilSize(double reach, double wire, double turns, double cup, double under) {
}
