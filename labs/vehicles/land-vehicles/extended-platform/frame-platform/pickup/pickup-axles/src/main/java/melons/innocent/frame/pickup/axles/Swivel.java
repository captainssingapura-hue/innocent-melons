package melons.innocent.frame.pickup.axles;

/**
 * What a live front axle's wheels are turned about: two ball joints each side in the ends of the axle's yoke, the
 * wheel's carrier reaching round over the upper and under the lower. In centimetres, from the wheel's middle.
 *
 * @param up      how far over the wheel's middle the upper is, and under it the lower
 * @param upperIn how far inboard of the wheel's middle the upper is
 * @param lowerIn how far the lower
 * @param back    how far behind the axle's line the upper is, and ahead of it the lower
 * @param ball    how far round their balls are
 * @param pinned  how far past each its boss on the carrier is
 * @param yoke    how far round the yoke's arms are
 */
record Swivel(double up, double upperIn, double lowerIn, double back, double ball, double pinned, double yoke) {
}
