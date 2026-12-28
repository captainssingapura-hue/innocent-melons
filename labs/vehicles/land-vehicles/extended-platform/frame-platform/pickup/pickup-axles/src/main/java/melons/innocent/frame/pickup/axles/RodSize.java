package melons.innocent.frame.pickup.axles;

/**
 * How big a Panhard rod is and where it is hinged to the axle, on the right. In centimetres.
 *
 * @param out   how far out from the frame's middle that is
 * @param over  how far over the axle's middle
 * @param round how far round it is
 * @param eye   how far round its eyes are
 * @param wide  how long those are along the frame
 */
record RodSize(double out, double over, double round, double eye, double wide) {
}
