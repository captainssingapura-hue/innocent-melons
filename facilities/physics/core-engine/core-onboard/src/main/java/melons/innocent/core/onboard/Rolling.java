package melons.innocent.core.onboard;

/**
 * How an aeroplane is to go just now along the ground, or just off it.
 *
 * @param pitch  how far its nose is to be up, in radians
 * @param turns  how fast it is to turn to the right, in radians a second
 * @param power  how much of its power
 * @param flaps  how far its flaps are to be down
 * @param brakes how hard it is braked, from nought to one
 */
record Rolling(double pitch, double turns, double power, double flaps, double brakes) {
}
