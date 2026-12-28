package melons.innocent.frame.pickup.axles;

/**
 * How big a radius arm is and where it is fixed to the axle: by a bush ahead of the tube and one behind it, under both.
 * In centimetres.
 *
 * @param out   how far out from the frame's middle those are
 * @param apart how far ahead of the tube's middle the one is, and behind it the other
 * @param under how far under it both are
 * @param eye   how far round its eyes are
 * @param wide  how long those are across the frame
 * @param thick how thick its beam is
 * @param high  how high
 */
record ArmSize(double out, double apart, double under, double eye, double wide, double thick, double high) {
}
