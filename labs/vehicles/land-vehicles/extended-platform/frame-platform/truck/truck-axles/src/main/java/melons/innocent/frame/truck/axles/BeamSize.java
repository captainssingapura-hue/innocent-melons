package melons.innocent.frame.truck.axles;

/**
 * How big a truck's front axle beam is, an I forged whole, in centimetres.
 *
 * @param drop   how far its springs' pads are under the wheels' middles
 * @param wide   how wide its flanges are, along the truck
 * @param high   how high it is between its springs
 * @param web    how thick its web is
 * @param flange how thick its flanges are
 * @param pad    how thick its springs' pads are
 * @param half   how far each way of their middles they reach
 */
record BeamSize(double drop, double wide, double high, double web, double flange, double pad, double half) {
}
